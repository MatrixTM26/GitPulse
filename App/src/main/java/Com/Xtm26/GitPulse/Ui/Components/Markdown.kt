package Com.Xtm26.GitPulse.Ui.Components

import Com.Xtm26.GitPulse.Core.Syntax
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

@Composable
fun Markdown(Source: String) {
    val Colors = MaterialTheme.colorScheme
    val Type = MaterialTheme.typography
    val Dark = Colors.background.luminance() < 0.5f
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Source.split("```").forEachIndexed {
            Index, Block ->
            if (Index % 2 == 1) {
                val Code = Block.substringAfter('\n').trimEnd()
                Text(Syntax.Paint(Code, "Block.${Block.substringBefore('\n').trim()}", Dark), Modifier.fillMaxWidth().then(Raised()).horizontalScroll(rememberScrollState()).padding(12.dp), style = Type.bodySmall)
            } else Block.lines().forEach {
                Line ->
                val Level = Line.takeWhile { Mark -> Mark == '#' }.length
                val Clean = Line.drop(Level)
                    .replace(Regex("""!\[[^\]]*\]\([^)]*\)|<[^>]+>"""), "")
                    .replace(Regex("""\[([^\]]*)\]\([^)]*\)"""), "$1")
                    .replace("**", "").replace("`", "").trim()
                    .replaceFirst(Regex("^[-*] "), "• ")
                if (Clean.isNotEmpty()) Text(
                    Clean,
                    style = when (Level) {
                        0 -> Type.bodyMedium
                        1 -> Type.headlineMedium
                        2 -> Type.titleLarge
                        else -> Type.titleMedium
                    }
                )
            }
        }
    }
}
