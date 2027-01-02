package Com.Xtm26.GitPulse.Feature.Feed

import Com.Xtm26.GitPulse.Core.Store
import Com.Xtm26.GitPulse.Data.Remote.GitHubClient
import Com.Xtm26.GitPulse.Ui.Components.Listing
import Com.Xtm26.GitPulse.Ui.Components.Loader
import Com.Xtm26.GitPulse.Ui.Components.Page
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun FeedScreen(Prefs: Store, Selected: Page, Reload: Int, OnOpen: (String) -> Unit) {
    val User = Prefs.User.Value
    val Token = Prefs.Token.Value
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 88.dp)) {
        Loader(listOf(User, Token, Selected, Reload), {
            if (Selected == Page.Inbox) GitHubClient.FetchInbox(Token) else GitHubClient.FetchRepos(User, Token)
        }) {
            Entries -> Listing(Entries, OnOpen)
        }
    }
}
