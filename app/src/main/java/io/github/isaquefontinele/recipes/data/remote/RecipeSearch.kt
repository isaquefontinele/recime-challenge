package io.github.isaquefontinele.recipes.data.remote

import io.github.isaquefontinele.recipes.data.mapper.toDomain
import io.github.isaquefontinele.recipes.data.mapper.toQuery
import io.github.isaquefontinele.recipes.data.remote.dto.RecipesResponseDto
import io.github.isaquefontinele.recipes.data.remote.dto.SearchRecipesRequest
import io.github.isaquefontinele.recipes.domain.search.matches

internal fun RecipesResponseDto.search(request: SearchRecipesRequest): RecipesResponseDto {
    val query = request.toQuery()
    if (query.isEmpty) return this
    return RecipesResponseDto(recipes.filter { it.toDomain().matches(query) })
}
