package io.github.isaquefontinele.recipes.data.ai

import com.anthropic.client.okhttp.AnthropicOkHttpClient
import com.anthropic.errors.UnauthorizedException
import io.github.isaquefontinele.recipes.domain.model.DietaryAttribute
import io.github.isaquefontinele.recipes.domain.model.RecipeQuery
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTime

class ClaudeQueryInterpreterTest {

    @get:Rule
    val server = MockWebServer()

    private val interpreter by lazy {
        val client = AnthropicOkHttpClient.builder()
            .baseUrl(server.url("/").toString().removeSuffix("/"))
            .apiKey("test-key")
            .maxRetries(0)
            .build()
        ClaudeQueryInterpreter({ client }, Json { ignoreUnknownKeys = true }, Dispatchers.IO)
    }

    private fun enqueueAnswer(text: String, stopReason: String = "end_turn") {
        server.enqueue(
            MockResponse().setHeader("content-type", "application/json").setBody(
                """
                {"id": "msg_1", "type": "message", "role": "assistant", "model": "claude-opus-5-6",
                 "content": [{"type": "text", "text": ${JsonPrimitive(text)}}],
                 "stop_reason": "$stopReason", "stop_sequence": null,
                 "usage": {"input_tokens": 1, "output_tokens": 1}}
                """.trimIndent(),
            ),
        )
    }

    private fun interpret(sentence: String) = runBlocking { interpreter.interpret(sentence) }

    @Test
    fun `answer becomes a query`() {
        enqueueAnswer(
            """
            {"search_text": "curry", "dietary_attributes": ["vegan"], "min_servings": 4, "max_servings": 4,
             "include_ingredients": ["Tomato"], "exclude_ingredients": ["mushroom"], "instructions_text": null}
            """.trimIndent(),
        )

        assertEquals(
            RecipeQuery(
                text = "curry",
                dietaryAttributes = setOf(DietaryAttribute.VEGAN),
                servings = 3..4,
                includedIngredients = setOf("tomato"),
                excludedIngredients = setOf("mushroom"),
            ),
            interpret("a vegan curry for 4 with tomato, no mushrooms"),
        )
    }

    @Test
    fun `request carries the sentence and a schema with every filter`() {
        enqueueAnswer("{}")
        interpret("pasta for two")

        val request = server.takeRequest()
        assertEquals("/v1/messages", request.path)
        val body = Json.parseToJsonElement(request.body.readUtf8()).jsonObject
        assertEquals("claude-opus-5-6", body.getValue("model").jsonPrimitive.content)
        val message = body.getValue("messages").jsonArray.single().jsonObject
        assertEquals("pasta for two", message.getValue("content").jsonPrimitive.content)

        val config = body.getValue("output_config").jsonObject
        assertEquals("low", config.getValue("effort").jsonPrimitive.content)
        val schema = config.getValue("format").jsonObject.getValue("schema").jsonObject
        assertEquals(
            schema.getValue("properties").jsonObject.keys,
            schema.getValue("required").jsonArray.map { it.jsonPrimitive.content }.toSet(),
        )
    }

    @Test
    fun `open ended servings are kept`() {
        enqueueAnswer("""{"min_servings": 6, "max_servings": null}""")
        assertEquals(6..Int.MAX_VALUE, interpret("for at least 6").servings)

        enqueueAnswer("""{"min_servings": null, "max_servings": 3}""")
        assertEquals(1..3, interpret("up to 3 people").servings)
    }

    @Test
    fun `cancelling does not wait for the server`() {
        server.enqueue(MockResponse().setHeadersDelay(3, TimeUnit.SECONDS))

        val elapsed = measureTime {
            assertNull(runBlocking { withTimeoutOrNull(500.milliseconds) { interpreter.interpret("curry") } })
        }
        assertTrue("Took $elapsed", elapsed < 2.seconds)
    }

    @Test
    fun `incomplete answers and api errors fail`() {
        listOf("refusal", "max_tokens", "schema_enforcement_failed").forEach { stopReason ->
            enqueueAnswer("""{"search_text": "curry"}""", stopReason)
            assertThrows(stopReason, IOException::class.java) { interpret("curry") }
        }

        server.enqueue(MockResponse().setResponseCode(401).setBody("""{"type": "error"}"""))
        assertThrows(UnauthorizedException::class.java) { interpret("curry") }
    }
}
