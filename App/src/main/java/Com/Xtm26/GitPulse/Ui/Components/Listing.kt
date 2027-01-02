package Com.Xtm26.GitPulse.Ui.Components

import Com.Xtm26.GitPulse.Core.Lang
import Com.Xtm26.GitPulse.Core.Word
import Com.Xtm26.GitPulse.Data.Model.Item
import android.app.Activity
import android.content.Context
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun Listing(Entries: List<Item>, OnOpen: (String) -> Unit) {
    val Context = LocalContext.current
    var Kind by rememberSaveable { mutableStateOf("") }
    var Origin by rememberSaveable { mutableStateOf("") }
    var Order by rememberSaveable { mutableStateOf("") }
    fun KindOf(Entry: Item) = if (Entry.Stars >= 0) Entry.Lang else Entry.Detail.substringAfterLast(" ")
    val Filtered = Entries.filter { Entry -> (Kind.isEmpty() || KindOf(Entry) == Kind) && (Origin.isEmpty() || Entry.Title == Origin) }
    val Shown = when (Order) {
        "Newest" -> Filtered.sortedByDescending { Entry -> Entry.Time }
        "Oldest" -> Filtered.sortedBy { Entry -> Entry.Time }
        "Name" -> Filtered.sortedBy { Entry -> Entry.Title.lowercase() }
        "Stars" -> Filtered.sortedByDescending { Entry -> Entry.Stars }
        "Activity" -> Filtered.sortedByDescending { Entry -> Entries.count { Other -> Other.Title == Entry.Title } } else -> Filtered
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Filters("Sort", listOf("Newest", "Oldest", "Name", "Stars", "Activity"), Order) {
                Next -> Order = Next
            }
            Filters("Filter", Entries.map { Entry -> KindOf(Entry) }.filter { Name -> Name.isNotEmpty() }.distinct().sorted(), Kind) {
                Next -> Kind = Next
            }
            Filters("Name", Entries.map { Entry -> Entry.Title }.distinct().sorted(), Origin) {
                Next -> Origin = Next
            }
        }
        if (Shown.isEmpty()) Text(Word.Empty.Say)
        Shown.forEach { Entry ->
            ItemCard(Entry) {
                if (Entry.Target.startsWith("https")) Browse(Context, Entry.Target) else OnOpen(Entry.Target)
            }
        }
    }
}
