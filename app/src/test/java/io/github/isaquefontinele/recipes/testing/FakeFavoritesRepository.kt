package io.github.isaquefontinele.recipes.testing

import io.github.isaquefontinele.recipes.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeFavoritesRepository(initialIds: Set<String> = emptySet()) : FavoritesRepository {

    override val favoriteIds = MutableStateFlow(initialIds)

    override suspend fun toggle(recipeId: String) =
        favoriteIds.update { if (recipeId in it) it - recipeId else it + recipeId }
}
