package com.braiso22.bstock.data

data class Item(
    val id: String = "",
    val name: String,
    val quantity: Int,
    val minimum: Int,
    val imageUrl: String,
    /** Precio de un pack (o de una unidad si [packSize] es 1) en céntimos; 0 si no se conoce. */
    val priceCents: Int = 0,
    /** Unidades que trae cada pack al comprarlo. El stock y el mínimo se cuentan siempre en unidades. */
    val packSize: Int = 1,
    /** Sección del súper; `null` si no se ha elegido ni se ha podido deducir del nombre. */
    val category: Category? = Category.guess(name),
) {
    val isBelowMinimum: Boolean get() = quantity < minimum

    /** Unidades que faltan para volver a llegar al mínimo. */
    val missing: Int get() = (minimum - quantity).coerceAtLeast(0)

    /** Packs que hay que comprar para volver al mínimo, redondeando hacia arriba. */
    val packsToBuy: Int get() = (missing + packSize - 1) / packSize

    /** Lo que costaría reponer lo que falta, en céntimos. */
    val restockCostCents: Int get() = packsToBuy * priceCents
}

/** Céntimos en formato español: 108 → "1,08 €". El espacio no separable evita que el "€" se quede solo en otra línea. */
fun formatPrice(cents: Int): String = "${formatAmount(cents)}\u00A0€"

/** Solo la cifra, para editarla en un campo de texto: 108 → "1,08". */
fun formatAmount(cents: Int): String = "${cents / 100},${(cents % 100).toString().padStart(2, '0')}"

/** Lee un precio escrito por el usuario ("1,08", "1.08", "2") en céntimos, o `null` si no es válido. */
fun parsePrice(text: String): Int? {
    val match = Regex("""^(\d{1,6})(?:[.,](\d{1,2}))?$""").matchEntire(text.trim()) ?: return null
    val (euros, decimals) = match.destructured
    return euros.toInt() * 100 + decimals.padEnd(2, '0').toInt()
}

/**
 * Items cuyo nombre contiene todas las palabras buscadas, sin distinguir mayúsculas ni tildes:
 * "platano" encuentra "Plátano" y "pan molde" encuentra "Pan de molde 820 g".
 */
fun List<Item>.filterByName(query: String): List<Item> {
    val words = query.normalizedForSearch().split(' ').filter { it.isNotEmpty() }
    if (words.isEmpty()) return this
    return filter { item ->
        val name = item.name.normalizedForSearch()
        words.all { it in name }
    }
}

internal fun String.normalizedForSearch(): String = lowercase().map {
    when (it) {
        'á', 'à', 'ä', 'â' -> 'a'
        'é', 'è', 'ë', 'ê' -> 'e'
        'í', 'ì', 'ï', 'î' -> 'i'
        'ó', 'ò', 'ö', 'ô' -> 'o'
        'ú', 'ù', 'ü', 'û' -> 'u'
        'ñ' -> 'n'
        'ç' -> 'c'
        else -> it
    }
}.joinToString("").trim()
