package Com.Xtm26.GitPulse.Ui.Components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun EditorTab(Title: String, Symbol: ImageVector) {
    val Colors = MaterialTheme.colorScheme
    Column(Modifier.width(IntrinsicSize.Max).then(Raised())) {
        Box(Modifier.fillMaxWidth().height(3.dp).background(Colors.primary))
        Row(Modifier.padding(14.dp, 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Symbol, Title, Modifier.size(20.dp), Colors.primary)
            Text(Title, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
fun StatusBar(Left: String, Right: String) {
    val Colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().background(Colors.primary).padding(12.dp, 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(Left, color = Colors.onPrimary, style = MaterialTheme.typography.labelSmall)
        Text(Right, color = Colors.onPrimary, style = MaterialTheme.typography.labelSmall)
    }
}
