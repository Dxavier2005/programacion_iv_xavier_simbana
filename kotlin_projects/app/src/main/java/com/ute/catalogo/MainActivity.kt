// MainActivity.kt
package com.tuapp.catalogo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.tuapp.catalogo.ui.*
import com.ute.catalogo.ui.Paso01_ViewModelScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                // ◀ CAMBIA AQUÍ para probar cada paso:
                 //Paso01_ViewModelScreen()
                Paso02_UiStateScreen()
                // Paso03_NavigationScreen()
                // Paso04_DetalleScreen()  ← solo para preview, la nav lo llama
                // Paso05_RetrofitScreen()
                //Paso06_CompletoScreen()   // ← paso activo
            }
        }
    }
}