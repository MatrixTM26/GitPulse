package Com.Xtm26.GitPulse.Ui.Components

import Com.Xtm26.GitPulse.Data.Model.Profile
import android.app.Activity
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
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
    Activity(Icons.Outlined.Bolt),
    Repos(Icons.Outlined.Folder),
    Stats(Icons.Outlined.QueryStats),
    Inbox(Icons.Outlined.Notifications),
    Profile(Icons.Outlined.Person),
    Settings(Icons.Outlined.Settings)
}

@Composable
fun Dock(Selected: Page, Style: Modifier, OnSelect: (Page) -> Unit) {
    val Colors = MaterialTheme.colorScheme
    Surface(Style, RoundedCornerShape(10.dp), Colors.surface.copy(alpha = 0.94f), shadowElevation = 14.dp, border = BorderStroke(1.dp, Colors.outlineVariant)) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 8.dp).height(68.dp), verticalAlignment = Alignment.Bottom) {
            Page.entries.forEach { Entry ->
                val Active = Entry == Selected
                val Width by animateDpAsState(if (Active) 56.dp else 42.dp, spring(0.4f, Spring.StiffnessLow), label = "Magnify")
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.padding(horizontal = 3.dp).size(Width).clip(RoundedCornerShape(8.dp)).background(if (Active) Colors.primary else Colors.surfaceVariant).clickable { OnSelect(Entry) }, contentAlignment = Alignment.Center) {
                        Icon(Entry.Symbol, Entry.name, Modifier.size(Width / 2), if (Active) Colors.onPrimary else Colors.onSurfaceVariant)
                    }
                    Box(Modifier.padding(top = 4.dp).size(4.dp).clip(CircleShape).background(if (Active) Colors.primary else Color.Transparent))
                }
            }
        }
    }
}
