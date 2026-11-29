package com.braiso22.bstock

import com.braiso22.bstock.data.InMemoryItemRepository
import com.braiso22.bstock.data.Item
import com.braiso22.bstock.ui.inventory.InventoryViewModel
import com.braiso22.bstock.ui.inventory.ItemsUiState
import com.braiso22.bstock.ui.inventory.ShoppingUiState
import com.braiso22.bstock.ui.inventory.StockUpdateUiState
import com.braiso22.bstock.ui.inventory.stockIncrements
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class StockUpdateTest {

    private fun item(id: String, quantity: Int, minimum: Int, packSize: Int = 1) =
        Item(id = id, name = id, quantity = quantity, minimum = minimum, imageUrl = "", packSize = packSize)

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun incrementsAreThePacksBoughtInUnitsSkippingZerosAndMissingItems() {
        val items = listOf(
            item("leche", quantity = 2, minimum = 4, packSize = 6), // sugerido 1 pack, se cogen 2
            item("cebolla", quantity = 0, minimum = 2), // sugerido 2 unidades
            item("pan", quantity = 0, minimum = 1), // a 0: no se toca
        )
        val shopping = ShoppingUiState(packs = mapOf("leche" to 2, "pan" to 0))

        assertEquals(
            mapOf("leche" to 12, "cebolla" to 2),
            stockIncrements(items, shopping, ids = listOf("leche", "cebolla", "pan", "borrado")),
        )
    }

    @Test
    fun updatingStockAddsWhatWasBoughtAndClosesTheShopping() = runTest {
        val repository = InMemoryItemRepository(
            initialItems = listOf(
                Item(name = "Cebolla", quantity = 0, minimum = 2, imageUrl = ""),
                Item(name = "Leche", quantity = 2, minimum = 4, imageUrl = "", packSize = 6),
                Item(name = "Pan", quantity = 0, minimum = 1, imageUrl = ""),
            ),
        )
        val viewModel = InventoryViewModel(repository)
        backgroundScope.launch { viewModel.state.collect {} }
        runCurrent()
        val items = (viewModel.state.value as ItemsUiState.Success).items.associateBy { it.name }
        val cebolla = items.getValue("Cebolla")
        val leche = items.getValue("Leche")
        val pan = items.getValue("Pan")

        viewModel.toggleChecked(cebolla.id)
        viewModel.toggleChecked(leche.id)
        viewModel.setPacksToBuy(cebolla, 3)
        val ids = (viewModel.state.value as ItemsUiState.Success).cartIds(viewModel.shopping.value)
        assertEquals(setOf(cebolla.id, leche.id), ids.toSet()) // el pan no está en el carro

        viewModel.updateStock(ids)

        val quantities = repository.observeItems().first().associate { it.name to it.quantity }
        assertEquals(mapOf("Cebolla" to 3, "Leche" to 8, "Pan" to 0), quantities)
        assertEquals(ShoppingUiState(), viewModel.shopping.value)
        assertEquals(StockUpdateUiState(isDone = true), viewModel.stockUpdate.value)
        assertEquals("Stock actualizado: 2 productos", viewModel.shoppingMessage.value)
    }

    @Test
    fun addToQuantitiesSumsOnTopOfTheCurrentStock() = runTest {
        val repository = InMemoryItemRepository(initialItems = listOf(Item(name = "Leche", quantity = 5, minimum = 1, imageUrl = "")))
        val id = repository.observeItems().first().single().id

        repository.addToQuantities(mapOf(id to 6, "no-existe" to 3))

        assertEquals(11, repository.observeItems().first().single().quantity)
    }
}
