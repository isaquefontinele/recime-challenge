package io.github.isaquefontinele.recipes.ui.recipedetail

import io.github.isaquefontinele.recipes.domain.model.Ingredient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

class IngredientAmountTest {

    private fun amount(quantity: Double?, unit: String?, locale: Locale = Locale.US) =
        Ingredient(name = "flour", quantity = quantity, unit = unit).formattedAmount(locale)

    @Test
    fun `whole quantities have no decimals`() {
        assertEquals("300 g", amount(300.0, "g"))
        assertEquals("2", amount(2.0, null))
    }

    @Test
    fun `common fractions use their symbol`() {
        assertEquals("½", amount(0.5, null))
        assertEquals("1¼ tsp", amount(1.25, "tsp"))
    }

    @Test
    fun `decimals follow the locale`() {
        assertEquals("1.2 l", amount(1.2, "l"))
        assertEquals("1,2 l", amount(1.2, "l", Locale.forLanguageTag("pt-BR")))
    }

    @Test
    fun `missing quantity is left out`() {
        assertEquals("handful", amount(null, "handful"))
        assertNull(amount(null, null))
    }
}
