package com.braiso22.bstock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.braiso22.bstock.ui.AndroidTextSharer

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val app = application as BStockApplication
        setContent {
            // Con el contexto de la actividad el menú de compartir se abre encima de la app.
            App(app.repository, app.sounds, AndroidTextSharer(this))
        }
    }
}
