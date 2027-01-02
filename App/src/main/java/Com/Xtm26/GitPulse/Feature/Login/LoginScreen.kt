package Com.Xtm26.GitPulse.Feature.Login

import Com.Xtm26.GitPulse.Core.Auth
import Com.Xtm26.GitPulse.Core.Store
import Com.Xtm26.GitPulse.Core.Word
import Com.Xtm26.GitPulse.Data.Remote.GitHubClient
import Com.Xtm26.GitPulse.R
import Com.Xtm26.GitPulse.Ui.Components.Browse
import Com.Xtm26.GitPulse.Ui.Components.Section
import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(Prefs: Store) {
    val Context = LocalContext.current
    val Scope = rememberCoroutineScope()
    var Status by remember { mutableStateOf("") }

    fun Finish(Fetch: suspend () -> String) {
        Scope.launch {
            runCatching {
                val Token = Fetch()
                Prefs.User.Value = GitHubClient.FetchViewer(Token)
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
        Section("Get started") {
            Button(onClick = { Browse(Context, if (Auth.Ready) Auth.Begin(Prefs) else Auth.Register) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(6.dp)) {
                Text(if (Auth.Ready) Word.SignIn.Say else Word.Setup.Say)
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
            if (!Auth.Ready) Text(Word.NoClient.Say, style = MaterialTheme.typography.bodySmall)
            if (Status.isNotEmpty()) Text(Status, color = MaterialTheme.colorScheme.error)
        }
    }
}
