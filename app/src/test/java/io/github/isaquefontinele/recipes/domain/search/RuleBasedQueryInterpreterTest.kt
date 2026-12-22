package io.github.isaquefontinele.recipes.domain.search

import io.github.isaquefontinele.recipes.domain.model.DietaryAttribute.DAIRY_FREE
import io.github.isaquefontinele.recipes.domain.model.DietaryAttribute.GLUTEN_FREE
import io.github.isaquefontinele.recipes.domain.model.DietaryAttribute.VEGAN
import io.github.isaquefontinele.recipes.domain.model.DietaryAttribute.VEGETARIAN
import io.github.isaquefontinele.recipes.domain.model.RecipeQuery
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class RuleBasedQueryInterpreterTest {

    private fun check(sentence: String, expected: RecipeQuery) = runTest {
        assertEquals(sentence, expected, RuleBasedQueryInterpreter().interpret(sentence))
    }

    @Test
    fun `combines diet, servings and ingredients`() = check(
        "Something vegetarian for 4, with tomato and no mushrooms",
        RecipeQuery(
            dietaryAttributes = setOf(VEGETARIAN),
            servings = 3..4,
            includedIngredients = setOf("tomato"),
            excludedIngredients = setOf("mushrooms"),
        ),
    )

    @Test
    fun `what is left becomes the search text`() {
        check("quick vegan curry for two people", RecipeQuery("curry", setOf(VEGAN), servings = 1..2))
        check("lasagne", RecipeQuery("lasagne"))
    }

    @Test
    fun `reads lists of ingredients`() = check(
        "I have rice, garlic and olive oil but no onion or peppers",
        RecipeQuery(
            includedIngredients = setOf("rice", "garlic", "olive oil"),
            excludedIngredients = setOf("onion", "peppers"),
        ),
    )

    @Test
    fun `leaving out a food group becomes a dietary filter`() {
        check("pasta without meat or dairy", RecipeQuery("pasta", setOf(VEGETARIAN, DAIRY_FREE)))
        check("no gluten, no fish", RecipeQuery("", setOf(GLUTEN_FREE), excludedIngredients = setOf("fish")))
        check("gluten-free and dairy free soup", RecipeQuery("soup", setOf(GLUTEN_FREE, DAIRY_FREE)))
    }

    @Test
    fun `negative phrases never turn into a request`() {
        check("nothing with nuts", RecipeQuery(excludedIngredients = setOf("nuts")))
        check("nut-free curry", RecipeQuery("curry", excludedIngredients = setOf("nut")))
        check("I don't eat meat", RecipeQuery(dietaryAttributes = setOf(VEGETARIAN)))
        check("I don't like onions", RecipeQuery(excludedIngredients = setOf("onions")))
        check("tacos, not vegan and not too spicy", RecipeQuery("tacos"))
    }

    @Test
    fun `servings accept ranges but not cooking times`() {
        check("soup for 2 to 4", RecipeQuery("soup", servings = 2..4))
        check("no more than 4 people", RecipeQuery(servings = 3..4))
        check("dinner for my family of five", RecipeQuery(servings = 5..Int.MAX_VALUE))
        check("dinner for 6 friends", RecipeQuery(servings = 5..Int.MAX_VALUE))
        check("chicken for 2, ready in under 30 minutes", RecipeQuery("chicken", servings = 1..2))
        check("soup that takes less than 1 hour", RecipeQuery("soup"))
    }

    @Test
    fun `cooking tools are searched in the instructions`() {
        check(
            "chicken in the oven with potatoes",
            RecipeQuery("chicken", includedIngredients = setOf("potatoes"), instructionsText = "oven"),
        )
        check("oven-baked pasta", RecipeQuery("pasta", instructionsText = "oven"))
    }

    @Test
    fun `a sentence without anything useful gives an empty query`() {
        check("I'd like something nice for dinner, please", RecipeQuery())
        check("   ", RecipeQuery())
    }
}
