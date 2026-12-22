package io.github.isaquefontinele.recipes.testing

import io.github.isaquefontinele.recipes.domain.model.RecipeQuery
import io.github.isaquefontinele.recipes.domain.search.QueryInterpreter
import kotlinx.coroutines.delay

class FakeQueryInterpreter(
    var answer: RecipeQuery = RecipeQuery(),
    var latencyMillis: Long = 0,
) : QueryInterpreter {

    val sentences = mutableListOf<String>()

    override suspend fun interpret(sentence: String): RecipeQuery {
        sentences += sentence
        delay(latencyMillis)
        return answer
    }
}
