package Com.Xtm26.GitPulse.Feature.Detail

import Com.Xtm26.GitPulse.Core.Word
import Com.Xtm26.GitPulse.Data.Remote.GitHubClient
import Com.Xtm26.GitPulse.Ui.Components.Browse
import Com.Xtm26.GitPulse.Ui.Components.Confirm
import Com.Xtm26.GitPulse.Ui.Components.Filters
import Com.Xtm26.GitPulse.Ui.Components.ItemCard
import Com.Xtm26.GitPulse.Ui.Components.Loader
import Com.Xtm26.GitPulse.Ui.Components.Markdown
import Com.Xtm26.GitPulse.Ui.Components.Section
import Com.Xtm26.GitPulse.Ui.Components.Stat
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun DetailScreen(Name: String, Token: String, Reload: Int, OnBrowse: () -> Unit) {
    val Scope = rememberCoroutineScope()
    var Version by remember { mutableIntStateOf(0) }
    var Title by remember { mutableStateOf("") }
    var Closing by remember { mutableStateOf("") }
    var Status by remember { mutableStateOf("") }
    var Author by remember { mutableStateOf("") }
    var Rerun by remember { mutableStateOf("") }

    fun Act(Task: suspend () -> Unit) {
        Scope.launch {
            runCatching { Task() }
                .onSuccess { Version++ }
                .onFailure { Problem -> Status = Problem.message.orEmpty() }
        }
    }

    Loader(listOf(Name, Reload), { GitHubClient.FetchRepo(Name, Token) }) {
        Source ->
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 88.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Section(Source.Name) {
                Text(Source.Description)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Source.Stats.forEach { (Label, Value) -> Stat(Label, Value) }
                }
                Button(OnBrowse, Modifier.fillMaxWidth(), shape = RoundedCornerShape(6.dp)) {
                    Text(Word.Browse.Say)
                }
                if (Token.isNotEmpty()) RepoActions(Name, Token)
            }
            Section("Issues & pull requests") {
                if (Token.isNotEmpty()) Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(Title, { Next -> Title = Next }, Modifier.weight(1f), placeholder = { Text("New issue title") }, singleLine = true)
                    IconButton(
                        onClick = {
                            val Text = Title
                            Title = ""
                            Act { GitHubClient.CreateIssue(Name, Token, Text) }
                        },
                        enabled = Title.isNotBlank()
                    ) {
                        Icon(Icons.Outlined.Add, "Create")
                    }
                }
                if (Status.isNotEmpty()) Text(Status)
                Loader(listOf(Name, Reload, Version), { GitHubClient.FetchIssues(Name, Token) }) {
                    Issues ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Issues.forEach { Issue -> ItemCard(Issue) {
                            if (Token.isNotEmpty()) Closing = Issue.Target
                        } }
                    }
                }
            }
            Section("Workflows", false) {
                Loader(listOf(Name, Reload), { GitHubClient.FetchRuns(Name, Token) }) {
                    Runs ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Runs.forEach { Run -> ItemCard(Run) {
                            if (Token.isNotEmpty()) Rerun = Run.Target
                        } }
                    }
                }
            }
            Section("Commits", false) {
                Filters("Author", Source.Commits.map { Commit -> Commit.Detail }.distinct(), Author) {
                    Next -> Author = Next
                }
                Source.Commits.filter { Commit -> Author.isEmpty() || Commit.Detail == Author }.forEach { Commit -> ItemCard(Commit) {} }
            }
            Section("Readme", false) {
                Markdown(Source.Readme)
            }
        }
    }
    if (Rerun.isNotEmpty()) Confirm("Re-run workflow?", { Rerun = "" }) {
        val Run = Rerun
        Act { GitHubClient.Send("repos/$Name/actions/runs/$Run/rerun", Token, "POST") }
    }
    if (Closing.isNotEmpty()) Confirm("Close #$Closing?", { Closing = "" }) {
        val Number = Closing
        Act { GitHubClient.CloseIssue(Name, Token, Number) }
    }
}
