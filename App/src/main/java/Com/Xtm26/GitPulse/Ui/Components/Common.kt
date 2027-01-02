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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import java.time.OffsetDateTime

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
    val Small = MaterialTheme.typography.bodySmall
    Column(Modifier.fillMaxWidth().then(Raised()).border(1.dp, Colors.outlineVariant, RoundedCornerShape(12.dp)).clickable(onClick = OnClick).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            if (Entry.Avatar.isNotEmpty()) AsyncImage(Entry.Avatar, Entry.Title, Modifier.size(36.dp).clip(CircleShape))
            Column(Modifier.weight(1f)) {
                Text(Entry.Title, style = MaterialTheme.typography.titleMedium)
                if (Entry.Detail.isNotEmpty()) Text(Entry.Detail, color = Colors.onSurfaceVariant, style = Small, maxLines = 2)
            }
        }
        if (Entry.Time.isNotEmpty() || Entry.Stars >= 0) {
            HorizontalDivider(color = Colors.outlineVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                if (Entry.Stars >= 0) Text("★ ${Entry.Stars}  ⑂ ${Entry.Forks}", style = Small)
                if (Entry.Lang.isNotEmpty()) {
                    LangBadge(Entry.Lang, 20.dp)
                    Text(Entry.Lang, style = Small)
                }
                Spacer(Modifier.weight(1f))
                if (Entry.Time.isNotEmpty()) Text(DateUtils.getRelativeTimeSpanString(OffsetDateTime.parse(Entry.Time).toInstant().toEpochMilli()).toString(), color = Colors.onSurfaceVariant, style = Small)
            }
        }
    }
}

@Composable
fun LangBadge(Name: String, Side: Dp = 38.dp) {
    val Context = LocalContext.current
    val File = (if (Name == "C++") "Cpp" else Name) + ".svg"
    val Known = remember(Name) {
        File in Context.assets.list("Lang").orEmpty()
    }
    Box(Modifier.size(Side).clip(RoundedCornerShape(Side / 4)).background(Color(0xFFF6F8FA)), contentAlignment = Alignment.Center) {
        if (Known) AsyncImage(ImageRequest.Builder(Context).data("file:///android_asset/Lang/$File").decoderFactory(SvgDecoder.Factory()).build(), Name, Modifier.size(Side * 0.65f)) else Text(Name.take(2), color = Color.Black)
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
