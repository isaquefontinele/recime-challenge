package io.github.isaquefontinele.recipes.ui.components

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.isaquefontinele.recipes.R
import io.github.isaquefontinele.recipes.ui.theme.Blue40
import io.github.isaquefontinele.recipes.ui.theme.RecipesTheme
import kotlinx.coroutines.launch

@Composable
fun FavoriteButton(
    isFavorite: Boolean,
    recipeTitle: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Transparent,
) {
    BookmarkToggle(
        isFavorite = isFavorite,
        onToggle = onToggle,
        modifier = modifier,
        containerColor = containerColor,
    ) {
        Icon(
            painter = painterResource(if (isFavorite) R.drawable.ic_bookmark else R.drawable.ic_bookmark_border),
            contentDescription = stringResource(R.string.favorite_recipe, recipeTitle),
        )
    }
}

/** For the corner of a photo: a white contour keeps it visible on any picture, in both themes. */
@Composable
fun PhotoFavoriteButton(
    isFavorite: Boolean,
    recipeTitle: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BookmarkToggle(
        isFavorite = isFavorite,
        onToggle = onToggle,
        modifier = modifier,
        // Closer to the corner than the center of the 48dp touch target.
        contentModifier = Modifier.offset(x = 4.dp, y = (-4).dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_bookmark_halo),
            contentDescription = null,
            tint = Color.White,
        )
        Icon(
            painter = painterResource(if (isFavorite) R.drawable.ic_bookmark else R.drawable.ic_bookmark_border),
            contentDescription = stringResource(R.string.favorite_recipe, recipeTitle),
            tint = if (isFavorite) Blue40 else Color.DarkGray,
        )
    }
}

/** Answers a tap with a small bounce and a light vibration. */
@Composable
private fun BookmarkToggle(
    isFavorite: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    contentModifier: Modifier = Modifier,
    containerColor: Color = Color.Transparent,
    content: @Composable BoxScope.() -> Unit,
) {
    val scale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    IconToggleButton(
        checked = isFavorite,
        onCheckedChange = { checked ->
            haptics.performHapticFeedback(if (checked) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
            scope.launch {
                scale.snapTo(0.6f)
                scale.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessMediumLow))
            }
            onToggle()
        },
        modifier = modifier,
        colors = IconButtonDefaults.iconToggleButtonColors(
            containerColor = containerColor,
            checkedContainerColor = containerColor,
        ),
    ) {
        Box(
            modifier = contentModifier.graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            },
            content = content,
        )
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun FavoriteButtonPreview() {
    RecipesTheme {
        Surface {
            Row {
                FavoriteButton(isFavorite = false, recipeTitle = "", onToggle = {})
                FavoriteButton(isFavorite = true, recipeTitle = "", onToggle = {})
            }
        }
    }
}

@Preview
@Composable
private fun PhotoFavoriteButtonPreview() {
    RecipesTheme {
        Surface(color = Color.Gray) {
            Row {
                PhotoFavoriteButton(isFavorite = false, recipeTitle = "", onToggle = {})
                PhotoFavoriteButton(isFavorite = true, recipeTitle = "", onToggle = {})
            }
        }
    }
}
