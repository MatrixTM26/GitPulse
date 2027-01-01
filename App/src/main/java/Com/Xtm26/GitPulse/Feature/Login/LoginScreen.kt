package Com.Xtm26.GitPulse.Feature.Login

import Com.Xtm26.GitPulse.Core.Auth
import Com.Xtm26.GitPulse.Core.Store
import Com.Xtm26.GitPulse.Core.Word
import Com.Xtm26.GitPulse.Data.Remote.GitHubClient
import Com.Xtm26.GitPulse.R
import Com.Xtm26.GitPulse.Ui.Components.Browse
import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(Prefs: Store) {
    val Context = LocalContext.current
    val Clipboard = LocalClipboardManager.current
    val Scope = rememberCoroutineScope()
    var Waiting by rememberSaveable { mutableStateOf(false) }
    var Status by remember { mutableStateOf("") }

    fun Finish(Fetch: suspend () -> String) {
        Scope.launch {
            runCatching {
                val Token = Fetch()
                Prefs.User.Value = GitHubClient.FetchViewer(Token)
                if (!Auth.Ready) Clipboard.setText(AnnotatedString(""))
                Prefs.Token.Value = Token
            }.onFailure { Problem -> Status = Problem.message.orEmpty() }
        }
    }

    LaunchedEffect(Auth.Callback) {
        val Link = Auth.Callback ?: return@LaunchedEffect
        val Pending = Prefs.Pending.Value.split(" ")
        if (Pending.size == 2 && Link.getQueryParameter("state") == Pending[0]) {
            Prefs.Pending.Value = ""
            val Code = Link.getQueryParameter("code")
            if (Code != null) Finish {
                GitHubClient.Exchange(Code, Pending[1])
            } else Status = Link.getQueryParameter("error_description").orEmpty()
        }
        Auth.Callback = null
    }

    Column(Modifier.widthIn(max = 420.dp).fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically), horizontalAlignment = Alignment.CenterHorizontally) {
        Image(painterResource(R.drawable.logo), "Logo", Modifier.size(96.dp))
        Text("GitPulse", style = MaterialTheme.typography.headlineLarge)
        Button(
            onClick = {
                Status = ""
                when {
                    Auth.Ready -> Browse(Context, Auth.Begin(Prefs))
                    !Waiting -> {
                        Waiting = true
                        Browse(Context, Auth.TokenPage)
                    } else -> Finish {
                        val Token = Clipboard.getText()?.text.orEmpty().trim()
                        require(Token.startsWith("ghp_") || Token.startsWith("github_pat_")) {
                            Word.NoToken.Say
                        }
                        Token
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(6.dp)
        ) {
            Text(if (!Auth.Ready && Waiting) Word.Paste.Say else Word.SignIn.Say)
        }
        if (!Auth.Ready && Waiting) {
            Text(Word.Hint.Say, style = MaterialTheme.typography.bodySmall)
            TextButton({ Browse(Context, Auth.TokenPage) }) {
                Text(Word.OpenGitHub.Say)
            }
        }
        OutlinedButton(
            onClick = {
                Prefs.User.Value = "MatrixTM26"
                Prefs.Guest.Value = "Yes"
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(6.dp)
        ) {
            Text(Word.Guest.Say)
        }
        Text(Status, color = MaterialTheme.colorScheme.error)
    }
}
