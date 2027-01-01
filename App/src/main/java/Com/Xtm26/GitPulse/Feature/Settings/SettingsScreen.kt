package Com.Xtm26.GitPulse.Feature.Settings

import Com.Xtm26.GitPulse.Core.Store
import Com.Xtm26.GitPulse.Core.ThemeMode
import Com.Xtm26.GitPulse.Core.Word
import Com.Xtm26.GitPulse.Data.Remote.GitHubClient
import Com.Xtm26.GitPulse.Feature.About.AboutScreen
import android.content.Context
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(Prefs: Store, OnWeb: (String) -> Unit) {
    val Context = LocalContext.current
    val Clipboard = LocalClipboardManager.current
    val Scope = rememberCoroutineScope()
    var Link by remember { mutableStateOf("") }
    var Status by remember { mutableStateOf("") }
    var Busy by remember { mutableStateOf(false) }
    val Open = { CustomTabsIntent.Builder().build().launchUrl(Context, Uri.parse(Link)) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (Prefs.Token.Value.isBlank()) {
            OutlinedTextField(Prefs.Client.Value, { Next -> Prefs.Client.Value = Next.trim() }, Modifier.fillMaxWidth(), label = { Text("OAuth Client ID") }, singleLine = true)
            Button(
                onClick = {
                    Busy = true
                    Scope.launch {
                        runCatching {
                            val Token = GitHubClient.Login(Prefs.Client.Value) { Code, Url ->
                                Clipboard.setText(AnnotatedString(Code))
                                Status = "$Code\n${Word.EnterCode.Say}"
                                Link = Url
                            }
                            Prefs.User.Value = GitHubClient.FetchViewer(Token)
                            Prefs.Token.Value = Token
                        }.onFailure { Problem -> Status = Problem.message.orEmpty() }
                        Link = ""
                        Busy = false
                    }
                },
                enabled = !Busy && Prefs.Client.Value.isNotBlank()
            ) {
                Text(Word.SignIn.Say)
            }
            Text(Status, style = MaterialTheme.typography.titleMedium)
            if (Link.isNotEmpty()) FilledTonalButton({ Open() }) {
                Text(Word.OpenGitHub.Say)
            }
        } else {
            Text("@${Prefs.User.Value}", style = MaterialTheme.typography.titleLarge)
            FilledTonalButton({ Prefs.Token.Value = "" }) {
                Text(Word.SignOut.Say)
            }
        }
        Text("Theme", style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach { Mode ->
                FilterChip(Prefs.Theme.Value == Mode.name, { Prefs.Theme.Value = Mode.name }, { Text(Mode.name) })
            }
        }
        Text("Language", style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("English", "Indonesia").forEach { Choice ->
                FilterChip(Prefs.Language.Value == Choice, { Prefs.Language.Value = Choice }, { Text(Choice) })
            }
        }
        AboutScreen(OnWeb)
    }
}
