package ec.edu.monster.vista

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import ec.edu.monster.R

// Identidad visual de TicketPremium: verdes pastel, formas redondeadas y Plus Jakarta Sans, la misma del
// cliente web y del escritorio.

// ---- Colores: primario (verde pastel) ----
val VerdeMarca = Color(0xFF6CC39B)
val VerdeAccion = Color(0xFF2E8B67)
val VerdeHover = Color(0xFF23714F)
val VerdePresionado = Color(0xFF1B5C40)
val VerdeSuave = Color(0xFFEAF7F0)
val VerdePastel = Color(0xFFCDEBDC)
val BordeSuave = Color(0xFFBFE3D0)
val Bosque = Color(0xFF1D3B30)
val VerdeFoco = Color(0xFF7FCFA9)

// ---- Acento (DuraznoBorde): detalles e indicadores, máximo ~10 % de la pantalla ----
val DuraznoBorde = Color(0xFFF4BE63)
val Durazno = Color(0xFFFFE1B0)
val DuraznoTexto = Color(0xFF7A4B00)
val DuraznoOscuro = Color(0xFF5C3800)
val Lavanda = Color(0xFFECE8FB)
val LavandaTexto = Color(0xFF4F468A)
val Vendido = Color(0xFFF6D2CD)
val Ocupado = Color(0xFFE2E8E5)

// ---- Neutros verdosos ----
val Texto = Color(0xFF17302A)
val TextoSecundario = Color(0xFF4F6B61)
val Placeholder = Color(0xFF6B857B)
val BordeCampo = Color(0xFFB7CEC3)
val Divisor = Color(0xFFDCE9E2)
val FondoSeccion = Color(0xFFE9F2ED)
val Superficie = Color(0xFFF4FAF6)
val Blanco = Color(0xFFFFFFFF)
val DeshabilitadoTexto = Color(0xFF8DA399)

// ---- Semánticos: relleno (iconos, bordes) / texto / fondo ----
val ExitoRelleno = Color(0xFF2E8B67)
val ExitoTexto = Color(0xFF1F6E4E)
val ExitoFondo = Color(0xFFE3F5EC)
val AdvertenciaRelleno = Color(0xFFF5A524)
val AdvertenciaTexto = Color(0xFF8A5300)
val AdvertenciaFondo = Color(0xFFFFF4DE)
val ErrorRelleno = Color(0xFFD0645A)
val ErrorTexto = Color(0xFFA8382E)
val ErrorFondo = Color(0xFFFDECEA)
val InfoRelleno = Color(0xFF2E8B67)
val InfoTexto = Color(0xFF1F6E4E)
val InfoFondo = Color(0xFFEAF7F0)

// Tinte de las sombras
val TinteSombra = Color(0xFF1D3B30)

private val EsquemaColores = lightColorScheme(
    primary = VerdeAccion,
    onPrimary = Blanco,
    primaryContainer = VerdeSuave,
    onPrimaryContainer = VerdeHover,
    secondary = DuraznoBorde,
    onSecondary = DuraznoOscuro,
    secondaryContainer = Durazno,
    onSecondaryContainer = DuraznoTexto,
    tertiary = DuraznoBorde,
    onTertiary = DuraznoOscuro,
    background = Blanco,
    onBackground = Texto,
    surface = Blanco,
    onSurface = Texto,
    surfaceVariant = FondoSeccion,
    onSurfaceVariant = TextoSecundario,
    surfaceContainerLowest = Blanco,
    surfaceContainerLow = Superficie,
    surfaceContainer = Blanco,
    surfaceContainerHigh = Blanco,
    surfaceContainerHighest = FondoSeccion,
    outline = BordeCampo,
    outlineVariant = Divisor,
    error = ErrorRelleno,
    onError = Blanco,
    errorContainer = ErrorFondo,
    onErrorContainer = ErrorTexto
)

// ---- Tipografía: Plus Jakarta Sans (una sola familia) ----
private val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans_extrabold, FontWeight.ExtraBold)
)

private fun estilo(tamano: Int, linea: Int, peso: FontWeight, espaciado: Double = 0.0) = TextStyle(
    fontFamily = PlusJakartaSans,
    fontSize = tamano.sp,
    lineHeight = linea.sp,
    fontWeight = peso,
    letterSpacing = espaciado.em
)

private val TipografiaTicket = Typography(
    displayLarge = estilo(56, 60, FontWeight.ExtraBold, -0.02),   // Display
    headlineLarge = estilo(44, 50, FontWeight.ExtraBold, -0.02),  // H1
    headlineMedium = estilo(34, 40, FontWeight.Bold, -0.015),     // H2
    headlineSmall = estilo(26, 32, FontWeight.Bold, -0.01),       // H3
    titleLarge = estilo(20, 28, FontWeight.Bold),                 // H4
    titleMedium = estilo(18, 28, FontWeight.Normal),              // Texto grande
    bodyLarge = estilo(16, 24, FontWeight.Normal),                // Texto base
    bodyMedium = estilo(14, 20, FontWeight.Normal),               // Texto pequeño
    bodySmall = estilo(12, 16, FontWeight.Medium),                // Leyenda
    labelLarge = estilo(15, 20, FontWeight.SemiBold),             // Botón
    labelMedium = estilo(12, 16, FontWeight.Bold, 0.08),          // Sobretítulo
    labelSmall = estilo(12, 16, FontWeight.Medium)
)

// ---- Formas: píldora en chips y botones, 14 campos, 22 tarjetas, 28 paneles ----
private val FormasTicket = Shapes(
    extraSmall = RoundedCornerShape(50),
    small = RoundedCornerShape(50),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

/** Espaciado en base 4: 4, 8, 12, 16, 24, 32, 48, 64. */
object Espacio {
    val xxs: Dp = 4.dp
    val xs: Dp = 8.dp
    val s: Dp = 12.dp
    val m: Dp = 16.dp
    val l: Dp = 24.dp
    val xl: Dp = 32.dp
    val xxl: Dp = 48.dp
    val xxxl: Dp = 64.dp
}

/**
 * Puntos de corte responsive (mismos valores para web y escritorio):
 * compacto (teléfono) < 600, medio (tablet vertical) 600–839, amplio (tablet
 * horizontal, escritorio) ≥ 840. Los anchos máximos evitan líneas de texto
 * demasiado largas en pantallas grandes.
 */
enum class ClaseAncho { COMPACTO, MEDIO, AMPLIO }

object Ancho {
    val MEDIO: Dp = 600.dp
    val AMPLIO: Dp = 840.dp
    val FORMULARIO: Dp = 560.dp
    val ACCESO: Dp = 440.dp
    val CONTENIDO: Dp = 1080.dp

    fun clase(ancho: Dp): ClaseAncho = when {
        ancho >= AMPLIO -> ClaseAncho.AMPLIO
        ancho >= MEDIO -> ClaseAncho.MEDIO
        else -> ClaseAncho.COMPACTO
    }
}

@Composable
fun TemaTicket(contenido: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsquemaColores,
        typography = TipografiaTicket,
        shapes = FormasTicket,
        content = contenido
    )
}
