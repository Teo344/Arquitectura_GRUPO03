package ec.edu.monster.vista

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Azul oscuro y dorado, como el cliente web. */
object Colores {
    val fondo = Color(0xFF0A1630)
    val tarjeta = Color(0xFF132B58)
    val borde = Color(0xFF24406F)
    val oro = Color(0xFFC9A74D)
    val texto = Color(0xFFEEF2FA)
    val tenue = Color(0xFF9FB0CC)
    val libre = Color(0xFF3F9E47)
    val reservado = Color(0xFF7A7F8C)
    val vendido = Color(0xFFB23B3B)
    val propio = Color(0xFF3A7BD5)
    val elegido = Color(0xFFF2C230)
    val cancha = Color(0xFF237A30)
}

@Composable
fun TemaTicket(contenido: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Colores.oro, onPrimary = Colores.fondo, background = Colores.fondo,
            surface = Colores.tarjeta, onSurface = Colores.texto, onBackground = Colores.texto,
            surfaceVariant = Colores.tarjeta, outline = Colores.borde
        ),
        content = contenido
    )
}
