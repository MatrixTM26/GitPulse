package Com.Xtm26.GitPulse.Ui.Components

import Com.Xtm26.GitPulse.Core.Lang
import Com.Xtm26.GitPulse.Core.Word
import Com.Xtm26.GitPulse.Data.Model.Item
import android.content.Context
import android.text.format.DateUtils
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import coil.request.ImageRequest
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
    Row(Modifier.fillMaxWidth().then(Raised()).clickable(onClick = OnClick).padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        if (Entry.Lang.isNotEmpty()) LangBadge(Entry.Lang)
        Column(Modifier.weight(1f)) {
            Text(Entry.Title, style = MaterialTheme.typography.titleMedium)
            val Time = if (Entry.Time.isEmpty()) "" else " · " + DateUtils.getRelativeTimeSpanString(Instant.parse(Entry.Time).toEpochMilli())
            Text(Entry.Detail + Time, color = Colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun LangBadge(Name: String) {
    val Context = LocalContext.current
    val File = (if (Name == "C++") "Cpp" else Name) + ".svg"
    val Known = remember(Name) {
        File in Context.assets.list("Lang").orEmpty()
    }
    Box(Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFFF6F8FA)), contentAlignment = Alignment.Center) {
        if (Known) AsyncImage(ImageRequest.Builder(Context).data("file:///android_asset/Lang/$File").decoderFactory(SvgDecoder.Factory()).build(), Name, Modifier.size(24.dp)) else Text(Name.take(2), color = Color.Black)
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
