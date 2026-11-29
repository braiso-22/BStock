package com.braiso22.bstock.ui.inventory

import com.braiso22.bstock.data.Item
import com.braiso22.bstock.data.formatPrice
import com.braiso22.bstock.data.shoppingComparator
import com.braiso22.bstock.ui.components.sectionLabel

/**
 * Lista de lo que falta en texto plano para mandarla por WhatsApp: agrupada por sección en el orden
 * de la compra, con lo que hay que coger de cada item y el total estimado. Los `*` son negrita en WhatsApp.
 */
fun restockText(state: ItemsUiState.Success): String = buildString {
    appendLine("🛒 *Lista de la compra*")
    state.belowMinimum.sortedWith(shoppingComparator).groupBy { it.category }.forEach { (category, items) ->
        appendLine()
        appendLine("*${category.sectionLabel}*")
        items.forEach { appendLine("- ${it.name}: ${amountToBuy(it)}") }
    }
    if (state.restockCostCents > 0) {
        appendLine()
        append("Total estimado: ${formatPrice(state.restockCostCents)}")
        if (state.restockWithoutPrice > 0) append(" (${state.restockWithoutPrice} sin precio)")
    }
}.trimEnd()

/** Qué coger en la tienda: unidades sueltas o packs con las unidades que trae cada uno. */
private fun amountToBuy(item: Item): String = when {
    item.packSize == 1 -> item.missing.toString()
    item.packsToBuy == 1 -> "1 pack de ${item.packSize}"
    else -> "${item.packsToBuy} packs de ${item.packSize}"
}
