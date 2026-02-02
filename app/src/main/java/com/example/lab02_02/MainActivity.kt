package com.example.lab02_02

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab02_02.ui.theme.Lab0202Theme
import kotlinx.coroutines.delay

// Enum del semáforo
enum class Light { Red, Yellow, Green }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lab0202Theme {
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
    var current by remember { mutableStateOf(Light.Red) }

    // Ciclo automático con tiempos: Rojo 2s → Verde 2s → Amarillo 1s → repetir
    LaunchedEffect(Unit) {
        while (true) {
            when (current) {
                Light.Red -> { delay(2_000); current = Light.Green }
                Light.Green -> { delay(2_000); current = Light.Yellow }
                Light.Yellow -> { delay(1_000); current = Light.Red }
            }
        }
    }

    // Centrado de toda la UI
    Box(
        modifier = Modifier
            .fillMaxSize()
            .semantics { contentDescription = "Semáforo" },
        contentAlignment = Alignment.Center
    ) {
        // ─────────────────────────────────────────────────────────────
        // Caja/carcasa del semáforo con marco, sombra y contenido dentro
        TrafficLightHousing {
            TrafficLightBody(current = current)
        }
        // ─────────────────────────────────────────────────────────────
    }
}

/**
 * Carcasa del semáforo: un contenedor con:
 * - Sombra
 * - Borde
 * - Esquinas redondeadas
 * - Fondo negro/grisáceo
 * - Padding interno para separar los focos
 *
 * Usa [content] para dibujar dentro (los tres círculos).
 */
@Composable
fun TrafficLightHousing(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    // Dimensiones y estilo de la caja
    val corner = 28.dp
    val outerPadding = 24.dp
    val innerPadding = 16.dp

    Column(
        modifier = modifier
            .wrapContentSize()
            .shadow(elevation = 12.dp, shape = RoundedCornerShape(corner), clip = false)
            .background(color = Color(0xFF1C1C1C), shape = RoundedCornerShape(corner)) // cuerpo
            .border(
                width = 2.dp,
                color = Color(0xFF3A3A3A),
                shape = RoundedCornerShape(corner)
            )
            .padding(outerPadding) // margen alrededor del panel frontal
            .semantics { contentDescription = "Carcasa del semáforo" },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Panel frontal (ligeramente más claro que el cuerpo)
        Column(
            modifier = Modifier
                .background(Color(0xFF2A2A2A), shape = RoundedCornerShape(20.dp))
                .padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content
        )
    }

    // (Opcional) Polo/base inferior
    // Descomenta si quieres que el semáforo tenga un poste:
    /*
    Spacer(modifier = Modifier.height(8.dp))
    Box(
        modifier = Modifier
            .width(36.dp)
            .height(140.dp)
            .background(Color(0xFF2F2F2F), shape = RoundedCornerShape(12.dp))
            .border(2.dp, Color(0xFF444444), RoundedCornerShape(12.dp))
            .align(Alignment.CenterHorizontally)
    )
    */
}

/**
 * Cuerpo de luces: tres círculos apilados
 */
@Composable
fun TrafficLightBody(current: Light) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = Modifier
            .width(140.dp)
            .padding(vertical = 8.dp)
    ) {
        LightCircle(
            isOn = current == Light.Red,
            activeColor = Color(0xFFFF2D2D),   // Rojo brillante
            label = "Rojo"
        )
        LightCircle(
            isOn = current == Light.Yellow,
            activeColor = Color(0xFFFFEB3B),  // Amarillo brillante
            label = "Amarillo"
        )
        LightCircle(
            isOn = current == Light.Green,
            activeColor = Color(0xFF00E676),  // Verde brillante
            label = "Verde"
        )
    }
}

/**
 * Un círculo de luz:
 * - Activo: color brillante
 * - Inactivo: gris translúcido
 * - Clip circular + tamaño consistente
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
            .size(90.dp)
            .clip(CircleShape)
            .background(color)
            .border(width = 2.dp, color = Color(0x33000000), shape = CircleShape) // aro sutil
            .semantics { contentDescription = "Luz $label ${if (isOn) "activa" else "inactiva"}" }
    )
}

@Preview(showBackground = true)
@Composable
fun TrafficLightPreview() {
    Lab0202Theme {
        TrafficLightScreen()
    }
}