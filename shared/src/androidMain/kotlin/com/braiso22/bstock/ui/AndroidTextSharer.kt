package com.braiso22.bstock.ui

import android.content.Context
import android.content.Intent

/** Abre el menú de compartir de Android con el texto, para elegir WhatsApp o cualquier otra app. */
class AndroidTextSharer(private val context: Context) : TextSharer {
    override fun share(text: String) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(send, null))
    }
}
