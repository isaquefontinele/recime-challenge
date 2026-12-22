package io.github.isaquefontinele.recipes.domain.model

data class Recipe(
    val id: String,
    val title: String,
    val description: String,
    val servings: Int,
    val ingredients: List<Ingredient>,
    val instructions: List<String>,
    val dietaryAttributes: Set<DietaryAttribute>,
    val totalTimeMinutes: Int?,
    val imageUrl: String?,
) {
    val isVegetarian: Boolean
        get() = DietaryAttribute.VEGETARIAN in dietaryAttributes ||
            isVegan

    val isVegan: Boolean
        get() = DietaryAttribute.VEGAN in dietaryAttributes
}
