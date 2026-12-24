package io.github.isaquefontinele.recipes.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.isaquefontinele.recipes.R
import io.github.isaquefontinele.recipes.ui.theme.Blue40
import io.github.isaquefontinele.recipes.ui.theme.RecipesTheme

@Composable
fun FavoriteButton(
    isFavorite: Boolean,
    recipeTitle: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Transparent,
) {
    IconToggleButton(
        checked = isFavorite,
        onCheckedChange = { onToggle() },
        modifier = modifier,
        colors = IconButtonDefaults.iconToggleButtonColors(
            containerColor = containerColor,
            checkedContainerColor = containerColor,
        ),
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
    IconToggleButton(checked = isFavorite, onCheckedChange = { onToggle() }, modifier = modifier) {
        // Closer to the corner than the centre of the 48dp touch target.
        val iconModifier = Modifier.offset(x = 4.dp, y = (-4).dp)
        Icon(
            painter = painterResource(R.drawable.ic_bookmark_halo),
            contentDescription = null,
            modifier = iconModifier,
            tint = Color.White,
        )
        Icon(
            painter = painterResource(if (isFavorite) R.drawable.ic_bookmark else R.drawable.ic_bookmark_border),
            contentDescription = stringResource(R.string.favorite_recipe, recipeTitle),
            modifier = iconModifier,
            tint = if (isFavorite) Blue40 else Color.DarkGray,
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
