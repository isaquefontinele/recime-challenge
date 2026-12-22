package io.github.isaquefontinele.recipes.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import io.github.isaquefontinele.recipes.domain.model.Recipe

@Composable
fun RecipeImage(recipe: Recipe, modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        RecipeArtwork(recipeId = recipe.id, modifier = Modifier.fillMaxSize())
        AsyncImage(
            model = recipe.imageUrl,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
    }
}
