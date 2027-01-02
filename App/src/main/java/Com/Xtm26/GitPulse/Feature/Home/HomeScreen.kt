package Com.Xtm26.GitPulse.Feature.Home

import Com.Xtm26.GitPulse.Core.Store
import Com.Xtm26.GitPulse.Data.Remote.GitHubClient
import Com.Xtm26.GitPulse.Ui.Components.Listing
import Com.Xtm26.GitPulse.Ui.Components.Loader
import Com.Xtm26.GitPulse.Ui.Components.Section
import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(Prefs: Store, Reload: Int, OnOpen: (String) -> Unit) {
    val User = Prefs.User.Value
    val Token = Prefs.Token.Value
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 88.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Activity", "Organizations", "Trending", "Starred", "Projects", "Codespaces").forEach { Title ->
            Section(Title, Title == "Activity") {
                Loader(listOf(User, Token, Reload, Title), {
                    when (Title) {
                        "Activity" -> GitHubClient.FetchEvents(User, Token)
                        "Organizations" -> GitHubClient.FetchOrgs(User, Token)
                        "Trending" -> GitHubClient.FetchTrending(Token)
                        "Starred" -> GitHubClient.FetchList("users/$User/starred?per_page=50", Token)
                        "Projects" -> GitHubClient.FetchProjects(Token)
                        else -> GitHubClient.FetchCodespaces(Token)
                    }
                }) {
                    Entries -> Listing(Entries, OnOpen)
                }
            }
        }
    }
}
