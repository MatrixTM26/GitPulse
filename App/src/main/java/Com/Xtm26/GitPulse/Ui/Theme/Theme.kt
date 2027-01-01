package Com.Xtm26.GitPulse.Ui.Theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight

@OptIn(ExperimentalTextApi::class)
@Composable
fun AppTheme(Dark: Boolean, Plain: Boolean, Content: @Composable () -> Unit) {
    val Assets = LocalContext.current.assets
    fun Load(File: String, Weight: Int) = FontFamily(
        Font("Fonts/$File.ttf", Assets, FontWeight(Weight), variationSettings = FontVariation.Settings(FontVariation.weight(Weight)))
    )
    val Display = remember(Plain) {
        if (Plain) FontFamily.Default else Load("Tourney", 700)
    }
    val Mono = remember(Plain) {
        if (Plain) FontFamily.Default else Load("JetBrainsMono", 400)
    }

    @Composable
    fun Tone(Light: Long, Night: Long) = animateColorAsState(Color(if (Dark) Night else Light), tween(500), label = "Tone").value

    val Base = if (Dark) darkColorScheme() else lightColorScheme()
    val Colors = Base.copy(primary = Tone(0xFF0969DA, 0xFF4493F8), background = Tone(0xFFF6F8FA, 0xFF0D1117), onBackground = Tone(0xFF1F2328, 0xFFF0F6FC), surface = Tone(0xFFFFFFFF, 0xFF161B22), onSurface = Tone(0xFF1F2328, 0xFFF0F6FC), surfaceVariant = Tone(0xFFEFF2F5, 0xFF212830), onSurfaceVariant = Tone(0xFF59636E, 0xFF9198A1), outlineVariant = Tone(0xFFD1D9E0, 0xFF3D444D), secondaryContainer = Tone(0xFFDDF4FF, 0xFF1F3A5F))
    val Type = Typography()
    MaterialTheme(colorScheme = Colors, typography = Type.copy(headlineLarge = Type.headlineLarge.copy(fontFamily = Display), headlineMedium = Type.headlineMedium.copy(fontFamily = Display), titleLarge = Type.titleLarge.copy(fontFamily = Display), titleMedium = Type.titleMedium.copy(fontFamily = Mono), bodyLarge = Type.bodyLarge.copy(fontFamily = Mono), bodyMedium = Type.bodyMedium.copy(fontFamily = Mono), bodySmall = Type.bodySmall.copy(fontFamily = Mono), labelLarge = Type.labelLarge.copy(fontFamily = Mono)), content = Content)
}
