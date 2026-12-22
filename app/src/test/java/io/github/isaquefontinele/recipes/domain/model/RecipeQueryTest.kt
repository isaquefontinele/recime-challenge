package io.github.isaquefontinele.recipes.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class RecipeQueryTest {

    @Test
    fun `added ingredients are cleaned up and not repeated`() {
        val query = RecipeQuery().including(listOf(" Tomato", "tomato ", "", "Olive Oil"))

        assertEquals(setOf("tomato", "olive oil"), query.includedIngredients)
    }

    @Test
    fun `an ingredient is either included or excluded`() {
        val included = RecipeQuery().excluding(listOf("tomato", "onion")).including(listOf("Tomato"))
        assertEquals(setOf("tomato"), included.includedIngredients)
        assertEquals(setOf("onion"), included.excludedIngredients)

        val excluded = included.excluding(listOf("tomato"))
        assertEquals(emptySet<String>(), excluded.includedIngredients)
        assertEquals(setOf("onion", "tomato"), excluded.excludedIngredients)
    }

    @Test
    fun `toggling a dietary attribute adds and removes it`() {
        val vegan = RecipeQuery().toggling(DietaryAttribute.VEGAN)
        assertEquals(setOf(DietaryAttribute.VEGAN), vegan.dietaryAttributes)
        assertEquals(1, vegan.activeFilterCount)

        assertEquals(RecipeQuery(), vegan.toggling(DietaryAttribute.VEGAN))
    }

    @Test
    fun `resetting the filters keeps the search text`() {
        val query = RecipeQuery(
            text = "soup",
            dietaryAttributes = setOf(DietaryAttribute.VEGAN, DietaryAttribute.GLUTEN_FREE),
            servings = 1..2,
            includedIngredients = setOf("tomato"),
            excludedIngredients = setOf("onion"),
            instructionsText = "oven",
        )

        assertEquals(RecipeQuery(text = "soup"), query.withoutFilters())
    }
}
