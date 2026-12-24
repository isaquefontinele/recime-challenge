package io.github.isaquefontinele.recipes.data.ai

import android.util.Log
import io.github.isaquefontinele.recipes.domain.model.RecipeQuery
import io.github.isaquefontinele.recipes.domain.search.QueryInterpreter
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.seconds

class FallbackQueryInterpreter(
    private val primary: QueryInterpreter,
    private val fallback: QueryInterpreter,
) : QueryInterpreter {

    override suspend fun interpret(sentence: String): RecipeQuery =
        try {
            withTimeout(PRIMARY_TIMEOUT) { primary.interpret(sentence) }
        } catch (e: Exception) {
            // A cancelled search must stop here instead of running the fallback.
            currentCoroutineContext().ensureActive()
            Log.w("QueryInterpreter", "Falling back to the rule-based interpreter", e)
            fallback.interpret(sentence)
        }

    private companion object {
        val PRIMARY_TIMEOUT = 10.seconds
    }
}
