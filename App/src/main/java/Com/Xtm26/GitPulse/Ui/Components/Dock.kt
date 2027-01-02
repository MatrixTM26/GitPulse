package Com.Xtm26.GitPulse.Ui.Components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.QueryStats
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

enum class Page(val Symbol: ImageVector) {
    Home(Icons.Outlined.Home),
    Repos(Icons.Outlined.Folder),
    Stats(Icons.Outlined.QueryStats),
    Inbox(Icons.Outlined.Notifications),
    Settings(Icons.Outlined.Settings)
}

@Composable
fun Dock(Selected: Page, Style: Modifier, OnSelect: (Page) -> Unit) {
    val Colors = MaterialTheme.colorScheme
    Surface(Style, CircleShape, Colors.surfaceVariant, shadowElevation = 8.dp) {
        Row(Modifier.padding(4.dp)) {
            Page.entries.forEach { Entry ->
                val Fill by animateColorAsState(if (Entry == Selected) Colors.onSurface.copy(alpha = 0.14f) else Color.Transparent, label = "Fill")
                Box(Modifier.size(54.dp, 40.dp).clip(CircleShape).background(Fill).clickable { OnSelect(Entry) }, contentAlignment = Alignment.Center) {
                    Icon(Entry.Symbol, Entry.name, Modifier.size(22.dp), if (Entry == Selected) Color(0xFF32CD32) else Colors.onSurface)
                }
            }
        }
    }
}
