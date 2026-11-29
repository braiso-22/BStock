package com.braiso22.bstock

import com.braiso22.bstock.data.Category
import com.braiso22.bstock.data.Item
import com.braiso22.bstock.ui.inventory.ItemsUiState
import com.braiso22.bstock.ui.inventory.ShoppingUiState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CategoryTest {

    @Test
    fun guessesTheSectionFromTheName() {
        val expected = mapOf(
            "Ibuprofeno 600" to Category.FARMACIA,
            "Plátanos" to Category.FRESCO,
            "BROCOLI GRANEL" to Category.FRESCO,
            "Pechuga de pollo" to Category.FRESCO,
            "Jamón serrano" to Category.FRESCO,
            "BARRA GOURMET" to Category.FRESCO,
            "Pan de molde 820 g" to Category.LACTEOS,
            "Pan barra" to Category.FRESCO,
            "SALMON PIEZA" to Category.FRESCO,
            "Guacamole" to Category.FRESCO,
            "Aguacate" to Category.FRESCO,
            "Café molido" to Category.DESAYUNO,
            "GALLETA MARIA DORADA" to Category.DESAYUNO,
            "Cola Cao" to Category.DESAYUNO,
            "Té verde" to Category.DESAYUNO,
            "Atún claro en aceite" to Category.LATAS,
            "Tomate frito" to Category.LATAS,
            "Papel higiénico" to Category.LIMPIEZA,
            "GEL SANEX 600 ML" to Category.FARMACIA,
            "Champú anticaspa" to Category.FARMACIA,
            "Pasta de dientes" to Category.FARMACIA,
            "Cepillo de dientes" to Category.FARMACIA,
            "Detergente gel" to Category.LIMPIEZA,
            "Aceite de oliva" to Category.LATAS,
            "Arroz redondo" to Category.LATAS,
            "Macarrones" to Category.LATAS,
            "Pasta fresca" to Category.LATAS,
            "Pastas surtido" to Category.DESAYUNO,
            "Huevos L" to Category.FRESCO,
            "Sal fina" to Category.LATAS,
            "Sal gruesa" to Category.LATAS,
            "Azúcar 1 kg" to Category.LATAS,
            "Orégano" to Category.LATAS,
            "Pimentón picante" to Category.LATAS,
            "Pimienta negra molida" to Category.LATAS,
            "Pimiento rojo" to Category.FRESCO,
            "Sal lavavajillas" to Category.LIMPIEZA,
            "Mantequilla sin sal" to Category.LACTEOS,
            "Nueces con cáscara" to Category.DESAYUNO,
            "Masa de hojaldre" to Category.LACTEOS,
            "Pastillas lavavajillas" to Category.LIMPIEZA,
            "Agua mineral 1,5 L" to Category.BEBIDAS,
            "Cerveza sin alcohol" to Category.BEBIDAS,
            "Leche entera" to Category.LACTEOS,
            "Yogures naturales" to Category.LACTEOS,
            "Bebida de avena" to Category.LACTEOS,
            "Pizza pepperoni" to Category.CONGELADOS,
            "Helado de vainilla" to Category.CONGELADOS,
        )
        expected.forEach { (name, category) -> assertEquals(category, Category.guess(name), name) }
    }

    @Test
    fun unknownNamesHaveNoCategory() {
        assertNull(Category.guess("Camiseta algodón"))
        assertNull(Category.guess(""))
    }

    @Test
    fun keysRoundTrip() {
        Category.entries.forEach { assertEquals(it, Category.fromKey(it.key)) }
        assertNull(Category.fromKey(""))
        assertNull(Category.fromKey(null))
    }

    @Test
    fun shoppingListFollowsTheStoreOrderWithCheckedItemsAtTheEnd() {
        fun item(id: String, name: String, category: Category?) =
            Item(id = id, name = name, quantity = 0, minimum = 1, imageUrl = "", category = category)

        val state = ItemsUiState.Success(
            listOf(
                item("1", "Leche", Category.LACTEOS),
                item("2", "Sin sección", null),
                item("3", "Tomate", Category.FRESCO),
                item("4", "Ibuprofeno", Category.FARMACIA),
                item("5", "Aguacate", Category.FRESCO),
                item("6", "Agua", Category.BEBIDAS),
            ),
        )

        assertEquals(listOf("4", "5", "3", "6", "1", "2"), state.shoppingOrder(ShoppingUiState()).map { it.id })
        assertEquals(listOf("5", "3", "1", "2", "4", "6"), state.shoppingOrder(ShoppingUiState(checkedIds = setOf("4", "6"))).map { it.id })
    }
}
