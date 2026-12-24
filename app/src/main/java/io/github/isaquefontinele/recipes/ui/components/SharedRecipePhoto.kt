package io.github.isaquefontinele.recipes.ui.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp

class SharedPhotoScope(
    val transitionScope: SharedTransitionScope,
    val visibilityScope: AnimatedVisibilityScope,
)

/** Set by the navigation host. Without it, as in previews and tests, the photo simply stays in place. */
val LocalSharedPhotoScope = compositionLocalOf<SharedPhotoScope?> { null }

/** Moves the photo of a recipe between two screens. The top corners change along the way. */
@Composable
fun Modifier.sharedRecipePhoto(recipeId: String, corner: Dp, cornerOnOtherScreen: Dp): Modifier {
    val scope = LocalSharedPhotoScope.current ?: return this
    val animatedCorner by scope.visibilityScope.transition.animateDp(label = "photoCorner") { state ->
        if (state == EnterExitState.Visible) corner else cornerOnOtherScreen
    }
    val moving = with(scope.transitionScope) {
        sharedElement(
            sharedContentState = rememberSharedContentState(key = "photo:$recipeId"),
            animatedVisibilityScope = scope.visibilityScope,
        )
    }
    // Clips the photo itself: clipInOverlayDuringTransition runs a frame late and cuts it while it moves.
    return moving.clip(RoundedCornerShape(topStart = animatedCorner, topEnd = animatedCorner))
}

/** For top bars, which the photo would otherwise cover while it moves. */
@Composable
fun Modifier.aboveSharedPhoto(): Modifier {
    val scope = LocalSharedPhotoScope.current ?: return this
    val overlay = with(scope.transitionScope) { renderInSharedTransitionScopeOverlay(zIndexInOverlay = 1f) }
    return with(scope.visibilityScope) { overlay.animateEnterExit(enter = fadeIn(), exit = fadeOut()) }
}
