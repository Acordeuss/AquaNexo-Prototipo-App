package cl.duoc.aquanexo.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val AzulNoche = Color(0xFF031E2A)
val AzulAbisal = Color(0xFF062E3B)
val AzulProfundo = Color(0xFF0A4860)
val Petroleo = Color(0xFF0B6875)
val Cian = Color(0xFF00A6C2)
val Turquesa = Color(0xFF21C7C4)
val TurquesaSuave = Color(0xFFDDF6F5)
val Espuma = Color(0xFFF5FBFC)
val Fondo = Color(0xFFF1F7F8)
val Superficie = Color(0xFFFFFFFF)
val TextoOscuro = Color(0xFF0C2732)
val TextoMedio = Color(0xFF49636E)
val TextoSuave = Color(0xFF71858D)
val BordeMar = Color(0xFFC9E3E7)
val Verde = Color(0xFF159B59)
val VerdeSuave = Color(0xFFE6F6EC)
val Ambar = Color(0xFFD48806)
val AmbarSuave = Color(0xFFFFF2D9)
val Rojo = Color(0xFFD94A4A)
val RojoSuave = Color(0xFFFFE8E8)
val Gris = Color(0xFF70838C)

val DegradadoMarca = Brush.linearGradient(listOf(AzulProfundo, Petroleo, Cian))
val DegradadoOceano = Brush.verticalGradient(listOf(AzulNoche, AzulAbisal, AzulProfundo))
val DegradadoHero = Brush.linearGradient(listOf(AzulAbisal, AzulProfundo, Petroleo))

private val Esquema = lightColorScheme(
    primary = AzulProfundo,onPrimary = Color.White,primaryContainer = TurquesaSuave,onPrimaryContainer = AzulAbisal,
    secondary = Cian,onSecondary = Color.White,secondaryContainer = Color(0xFFDDF4F8),onSecondaryContainer = AzulAbisal,
    tertiary = Turquesa,onTertiary = AzulNoche,background = Fondo,onBackground = TextoOscuro,
    surface = Superficie,onSurface = TextoOscuro,surfaceVariant = Espuma,onSurfaceVariant = TextoMedio,
    outline = BordeMar,error = Rojo,onError = Color.White
)

private val EsquemaOscuro = darkColorScheme(
    primary = Turquesa,onPrimary = AzulNoche,primaryContainer = AzulProfundo,onPrimaryContainer = Color.White,
    secondary = Cian,onSecondary = AzulNoche,secondaryContainer = AzulAbisal,onSecondaryContainer = Color.White,
    tertiary = Color(0xFF70DDD9),onTertiary = AzulNoche,background = Color(0xFF06141B),onBackground = Color(0xFFE7F4F6),
    surface = Color(0xFF0A202A),onSurface = Color(0xFFE7F4F6),surfaceVariant = Color(0xFF102D38),
    onSurfaceVariant = Color(0xFFB8D0D6),outline = Color(0xFF3A6570),error = Color(0xFFFF6B6B),
    onError = Color.White,errorContainer = Color(0xFF5A2025),onErrorContainer = Color(0xFFFFDADA)
)

data class ThemeModeActions(val darkTheme: Boolean,val toggle: () -> Unit)
val LocalThemeMode = staticCompositionLocalOf { ThemeModeActions(false,{}) }

private val Formas = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp)
)

private val Tipografia = Typography(
    headlineLarge = TextStyle(fontSize = 34.sp,lineHeight = 38.sp,fontWeight = FontWeight.Black),
    headlineMedium = TextStyle(fontSize = 28.sp,lineHeight = 33.sp,fontWeight = FontWeight.ExtraBold),
    headlineSmall = TextStyle(fontSize = 23.sp,lineHeight = 28.sp,fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 20.sp,lineHeight = 25.sp,fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 17.sp,lineHeight = 22.sp,fontWeight = FontWeight.Bold),
    titleSmall = TextStyle(fontSize = 15.sp,lineHeight = 20.sp,fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp,lineHeight = 24.sp,fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 14.sp,lineHeight = 21.sp,fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 12.sp,lineHeight = 18.sp,fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 14.sp,lineHeight = 18.sp,fontWeight = FontWeight.SemiBold)
)

@Composable
fun AppTheme(
    darkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    content: @Composable () -> Unit
) {
    androidx.compose.runtime.CompositionLocalProvider(
        LocalThemeMode provides ThemeModeActions(darkTheme,onToggleTheme)
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) EsquemaOscuro else Esquema,
            typography = Tipografia,
            shapes = Formas,
            content = content
        )
    }
}
