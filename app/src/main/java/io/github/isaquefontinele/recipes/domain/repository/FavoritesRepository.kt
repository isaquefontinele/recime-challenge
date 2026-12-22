package io.github.isaquefontinele.recipes.domain.repository

import kotlinx.coroutines.flow.Flow

interface FavoritesRepository {
    val favoriteIds: Flow<Set<String>>

    suspend fun toggle(recipeId: String)
}
