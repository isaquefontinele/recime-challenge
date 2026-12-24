package io.github.isaquefontinele.recipes.data.ai

import com.anthropic.client.AnthropicClient
import com.anthropic.core.JsonValue
import com.anthropic.models.messages.JsonOutputFormat
import com.anthropic.models.messages.MessageCreateParams
import com.anthropic.models.messages.Model
import com.anthropic.models.messages.OutputConfig
import com.anthropic.models.messages.StopReason
import dagger.Lazy
import io.github.isaquefontinele.recipes.data.mapper.apiName
import io.github.isaquefontinele.recipes.di.IoDispatcher
import io.github.isaquefontinele.recipes.domain.model.DietaryAttribute
import io.github.isaquefontinele.recipes.domain.model.RecipeQuery
import io.github.isaquefontinele.recipes.domain.search.QueryInterpreter
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.future.await
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.IOException
import javax.inject.Inject

class ClaudeQueryInterpreter @Inject constructor(
    private val client: Lazy<AnthropicClient>,
    private val json: Json,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : QueryInterpreter {

    override suspend fun interpret(sentence: String): RecipeQuery = withContext(ioDispatcher) {
        // The blocking client cannot be cancelled while it looks up the host name.
        val message = client.get().async().messages().create(request(sentence)).await()
        val stopReason = message.stopReason().orElse(null)
        // Any other stop reason (refusal, token limit, schema mismatch) can carry incomplete JSON.
        if (stopReason != StopReason.END_TURN) throw IOException("Claude stopped with $stopReason")

        val answer = message.content().mapNotNull { it.text().orElse(null)?.text() }.joinToString("")
        json.decodeFromString<InterpretedQueryDto>(answer).toQuery()
    }

    private fun request(sentence: String): MessageCreateParams = MessageCreateParams.builder()
        .model(Model.CLAUDE_OPUS_5_6)
        .maxTokens(MAX_TOKENS)
        .system(INSTRUCTIONS)
        .outputConfig(outputConfig)
        .addUserMessage(sentence)
        .build()

    private companion object {
        const val MAX_TOKENS = 2048L

        val INSTRUCTIONS = """
            You turn what someone wants to cook into search filters for a recipe app. Fill in only what the
            person asked for: use null or an empty list for everything else.

            - search_text: the dish or cuisine, such as "soup" or "thai curry". Every word must appear in the
              recipe, so leave out words like "quick", "healthy" or "dinner", and ingredients listed elsewhere.
            - dietary_attributes: use it for food groups too. "No meat" is vegetarian, "no dairy" is dairy_free.
            - min_servings and max_servings: "for 4" is 4 and 4, "at least 6" is 6 and null.
            - include_ingredients and exclude_ingredients: short, singular, lowercase names, matched against part
              of the ingredient name. Replace a group with its usual members: "no red meat" excludes beef, pork
              and lamb.
            - instructions_text: a cooking tool or technique that the steps would mention, such as "oven".

            The recipes are in British English (coriander, prawn, chilli), so translate requests in any other
            language or dialect. There are no filters for cooking time, cost, calories or spiciness: ignore them.
        """.trimIndent()

        val outputConfig: OutputConfig = OutputConfig.builder()
            .effort(OutputConfig.Effort.LOW)
            .format(JsonOutputFormat.builder().schema(schema()).build())
            .build()

        fun schema(): JsonOutputFormat.Schema {
            val optionalText = mapOf("type" to listOf("string", "null"))
            val optionalNumber = mapOf("type" to listOf("integer", "null"))
            val textList = mapOf("type" to "array", "items" to mapOf("type" to "string"))
            val attribute = mapOf("type" to "string", "enum" to DietaryAttribute.entries.map { it.apiName })
            val properties = linkedMapOf(
                "search_text" to optionalText,
                "dietary_attributes" to mapOf("type" to "array", "items" to attribute),
                "min_servings" to optionalNumber,
                "max_servings" to optionalNumber,
                "include_ingredients" to textList,
                "exclude_ingredients" to textList,
                "instructions_text" to optionalText,
            )
            return JsonOutputFormat.Schema.builder()
                .putAdditionalProperty("type", JsonValue.from("object"))
                .putAdditionalProperty("properties", JsonValue.from(properties))
                .putAdditionalProperty("required", JsonValue.from(properties.keys.toList()))
                .putAdditionalProperty("additionalProperties", JsonValue.from(false))
                .build()
        }
    }
}
