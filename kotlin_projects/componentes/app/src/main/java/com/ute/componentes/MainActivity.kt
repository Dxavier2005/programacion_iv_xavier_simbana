// MainActivity.kt
package com.ute.componentes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.ute.componentes.ui.components.EjercicioTrapecio

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                // ◀ CAMBIA AQUÍ para probar cada paso:
                // Paso01_TextFieldScreen()
                //EjercicioTrapecio()
                // Paso02_CardScreen()
                //EjercicioBasicoTextfieldConteo();
                ConteoConBoton();
                // Paso03_LazyColumnScreen()
                // Paso04_ScaffoldScreen()
                // Paso05_NavBarScreen()
                // Paso06_DialogosScreen()
            }
        }
    }
}