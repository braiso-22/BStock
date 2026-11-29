package com.braiso22.bstock.data

import kotlinx.coroutines.flow.Flow

interface ItemRepository {
    /** Emite la lista completa cada vez que cambia en el servidor. */
    fun observeItems(): Flow<List<Item>>

    /** Emite el item cada vez que cambia, o `null` si no existe (p. ej. tras borrarlo). */
    fun observeItem(id: String): Flow<Item?>

    suspend fun add(item: Item)

    suspend fun update(item: Item)

    suspend fun updateQuantity(id: String, quantity: Int)

    /**
     * Suma unidades al stock de varios items a la vez (id → unidades), todo o nada. Se suma a lo que haya
     * en ese momento, así no se pisa lo que otra persona haya cambiado mientras.
     */
    suspend fun addToQuantities(increments: Map<String, Int>)

    suspend fun updatePrice(id: String, priceCents: Int)

    suspend fun delete(id: String)
}
