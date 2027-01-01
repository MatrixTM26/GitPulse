package Com.Xtm26.GitPulse.Feature.Login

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(Prefs: Store) {
    val Context = LocalContext.current
    val Clipboard = LocalClipboardManager.current
    val Scope = rememberCoroutineScope()
    val Client = stringResource(R.string.ClientId)
    var Code by remember { mutableStateOf("") }
    var Link by remember { mutableStateOf("") }
    var Status by remember { mutableStateOf("") }
    var Busy by remember { mutableStateOf(false) }

    fun SignIn() {
        Busy = true
        Scope.launch {
            runCatching {
                val Token = GitHubClient.Login(Client) { Next, Url ->
                    Code = Next
                    Link = Url
                    Clipboard.setText(AnnotatedString(Next))
                    Browse(Context, Url)
                }
                Prefs.User.Value = GitHubClient.FetchViewer(Token)
                Prefs.Token.Value = Token
            }.onFailure { Problem -> Status = Problem.message.orEmpty() }
            Busy = false
            Code = ""
            Link = ""
        }
    }

    Column(Modifier.widthIn(max = 420.dp).fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically), horizontalAlignment = Alignment.CenterHorizontally) {
        Image(painterResource(R.drawable.logo), "Logo", Modifier.size(96.dp))
        Text("GitPulse", style = MaterialTheme.typography.headlineLarge)
        if (Code.isNotEmpty()) {
            Text(Code, style = MaterialTheme.typography.headlineMedium)
            Text(Word.EnterCode.Say)
        }
        Button(
            onClick = {
                if (Link.isEmpty()) SignIn() else Browse(Context, Link)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = Client.isNotEmpty() && (!Busy || Link.isNotEmpty()),
            shape = RoundedCornerShape(6.dp)
        ) {
            Text(if (Link.isEmpty()) Word.SignIn.Say else Word.OpenGitHub.Say)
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
        if (Client.isEmpty()) Text(Word.NoClient.Say, style = MaterialTheme.typography.bodySmall)
        Text(Status, color = MaterialTheme.colorScheme.error)
    }
}
