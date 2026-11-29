package com.braiso22.bstock.ui

/** Manda un texto a otra app (WhatsApp, notas…); cada plataforma decide cómo. */
interface TextSharer {
    fun share(text: String)
}

/** Para plataformas o pruebas sin forma de compartir. */
object NoSharing : TextSharer {
    override fun share(text: String) = Unit
}
