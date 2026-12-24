package io.github.isaquefontinele.recipes.ui.recipedetail

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.isaquefontinele.recipes.R
import io.github.isaquefontinele.recipes.domain.model.DietaryAttribute
import io.github.isaquefontinele.recipes.domain.model.Ingredient
import io.github.isaquefontinele.recipes.domain.model.Recipe
import io.github.isaquefontinele.recipes.domain.model.RecipeError
import io.github.isaquefontinele.recipes.ui.components.FavoriteButton
import io.github.isaquefontinele.recipes.ui.components.IconLabel
import io.github.isaquefontinele.recipes.ui.components.RecipeErrorState
import io.github.isaquefontinele.recipes.ui.components.RecipeImage
import io.github.isaquefontinele.recipes.ui.components.aboveSharedPhoto
import io.github.isaquefontinele.recipes.ui.components.icon
import io.github.isaquefontinele.recipes.ui.components.label
import io.github.isaquefontinele.recipes.ui.components.sharedRecipePhoto
import io.github.isaquefontinele.recipes.ui.preview.previewRecipes
import io.github.isaquefontinele.recipes.ui.theme.RecipesTheme

@Composable
fun RecipeDetailRoute(
    recipeId: String,
    onBack: () -> Unit,
    viewModel: RecipeDetailViewModel =
        hiltViewModel<RecipeDetailViewModel, RecipeDetailViewModel.Factory> { it.create(recipeId) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    RecipeDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::onRetry,
        onFavoriteToggle = viewModel::onFavoriteToggle,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    uiState: RecipeDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onFavoriteToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val recipe = (uiState as? RecipeDetailUiState.Success)?.recipe
    val barScroll = remember { DetailBarScroll() }
    Scaffold(
        modifier = modifier.semantics { if (recipe != null) paneTitle = recipe.title },
        topBar = {
            RecipeDetailTopBar(
                title = recipe?.title.orEmpty(),
                scroll = barScroll,
                onBack = onBack,
            ) { buttonColor ->
                if (uiState is RecipeDetailUiState.Success) {
                    FavoriteButton(
                        isFavorite = uiState.isFavorite,
                        recipeTitle = uiState.recipe.title,
                        onToggle = onFavoriteToggle,
                        containerColor = buttonColor,
                    )
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        when (uiState) {
            RecipeDetailUiState.Loading -> LoadingState(modifier = Modifier.padding(innerPadding))
            is RecipeDetailUiState.Error -> RecipeErrorState(
                error = uiState.error,
                title = stringResource(R.string.recipe_error_title),
                onRetry = onRetry,
                modifier = Modifier.padding(innerPadding),
            )
            is RecipeDetailUiState.Success -> RecipeContent(
                recipe = uiState.recipe,
                contentPadding = innerPadding,
                barScroll = barScroll,
            )
        }
    }
}

/** Where the content is, in pixels from the top of the screen, so the bar knows what is behind it. */
@Stable
private class DetailBarScroll {
    var heroBottom by mutableFloatStateOf(Float.POSITIVE_INFINITY)
    var titleBottom by mutableFloatStateOf(Float.POSITIVE_INFINITY)
}

/** Clear while the photo is behind it. Turns solid, and shows the title, once they scroll away. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecipeDetailTopBar(
    title: String,
    scroll: DetailBarScroll,
    onBack: () -> Unit,
    actions: @Composable (buttonColor: Color) -> Unit,
) {
    var barHeight by remember { mutableIntStateOf(0) }
    val isSolid by remember { derivedStateOf { scroll.heroBottom < barHeight - 1 } }
    val isTitleVisible by remember { derivedStateOf { scroll.titleBottom < barHeight } }
    val colors = MaterialTheme.colorScheme
    val barColor by animateColorAsState(
        targetValue = colors.surfaceContainer.copy(alpha = if (isSolid) 1f else 0f),
        label = "barColor",
    )
    val buttonColor by animateColorAsState(
        targetValue = colors.surface.copy(alpha = if (isSolid) 0f else 0.85f),
        label = "buttonColor",
    )
    TopAppBar(
        title = {
            AnimatedVisibility(visible = isTitleVisible, enter = fadeIn(), exit = fadeOut()) {
                Text(
                    text = title,
                    // The screen is already announced with this title.
                    modifier = Modifier.clearAndSetSemantics {},
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        modifier = Modifier
            .aboveSharedPhoto()
            .onSizeChanged { barHeight = it.height }
            // Keeps the status bar icons readable on any photo.
            .background(Brush.verticalGradient(listOf(colors.surface.copy(alpha = 0.8f), Color.Transparent)))
            .semantics {
                isTraversalGroup = true
                traversalIndex = -1f
            },
        navigationIcon = {
            IconButton(onClick = onBack, colors = IconButtonDefaults.iconButtonColors(containerColor = buttonColor)) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = stringResource(R.string.action_back),
                )
            }
        },
        actions = { actions(buttonColor) },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = barColor),
    )
}

@Composable
private fun LoadingState(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.recipe_loading)
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(modifier = Modifier.semantics { contentDescription = description })
    }
}

@Composable
private fun RecipeContent(recipe: Recipe, contentPadding: PaddingValues, barScroll: DetailBarScroll) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter,
    ) {
        val titleModifier = Modifier.onGloballyPositioned { barScroll.titleBottom = it.positionInRoot().y + it.size.height }
        if (maxWidth < TWO_PANE_MIN_WIDTH) {
            Column(
                modifier = Modifier.padding(bottom = contentPadding.calculateBottomPadding() + 32.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                RecipePhoto(
                    recipe = recipe,
                    modifier = Modifier.onGloballyPositioned {
                        barScroll.heroBottom = it.positionInRoot().y + it.size.height
                    },
                )
                RecipeHeader(recipe, Modifier.padding(horizontal = 16.dp), titleModifier)
                RecipeSteps(recipe, modifier = Modifier.padding(horizontal = 16.dp))
            }
        } else {
            Row(
                modifier = Modifier
                    .padding(contentPadding)
                    .padding(start = 16.dp, end = 16.dp, bottom = 32.dp)
                    .widthIn(max = 1000.dp)
                    .onGloballyPositioned { barScroll.heroBottom = it.positionInRoot().y },
                horizontalArrangement = Arrangement.spacedBy(32.dp),
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .semantics { isTraversalGroup = true },
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    RecipeHeader(recipe, titleModifier = titleModifier)
                    RecipePhoto(recipe, modifier = Modifier.clip(MaterialTheme.shapes.large))
                }
                RecipeSteps(
                    recipe = recipe,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { isTraversalGroup = true },
                )
            }
        }
    }
}

@Composable
private fun RecipePhoto(recipe: Recipe, modifier: Modifier = Modifier) {
    RecipeImage(
        recipe = recipe,
        modifier = modifier
            .sharedRecipePhoto(recipe.id, corner = 0.dp, cornerOnOtherScreen = 16.dp)
            .fillMaxWidth()
            .aspectRatio(4f / 3f),
    )
}

@Composable
private fun RecipeSteps(recipe: Recipe, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        IngredientsSection(recipe.ingredients)
        InstructionsSection(recipe.instructions)
    }
}

@Composable
private fun RecipeHeader(recipe: Recipe, modifier: Modifier = Modifier, titleModifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = recipe.title,
            style = MaterialTheme.typography.headlineMedium,
            modifier = titleModifier.semantics { heading() },
        )
        Text(
            text = recipe.description,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val tileModifier = Modifier
                .weight(1f)
                .fillMaxHeight()
            InfoTile(
                icon = R.drawable.ic_group,
                text = pluralStringResource(R.plurals.recipe_servings, recipe.servings, recipe.servings),
                modifier = tileModifier,
            )
            recipe.totalTimeMinutes?.let { minutes ->
                val description = pluralStringResource(R.plurals.recipe_total_time_description, minutes, minutes)
                InfoTile(
                    icon = R.drawable.ic_schedule,
                    text = stringResource(R.string.recipe_total_time, minutes),
                    modifier = tileModifier.clearAndSetSemantics { contentDescription = description },
                )
            }
        }
        if (recipe.dietaryAttributes.isNotEmpty()) {
            DietaryAttributes(recipe.dietaryAttributes)
        }
    }
}

@Composable
private fun InfoTile(@DrawableRes icon: Int, text: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(text = text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun DietaryAttributes(attributes: Set<DietaryAttribute>) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        attributes.sorted().forEach { attribute ->
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.tertiaryContainer) {
                IconLabel(
                    icon = attribute.icon,
                    text = stringResource(attribute.label),
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun IngredientsSection(ingredients: List<Ingredient>) {
    Column {
        SectionTitle(text = stringResource(R.string.recipe_ingredients))
        ingredients.forEachIndexed { index, ingredient ->
            if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = ingredient.name,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = ingredient.formattedAmount() ?: stringResource(R.string.recipe_to_taste),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun InstructionsSection(instructions: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionTitle(text = stringResource(R.string.recipe_instructions))
        instructions.forEachIndexed { index, instruction ->
            Row(
                modifier = Modifier.semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                StepNumber(number = index + 1)
                Text(
                    text = instruction,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun StepNumber(number: Int) {
    val description = stringResource(R.string.recipe_step_number, number)
    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
        Box(modifier = Modifier.sizeIn(minWidth = 32.dp, minHeight = 32.dp), contentAlignment = Alignment.Center) {
            Text(
                text = number.toString(),
                modifier = Modifier.clearAndSetSemantics { contentDescription = description },
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.semantics { heading() },
    )
}

private val TWO_PANE_MIN_WIDTH = 640.dp

@Preview(name = "Phone", heightDp = 1100)
@Preview(name = "Phone, dark", heightDp = 1100, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Tablet", widthDp = 840, heightDp = 1100)
@Composable
private fun RecipeDetailScreenPreview() {
    RecipeDetailPreview(RecipeDetailUiState.Success(previewRecipes.first(), isFavorite = true))
}

@Preview(name = "Loading")
@Composable
private fun RecipeDetailLoadingPreview() {
    RecipeDetailPreview(RecipeDetailUiState.Loading)
}

@Preview(name = "Not found")
@Composable
private fun RecipeDetailNotFoundPreview() {
    RecipeDetailPreview(RecipeDetailUiState.Error(RecipeError.NotFound("r999")))
}

@Composable
private fun RecipeDetailPreview(uiState: RecipeDetailUiState) {
    RecipesTheme {
        RecipeDetailScreen(uiState = uiState, onBack = {}, onRetry = {}, onFavoriteToggle = {})
    }
}
