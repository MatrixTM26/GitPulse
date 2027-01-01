package Com.Xtm26.GitPulse.Ui.Components

import Com.Xtm26.GitPulse.Core.Lang
import Com.Xtm26.GitPulse.Core.Word
import Com.Xtm26.GitPulse.Data.Model.Item
import android.text.format.DateUtils
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import java.time.Instant

@Composable
fun <T> Loader(Key: Any, Load: suspend () -> T, Content: @Composable (T) -> Unit) {
    var State by remember(Key) {
        mutableStateOf<Result<T>?>(null)
    }
    LaunchedEffect(Key) {
        State = runCatching { Load() }
    }
    Crossfade(State, label = "Load") {
        Current ->
        if (Current != null && Current.isSuccess) {
            Content(Current.getOrThrow())
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (Current == null) CircularProgressIndicator() else Text(Current.exceptionOrNull()?.message ?: "LoadFailed")
            }
        }
    }
}

@Composable
fun ItemCard(Entry: Item, OnClick: () -> Unit) {
    val Colors = MaterialTheme.colorScheme
    val Touch = remember { MutableInteractionSource() }
    val Pressed by Touch.collectIsPressedAsState()
    val Scale by animateFloatAsState(if (Pressed) 0.95f else 1f, spring(0.4f), label = "Press")
    Card(
        onClick = OnClick,
        modifier = Modifier.fillMaxWidth().graphicsLayer {
            scaleX = Scale
            scaleY = Scale
        },
        interactionSource = Touch,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Colors.surface.copy(alpha = 0.85f)),
        border = BorderStroke(1.dp, Colors.outlineVariant)
    ) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            if (Entry.Lang.isNotEmpty()) LangBadge(Entry.Lang)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(Entry.Title, style = MaterialTheme.typography.titleMedium)
                Text(Entry.Detail, color = Colors.primary, style = MaterialTheme.typography.bodySmall)
                if (Entry.Time.isNotEmpty()) Text(DateUtils.getRelativeTimeSpanString(Instant.parse(Entry.Time).toEpochMilli()).toString(), color = Colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun LangBadge(Name: String) {
    val Shade = mapOf("Kotlin" to 0xFF8250DF, "Java" to 0xFFB07219, "JavaScript" to 0xFF9A7D0A, "TypeScript" to 0xFF3178C6, "Python" to 0xFF3572A5, "Go" to 0xFF007D9C, "Rust" to 0xFFA0522D, "C++" to 0xFFD63B6B, "Shell" to 0xFF3F7D20, "HTML" to 0xFFE34C26, "CSS" to 0xFF663399, "Svelte" to 0xFFD63A00)[Name] ?: 0xFF59636E
    val Short = when (Name) {
        "JavaScript" -> "JS"
        "TypeScript" -> "TS"
        "Kotlin" -> "Kt"
        else -> Name.take(2)
    }
    Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(Color(Shade)), contentAlignment = Alignment.Center) {
        Text(Short, color = Color.White, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun ItemList(Entries: List<Item>, OnOpen: (String) -> Unit) {
    if (Entries.isEmpty()) Text(Word.Empty.Say)
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(Entries) {
            Entry -> ItemCard(Entry) {
                OnOpen(Entry.Target)
            }
        }
    }
}

@Composable
fun Liquid() {
    val Shift by rememberInfiniteTransition(label = "Liquid")
        .animateFloat(0f, 1f, infiniteRepeatable(tween(9000), RepeatMode.Reverse), label = "Shift")
    val Accent = MaterialTheme.colorScheme.primary
    Canvas(Modifier.fillMaxSize()) {
        val Radius = size.width * 0.8f
        listOf(Accent to Offset(size.width * Shift, size.height * 0.1f), Color(0xFF8957E5) to Offset(size.width * (1 - Shift), size.height * (0.5f + Shift * 0.3f))).forEach { (Shade, Center) ->
            drawCircle(Brush.radialGradient(listOf(Shade.copy(alpha = 0.2f), Color.Transparent), Center, Radius), Radius, Center)
        }
    }
}

@Composable
fun Stat(Label: String, Value: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$Value", style = MaterialTheme.typography.headlineMedium)
        Text(Label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun Composer(Value: String, OnChange: (String) -> Unit, OnSubmit: () -> Unit) {
    OutlinedTextField(
        value = Value,
        onValueChange = OnChange,
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        placeholder = { Text("Username") },
        singleLine = true,
        shape = RoundedCornerShape(28.dp),
        trailingIcon = { FilledIconButton(OnSubmit) {
            Icon(Icons.Outlined.ArrowUpward, "Search")
        } },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { OnSubmit() })
    )
}
