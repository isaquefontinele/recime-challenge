@file:OptIn(ExperimentalCoroutinesApi::class)

package io.github.isaquefontinele.recipes.data.ai

import io.github.isaquefontinele.recipes.domain.model.RecipeQuery
import io.github.isaquefontinele.recipes.domain.search.QueryInterpreter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class FallbackQueryInterpreterTest {

    private class FakeInterpreter(private val answer: suspend () -> RecipeQuery) : QueryInterpreter {
        var calls = 0

        override suspend fun interpret(sentence: String): RecipeQuery {
            calls++
            return answer()
        }
    }

    private val fallback = FakeInterpreter { RecipeQuery(text = "rules") }

    @Test
    fun `fallback is not used when the first interpreter answers`() = runTest {
        val interpreter = FallbackQueryInterpreter(FakeInterpreter { RecipeQuery(text = "claude") }, fallback)

        assertEquals("claude", interpreter.interpret("soup").text)
        assertEquals(0, fallback.calls)
    }

    @Test
    fun `fallback answers when the first interpreter fails`() = runTest {
        val interpreter = FallbackQueryInterpreter(FakeInterpreter { throw IOException("offline") }, fallback)

        assertEquals("rules", interpreter.interpret("soup").text)
    }

    @Test
    fun `fallback answers when the first interpreter takes too long`() = runTest {
        val interpreter = FallbackQueryInterpreter(FakeInterpreter { awaitCancellation() }, fallback)

        assertEquals("rules", interpreter.interpret("soup").text)
        assertEquals(10_000, currentTime)
    }

    @Test
    fun `cancelling does not trigger the fallback`() = runTest {
        val primary = FakeInterpreter {
            try {
                awaitCancellation()
            } catch (e: Exception) {
                throw IOException("interrupted", e)
            }
        }
        val job = launch { FallbackQueryInterpreter(primary, fallback).interpret("soup") }
        runCurrent()
        job.cancel()
        job.join()

        assertEquals(1, primary.calls)
        assertEquals(0, fallback.calls)
    }
}
