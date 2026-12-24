package io.github.isaquefontinele.recipes.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import io.github.isaquefontinele.recipes.domain.model.Recipe

@Composable
fun RecipeImage(recipe: Recipe, modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        RecipeArtwork(recipeId = recipe.id, modifier = Modifier.fillMaxSize())
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(recipe.imageUrl)
                // The size already in memory shows while a larger one loads.
                .memoryCacheKey(recipe.imageUrl)
                .placeholderMemoryCacheKey(recipe.imageUrl)
                .crossfade(true)
                .build(),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
    }
}
