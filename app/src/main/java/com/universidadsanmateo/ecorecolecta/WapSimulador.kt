package com.universidadsanmateo.ecorecolecta

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.util.Xml
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserException
import java.io.IOException

private const val TAG = "TALLER_WAP"

// 2.1 Modelo de datos de una tarjeta
data class WmlCard(val id: String, val title: String, val body: String, val nextId: String?)

// 2.2 Analizador con XmlPullParser
fun parseWml(context: Context, archivo: String = "flujo_wap.wml"): List<WmlCard> {
    val cards = mutableListOf<WmlCard>()
    try {
        context.assets.open(archivo).use { input ->
            val parser = Xml.newPullParser()
            parser.setInput(input, "UTF-8")
            var id = ""
            var title = ""
            var next: String? = null
            val body = StringBuilder()
            var evento = parser.eventType
            while (evento != XmlPullParser.END_DOCUMENT) {
                if (evento == XmlPullParser.START_TAG) {
                    when (parser.name) {
                        "card" -> {
                            id = parser.getAttributeValue(null, "id") ?: ""
                            title = parser.getAttributeValue(null, "title") ?: ""
                            body.clear()
                            next = null
                        }
                        "p" -> body.append(parser.nextText().trim())
                        "go" -> next = parser.getAttributeValue(null, "href")?.removePrefix("#")
                    }
                } else if (evento == XmlPullParser.END_TAG && parser.name == "card") {
                    cards.add(WmlCard(id, title, body.toString(), next))
                }
                evento = parser.next()
            }
        }
        Log.d(TAG, "Deck '$archivo' cargado: ${cards.size} cards")
    } catch (e: XmlPullParserException) {
        Log.e(TAG, "ERROR de sintaxis XML en '$archivo': ${e.message}", e)
    } catch (e: IOException) {
        Log.e(TAG, "No se pudo leer '$archivo': ${e.message}", e)
    }
    return cards
}

// Peso en bytes de ambos archivos
fun logPesos(context: Context) {
    listOf("flujo_wap.wml", "flujo_xhtml.xhtml").forEach { nombre ->
        val bytes = context.assets.open(nombre).use { it.readBytes().size }
        Log.d(TAG, "Peso de $nombre = $bytes bytes")
    }
}

class WapSimuladorActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { EcoTheme { WapSimuladorScreen() } }
    }
}

// 2.3 Pantalla del simulador
@Composable
fun WapSimuladorScreen() {
    val context = LocalContext.current
    var archivo by remember { mutableStateOf("flujo_wap.wml") }
    val deck = remember(archivo) { parseWml(context, archivo) }
    var actualId by remember(archivo) { mutableStateOf(deck.firstOrNull()?.id) }
    val card = deck.find { it.id == actualId }

    LaunchedEffect(Unit) { logPesos(context) }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.systemBarsPadding().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Modo Bajo Ancho de Banda (Simulador WAP)", style = MaterialTheme.typography.titleMedium)

            OutlinedCard(
                Modifier.width(300.dp),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (card == null) {
                        Text("Error al leer el Deck. Revisa Logcat (TALLER_WAP).")
                    } else {
                        Text(card.title, style = MaterialTheme.typography.titleSmall)
                        Text(card.body)
                        Button(
                            onClick = {
                                Log.d(TAG, "Transicion local: ${card.id} -> ${card.nextId}")
                                actualId = card.nextId
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) { Text("Aceptar") }
                    }
                }
            }

            OutlinedButton(onClick = { archivo = "flujo_wap_error.wml" }) { Text("Probar Deck con error") }
            OutlinedButton(onClick = { archivo = "flujo_wap.wml" }) { Text("Deck correcto") }
        }
    }
}