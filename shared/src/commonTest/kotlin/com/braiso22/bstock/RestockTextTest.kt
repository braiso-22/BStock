package com.braiso22.bstock

import com.braiso22.bstock.data.Category
import com.braiso22.bstock.data.Item
import com.braiso22.bstock.ui.inventory.ItemsUiState
import com.braiso22.bstock.ui.inventory.restockText
import kotlin.test.Test
import kotlin.test.assertEquals

class RestockTextTest {

    private fun item(name: String, quantity: Int, minimum: Int, priceCents: Int = 0, packSize: Int = 1, category: Category? = Category.guess(name)) =
        Item(id = name, name = name, quantity = quantity, minimum = minimum, imageUrl = "", priceCents = priceCents, packSize = packSize, category = category)

    @Test
    fun groupsBySectionInShoppingOrderWithAmountsAndTotal() {
        val state = ItemsUiState.Success(
            listOf(
                item("Leche", quantity = 2, minimum = 4, priceCents = 570, packSize = 6),
                item("Cebolla", quantity = 0, minimum = 2, priceCents = 145),
                item("Café", quantity = 5, minimum = 2), // no falta: no sale
                item("Mantel", quantity = 0, minimum = 1, category = null),
                item("Jamón cocido", quantity = 0, minimum = 5, priceCents = 365, packSize = 2),
            ),
        )

        assertEquals(
            """
            🛒 *Lista de la compra*

            *Fresco*
            - Cebolla: 2
            - Jamón cocido: 3 packs de 2

            *Lácteos*
            - Leche: 1 pack de 6

            *Otros*
            - Mantel: 1

            Total estimado: 19,55${'\u00A0'}€ (1 sin precio)
            """.trimIndent(),
            restockText(state),
        )
    }
}
