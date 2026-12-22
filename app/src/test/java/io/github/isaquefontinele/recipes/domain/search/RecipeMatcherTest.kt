package io.github.isaquefontinele.recipes.domain.search

import io.github.isaquefontinele.recipes.domain.model.DietaryAttribute.VEGAN
import io.github.isaquefontinele.recipes.domain.model.DietaryAttribute.VEGETARIAN
import io.github.isaquefontinele.recipes.domain.model.RecipeQuery
import io.github.isaquefontinele.recipes.testing.recipe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeMatcherTest {

    private val risotto = recipe(
        id = "risotto",
        title = "Creamy Pumpkin Risotto",
        description = "Silky rice with roasted pumpkin.",
        servings = 4,
        ingredients = listOf("arborio rice", "pumpkin", "parmesan"),
        instructions = listOf("Roast the pumpkin in the oven.", "Stir in the stock."),
        dietaryAttributes = setOf(VEGETARIAN),
    )
    private val curry = recipe(
        id = "curry",
        title = "Chickpea Curry",
        servings = 4,
        ingredients = listOf("chickpeas", "canned tomatoes", "spinach"),
        instructions = listOf("Simmer for 15 minutes."),
        dietaryAttributes = setOf(VEGAN),
    )
    private val tacos = recipe(
        id = "tacos",
        title = "Beef Tacos",
        servings = 2,
        ingredients = listOf("ground beef", "tomato", "mushrooms"),
        instructions = listOf("Brown the beef in a hot pan."),
    )
    private val all = listOf(risotto, curry, tacos)

    @Test
    fun `empty query returns every recipe`() {
        assertEquals(all, all.filterBy(RecipeQuery()))
    }

    @Test
    fun `text matches title, description and ingredients ignoring case`() {
        assertEquals(listOf(risotto), all.filterBy(RecipeQuery(text = "PUMPKIN")))
        assertEquals(listOf(risotto), all.filterBy(RecipeQuery(text = "silky")))
        assertEquals(listOf(curry), all.filterBy(RecipeQuery(text = "spinach")))
    }

    @Test
    fun `every text term must match`() {
        assertEquals(listOf(risotto), all.filterBy(RecipeQuery(text = "pumpkin rice")))
        assertTrue(all.filterBy(RecipeQuery(text = "pumpkin beef")).isEmpty())
    }

    @Test
    fun `text ignores accents and punctuation`() {
        val crepe = recipe(title = "Crêpes Suzette")
        assertTrue(crepe.matches(RecipeQuery(text = "crepe")))
        assertTrue(crepe.matches(RecipeQuery(text = "suzette!")))
    }

    @Test
    fun `vegetarian filter keeps vegetarian and vegan recipes`() {
        assertEquals(listOf(risotto, curry), all.filterBy(RecipeQuery(vegetarianOnly = true)))
    }

    @Test
    fun `vegan filter leaves out vegetarian recipes`() {
        assertEquals(listOf(curry), all.filterBy(RecipeQuery(veganOnly = true)))
        assertEquals(listOf(curry), all.filterBy(RecipeQuery(vegetarianOnly = true, veganOnly = true)))
    }

    @Test
    fun `servings filter is inclusive`() {
        assertEquals(listOf(risotto, curry), all.filterBy(RecipeQuery(servings = 3..4)))
        assertEquals(listOf(tacos), all.filterBy(RecipeQuery(servings = 1..2)))
    }

    @Test
    fun `included ingredients must all be present and match plurals`() {
        assertEquals(listOf(curry, tacos), all.filterBy(RecipeQuery(includedIngredients = setOf("tomatoes"))))
        assertEquals(listOf(tacos), all.filterBy(RecipeQuery(includedIngredients = setOf("tomato", "beef"))))
        assertEquals(listOf(tacos), all.filterBy(RecipeQuery(includedIngredients = setOf("mushroom"))))
    }

    @Test
    fun `excluded ingredients remove matching recipes`() {
        assertEquals(listOf(risotto, curry), all.filterBy(RecipeQuery(excludedIngredients = setOf("Mushrooms"))))
        assertEquals(listOf(risotto), all.filterBy(RecipeQuery(excludedIngredients = setOf("tomato", "beef"))))
    }

    @Test
    fun `instructions text searches the cooking steps only`() {
        assertEquals(listOf(risotto), all.filterBy(RecipeQuery(instructionsText = "oven")))
        assertEquals(listOf(curry), all.filterBy(RecipeQuery(instructionsText = "simmer")))
        assertEquals(listOf(risotto), all.filterBy(RecipeQuery(instructionsText = "pumpkin oven")))
        assertFalse(curry.matches(RecipeQuery(instructionsText = "chickpea")))
    }

    @Test
    fun `filters combine with AND`() {
        val query = RecipeQuery(
            vegetarianOnly = true,
            servings = 4..4,
            excludedIngredients = setOf("tomato"),
            instructionsText = "oven",
        )
        assertEquals(listOf(risotto), all.filterBy(query))
    }

    @Test
    fun `active filter count counts each ingredient and ignores free text`() {
        assertEquals(0, RecipeQuery(text = "pasta").activeFilterCount)
        val query = RecipeQuery(
            vegetarianOnly = true,
            veganOnly = true,
            servings = 2..4,
            includedIngredients = setOf("tomato", "basil"),
            excludedIngredients = setOf("mushroom"),
            instructionsText = "bake",
        )
        assertEquals(7, query.activeFilterCount)
    }

    @Test
    fun `singular keeps short words intact`() {
        assertEquals("egg", "eggs".singular())
        assertEquals("berr", "berries".singular())
        assertEquals("glass", "glass".singular())
        assertEquals("gas", "gas".singular())
    }

    @Test
    fun `excluding a term without letters excludes nothing`() {
        assertEquals(all, all.filterBy(RecipeQuery(excludedIngredients = setOf("!!"))))
    }
}
