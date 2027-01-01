package Com.Xtm26.GitPulse.Ui.Components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp

fun Browse(Context: Context, Link: String) {
    runCatching { Context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Link))) }
}

@Composable
fun Section(Title: String, Initial: Boolean = true, Content: @Composable ColumnScope.() -> Unit) {
    var Open by rememberSaveable(Title) {
        mutableStateOf(Initial)
    }
    val Turn by animateFloatAsState(if (Open) 0f else -90f, label = "Turn")
    val Colors = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth(), RoundedCornerShape(6.dp), Colors.surface.copy(alpha = 0.9f), border = BorderStroke(1.dp, Colors.outlineVariant)) {
        Column {
            Row(Modifier.fillMaxWidth().background(Colors.surfaceVariant).clickable { Open = !Open }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.KeyboardArrowDown, Title, Modifier.size(18.dp).rotate(Turn))
                Text(Title, Modifier.padding(start = 6.dp), style = MaterialTheme.typography.labelLarge)
            }
            AnimatedVisibility(Open) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = Content)
            }
        }
    }
}

@Composable
fun Segmented(Choices: List<String>, Selected: String, OnSelect: (String) -> Unit) {
    val Colors = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxWidth().height(40.dp).clip(RoundedCornerShape(6.dp)).background(Colors.surfaceVariant)) {
        val Part = maxWidth / Choices.size
        val Shift by animateDpAsState(Part * Choices.indexOf(Selected).coerceAtLeast(0), spring(0.7f), label = "Slide")
        Box(Modifier.offset(x = Shift).width(Part).fillMaxHeight().padding(3.dp).clip(RoundedCornerShape(4.dp)).background(Colors.primary))
        Row(Modifier.fillMaxSize()) {
            Choices.forEach { Choice ->
                Box(Modifier.weight(1f).fillMaxHeight().clickable { OnSelect(Choice) }, contentAlignment = Alignment.Center) {
                    Text(Choice, color = if (Choice == Selected) Colors.onPrimary else Colors.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun Confirm(Title: String, OnDismiss: () -> Unit, OnAccept: () -> Unit) {
    AlertDialog(
        onDismissRequest = OnDismiss,
        title = { Text(Title) },
        confirmButton = {
            TextButton({
                OnAccept()
                OnDismiss()
            }) {
                Text("Confirm")
            }
        },
        dismissButton = { TextButton(OnDismiss) {
            Text("Cancel")
        } }
    )
}
