package io.github.isaquefontinele.recipes.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import io.github.isaquefontinele.recipes.R
import io.github.isaquefontinele.recipes.domain.model.DietaryAttribute

@get:StringRes
val DietaryAttribute.label: Int
    get() = when (this) {
        DietaryAttribute.VEGETARIAN -> R.string.recipe_vegetarian
        DietaryAttribute.VEGAN -> R.string.recipe_vegan
        DietaryAttribute.GLUTEN_FREE -> R.string.recipe_gluten_free
        DietaryAttribute.DAIRY_FREE -> R.string.recipe_dairy_free
    }

@get:DrawableRes
val DietaryAttribute.icon: Int
    get() = when (this) {
        DietaryAttribute.VEGETARIAN -> R.drawable.ic_eco
        DietaryAttribute.VEGAN -> R.drawable.ic_sprout
        DietaryAttribute.GLUTEN_FREE -> R.drawable.ic_gluten_free
        DietaryAttribute.DAIRY_FREE -> R.drawable.ic_dairy_free
    }
