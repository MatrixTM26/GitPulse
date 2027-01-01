package Com.Xtm26.GitPulse.Feature.Feed

import Com.Xtm26.GitPulse.Core.Store
import Com.Xtm26.GitPulse.Data.Remote.GitHubClient
import Com.Xtm26.GitPulse.Ui.Components.ItemList
import Com.Xtm26.GitPulse.Ui.Components.Loader
import Com.Xtm26.GitPulse.Ui.Components.Page
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*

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
        Entries -> ItemList(Entries, OnOpen)
    }
}
