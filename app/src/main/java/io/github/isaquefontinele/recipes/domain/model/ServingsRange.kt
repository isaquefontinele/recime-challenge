package io.github.isaquefontinele.recipes.domain.model

object ServingsRange {
    val SMALL = 1..2
    val MEDIUM = 3..4
    val LARGE = 5..Int.MAX_VALUE

    fun containing(servings: Int): IntRange = when {
        servings <= SMALL.last -> SMALL
        servings <= MEDIUM.last -> MEDIUM
        else -> LARGE
    }
}
