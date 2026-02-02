package com.example.lab02_02

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab02_02.ui.theme.Lab0202Theme
import kotlinx.coroutines.delay

// ───────────────────────────────────────────────────────────────────────────────
// Requisito: Enum definido
enum class Light { Red, Yellow, Green }
// ───────────────────────────────────────────────────────────────────────────────

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lab0202Theme() {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TrafficLightScreen()
                }
            }
        }
    }
}

@Composable
fun TrafficLightScreen() {
    // Estado actual del semáforo
    var current by remember { mutableStateOf(Light.Red) }

    // ────────────────────────────────────────────────────────────────────────
    // Auto cycling: LaunchedEffect con bucle infinito y tiempos correctos
    LaunchedEffect(Unit) {
        while (true) {
            when (current) {
                Light.Red -> {
                    delay(2_000)       // Rojo: 2s
                    current = Light.Green
                }
                Light.Green -> {
                    delay(2_000)       // Verde: 2s
                    current = Light.Yellow
                }
                Light.Yellow -> {
                    delay(1_000)       // Amarillo: 1s
                    current = Light.Red
                }
            }
        }
    }
    // LaunchedEffect está atado al ciclo de vida de la composición, por lo que
    // cuando la pantalla se destruye el bucle se cancela automáticamente (sin fugas).

    // ────────────────────────────────────────────────────────────────────────
    // Clean UI: Centro de pantalla con espaciado lógico
    Box(
        modifier = Modifier
            .fillMaxSize()
            .semantics { contentDescription = "Semáforo" },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .width(120.dp)
                .padding(24.dp)
        ) {
            // Three circles: apilados verticalmente, recortados a círculo
            LightCircle(
                isOn = current == Light.Red,
                activeColor = Color(0xFFFF2D2D),    // rojo brillante
                label = "Rojo"
            )
            LightCircle(
                isOn = current == Light.Yellow,
                activeColor = Color(0xFFFFEB3B),   // amarillo brillante
                label = "Amarillo"
            )
            LightCircle(
                isOn = current == Light.Green,
                activeColor = Color(0xFF00E676),   // verde brillante
                label = "Verde"
            )
        }
    }
}

/**
 * Un círculo de luz:
 * - Activo: color brillante
 * - Inactivo: gris
 * - Tamaño y recorte circular
 */
@Composable
fun LightCircle(
    isOn: Boolean,
    activeColor: Color,
    label: String,
    modifier: Modifier = Modifier
) {
    val color = if (isOn) activeColor else Color.LightGray.copy(alpha = 0.35f)

    Box(
        modifier = modifier
            .size(88.dp)
            .clip(CircleShape)              // clipBoxCircleShape (equivalente en Compose)
            .background(color)
            .semantics { contentDescription = "Luz $label ${if (isOn) "activa" else "inactiva"}" }
    )
}

@Preview(showBackground = true)
@Composable
fun TrafficLightPreview() {
    Lab0202Theme(){
        TrafficLightScreen()
    }
}