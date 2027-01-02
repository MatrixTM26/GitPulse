package Com.Xtm26.GitPulse.Feature.Detail

import Com.Xtm26.GitPulse.Data.Remote.GitHubClient
import Com.Xtm26.GitPulse.Ui.Components.Browse
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun RepoActions(Name: String, Token: String) {
    val Context = LocalContext.current
    val Scope = rememberCoroutineScope()
    var Starred by remember { mutableStateOf(false) }
    var Status by remember { mutableStateOf("") }
    LaunchedEffect(Name) {
        Starred = runCatching { GitHubClient.Send("user/starred/$Name", Token, "GET") }.isSuccess
    }

    fun Act(Done: String, Task: suspend () -> Unit) {
        Scope.launch {
            runCatching { Task() }
                .onSuccess { Status = Done }
                .onFailure { Problem -> Status = Problem.message.orEmpty() }
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilledTonalButton({
            Act("") {
                GitHubClient.Send("user/starred/$Name", Token, if (Starred) "DELETE" else "PUT")
                Starred = !Starred
            }
        }, Modifier.weight(1f)) {
            Text(if (Starred) "★ Unstar" else "☆ Star")
        }
        FilledTonalButton({ Act("Fork created") {
            GitHubClient.Send("repos/$Name/forks", Token, "POST")
        } }, Modifier.weight(1f)) {
            Text("⑂ Fork")
        }
        FilledTonalButton({ Browse(Context, "https://github.com/$Name") }, Modifier.weight(1f)) {
            Text("Open")
        }
    }
    if (Status.isNotEmpty()) Text(Status)
}
