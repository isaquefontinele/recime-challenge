package io.github.isaquefontinele.recipes.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import io.github.isaquefontinele.recipes.R
import io.github.isaquefontinele.recipes.domain.model.RecipeError

@Composable
fun RecipeErrorState(
    error: RecipeError,
    title: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (error is RecipeError.NotFound) {
        MessageState(
            icon = R.drawable.ic_restaurant,
            title = stringResource(R.string.error_not_found_title),
            message = stringResource(R.string.error_not_found),
            modifier = modifier,
        )
        return
    }
    val message = when (error) {
        is RecipeError.Unavailable -> R.string.error_unavailable
        is RecipeError.InvalidData -> R.string.error_invalid_data
        else -> R.string.error_unknown
    }
    MessageState(
        icon = R.drawable.ic_cloud_off,
        title = title,
        message = stringResource(message),
        modifier = modifier,
        actionLabel = stringResource(R.string.action_retry),
        onAction = onRetry,
    )
}
