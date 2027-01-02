package Com.Xtm26.GitPulse.Ui.Components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*

@Composable
fun EditorTab(Title: String) {
    Text(Title, style = MaterialTheme.typography.headlineMedium)
}

@Composable
fun Filters(Label: String, Options: List<String>, Selected: String, OnSelect: (String) -> Unit) {
    var Open by remember { mutableStateOf(false) }
    Box {
        FilterChip(Selected.isNotEmpty(), { Open = true }, { Text(Selected.ifEmpty { Label }) }, trailingIcon = { Icon(Icons.Outlined.KeyboardArrowDown, Label) })
        DropdownMenu(Open, { Open = false }) {
            (listOf("") + Options).forEach { Option ->
                DropdownMenuItem({ Text(Option.ifEmpty { "All" }) }, {
                    OnSelect(Option)
                    Open = false
                })
            }
        }
    }
}
