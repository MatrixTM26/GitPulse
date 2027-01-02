package Com.Xtm26.GitPulse.Feature.Feed

import Com.Xtm26.GitPulse.Core.Lang
import Com.Xtm26.GitPulse.Core.Store
import Com.Xtm26.GitPulse.Core.Word
import Com.Xtm26.GitPulse.Data.Model.Item
import Com.Xtm26.GitPulse.Data.Remote.GitHubClient
import Com.Xtm26.GitPulse.Ui.Components.Filters
import Com.Xtm26.GitPulse.Ui.Components.ItemCard
import Com.Xtm26.GitPulse.Ui.Components.Loader
import Com.Xtm26.GitPulse.Ui.Components.Page
import android.app.Activity
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun FeedScreen(Prefs: Store, Selected: Page, Reload: Int, OnOpen: (String) -> Unit) {
    val User = Prefs.User.Value
    val Token = Prefs.Token.Value
    Loader(listOf(User, Token, Selected, Reload), {
        when (Selected) {
            Page.Repos -> GitHubClient.FetchRepos(User, Token)
            Page.Inbox -> GitHubClient.FetchInbox(Token)
            else -> GitHubClient.FetchEvents(User, Token)
        }
    }) {
        Entries -> Feed(Selected, Entries, OnOpen)
    }
}

@Composable
private fun Feed(Selected: Page, Entries: List<Item>, OnOpen: (String) -> Unit) {
    var Kind by rememberSaveable(Selected) {
        mutableStateOf("")
    }
    var Origin by rememberSaveable(Selected) {
        mutableStateOf("")
    }
    val Repos = Selected == Page.Repos
    fun KindOf(Entry: Item) = if (Repos) Entry.Lang else if (Selected == Page.Inbox) Entry.Detail.substringAfterLast(" ") else Entry.Detail
    val Shown = Entries.filter { Entry -> (Kind.isEmpty() || KindOf(Entry) == Kind) && (Origin.isEmpty() || Entry.Target == Origin) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Filters(if (Repos) "Language" else "Type", Entries.map {
                Entry -> KindOf(Entry)
            }.filter { Name -> Name.isNotEmpty() }.distinct().sorted(), Kind) {
                Next -> Kind = Next
            }
            if (!Repos) Filters("Repository", Entries.map { Entry -> Entry.Target }.distinct().sorted(), Origin) {
                Next -> Origin = Next
            }
        }
        if (Shown.isEmpty()) Text(Word.Empty.Say)
        LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (Selected == Page.Activity) Shown.groupBy {
                Entry -> Entry.Detail
            }.forEach { (Group, Members) ->
                item { Text("$Group · ${Members.size}", style = MaterialTheme.typography.titleLarge) }
                items(Members) {
                    Entry -> ItemCard(Entry) {
                        OnOpen(Entry.Target)
                    }
                }
            } else items(Shown) {
                Entry -> ItemCard(Entry) {
                    OnOpen(Entry.Target)
                }
            }
        }
    }
}
