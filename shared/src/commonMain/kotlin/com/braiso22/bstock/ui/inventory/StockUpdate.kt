package com.braiso22.bstock.ui.inventory

import com.braiso22.bstock.data.Item

/**
 * Unidades a sumar al stock de cada item de [ids] al terminar la compra (id → unidades):
 * los packs elegidos por las unidades que trae cada uno. Lo que queda a 0, o ya no existe, no se toca.
 */
fun stockIncrements(items: List<Item>, shopping: ShoppingUiState, ids: List<String>): Map<String, Int> {
    val byId = items.associateBy { it.id }
    return ids.mapNotNull { byId[it] }
        .associate { it.id to shopping.packsToBuy(it) * it.packSize }
        .filterValues { it > 0 }
}

/** Estado de la pantalla de actualizar el stock. */
data class StockUpdateUiState(
    val isSaving: Boolean = false,
    val error: String? = null,
    /** Se ha guardado: la pantalla tiene que cerrarse. */
    val isDone: Boolean = false,
)

/** "1 producto" / "3 productos". */
internal fun productsCount(count: Int): String = if (count == 1) "1 producto" else "$count productos"
