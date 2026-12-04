package com.universidadsanmateo.ecorecolecta

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/** Recurso HTML local (carpeta app/src/main/assets). */
const val URL_LOCAL = "file:///android_asset/portal_movil.html"

/** URL HTTPS real relacionada con el tema de la app (reciclaje). */
const val URL_EXTERNA = "https://es.wikipedia.org/wiki/Reciclaje"

const val URL_XHTML = "file:///android_asset/flujo_xhtml.xhtml"

/** Colores de ECODOG para las pantallas hechas en Compose. */
@Composable
fun EcoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF9DC96B),
            onPrimary = Color(0xFF10200F),
            background = Color(0xFF0F1A14),
            onBackground = Color(0xFFE4EEDF),
            surface = Color(0xFF1B2A21),
            onSurface = Color(0xFFE4EEDF),
            outline = Color(0xFF2F4A36)
        ),
        content = content
    )
}

/**
 * Bloque en Compose que va dentro de la pantalla Info (XML) mediante un ComposeView.
 * - Paso 1.3: botón "Abrir en navegador externo" (Intent.ACTION_VIEW).
 * - Acceso a la pantalla "Portal Integrado" (WebView).
 * - Campo nativo para la Prueba A (comparar con el campo del HTML).
 */
@Composable
fun AccionesWeb() {
    val context = LocalContext.current
    var texto by remember { mutableStateOf("") }

    EcoTheme {
        Surface(color = Color.Transparent, contentColor = MaterialTheme.colorScheme.onBackground) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Portal web", style = MaterialTheme.typography.titleMedium)

                Button(
                    onClick = {
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(URL_EXTERNA)))
                        } catch (e: ActivityNotFoundException) {
                            Toast.makeText(context, "No hay un navegador instalado", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) { Text("Abrir en navegador externo") }

                OutlinedButton(
                    onClick = { context.startActivity(Intent(context, PortalActivity::class.java)) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) { Text("Abrir Portal Integrado") }

                OutlinedButton(
                    onClick = { context.startActivity(Intent(context, WapSimuladorActivity::class.java)) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) { Text("Simulador WAP (WML)") }

                // Prueba A: campo de texto nativo para comparar con el <input> del HTML
                OutlinedTextField(
                    value = texto,
                    onValueChange = { texto = it },
                    label = { Text("Campo nativo (Prueba A)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
