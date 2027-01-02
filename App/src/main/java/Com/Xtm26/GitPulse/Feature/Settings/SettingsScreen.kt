package Com.Xtm26.GitPulse.Feature.Settings

import Com.Xtm26.GitPulse.Core.Store
import Com.Xtm26.GitPulse.Core.ThemeMode
import Com.Xtm26.GitPulse.Core.Word
import Com.Xtm26.GitPulse.Feature.Profile.ProfileScreen
import Com.Xtm26.GitPulse.R
import Com.Xtm26.GitPulse.Ui.Components.Browse
import Com.Xtm26.GitPulse.Ui.Components.Section
import Com.Xtm26.GitPulse.Ui.Components.Segmented
import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(Prefs: Store) {
    val Context = LocalContext.current
    val Email = stringResource(R.string.ContactEmail)
    var Query by rememberSaveable { mutableStateOf("") }
    fun Show(Keys: String) = Keys.contains(Query.trim(), ignoreCase = true)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 88.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ProfileScreen(Prefs, 0)
        OutlinedTextField(Query, { Next -> Query = Next }, Modifier.fillMaxWidth(), placeholder = { Text("Search settings") }, singleLine = true)
        if (Show("Account logout")) Section("Account") {
            if (Prefs.Token.Value.isNotEmpty()) Text("@${Prefs.User.Value}")
            else OutlinedTextField(Prefs.User.Value, { Next -> Prefs.User.Value = Next.trim() }, Modifier.fillMaxWidth(), label = { Text("Guest profile") }, singleLine = true)
            OutlinedButton({ Prefs.Logout() }, Modifier.fillMaxWidth(), shape = RoundedCornerShape(6.dp)) {
                Text(Word.SignOut.Say)
            }
        }
        if (Show("Appearance theme")) Section("Appearance") {
            Segmented(ThemeMode.entries.map { Mode -> Mode.name }, Prefs.Theme.Value) {
                Next -> Prefs.Theme.Value = Next
            }
        }
        if (Show("Font")) Section("Font") {
            Segmented(listOf("System", "GitPulse"), Prefs.Typeface.Value) {
                Next -> Prefs.Typeface.Value = Next
            }
        }
        if (Show("Language")) Section("Language") {
            Segmented(listOf("System", "English", "Indonesia"), Prefs.Language.Value) {
                Next -> Prefs.Language.Value = Next
            }
        }
        if (Show("Privacy security")) Section("Privacy & security", false) {
            Text("The token is encrypted with Android Keystore and removed on sign out. The app talks only to GitHub and has no analytics.")
        }
        if (Show("About portfolio contact")) Section("About") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.logo), "Logo", Modifier.size(48.dp))
                Column {
                    Text("GitPulse", style = MaterialTheme.typography.titleLarge)
                    Text("Version 7.0 · Teuku Maulana", style = MaterialTheme.typography.bodySmall)
                }
            }
            HorizontalDivider()
            FilledTonalButton({ Browse(Context, "https://xtm26.vercel.app") }, Modifier.fillMaxWidth()) {
                Text("Portfolio")
            }
            FilledTonalButton({ Browse(Context, "https://github.com/MatrixTM26") }, Modifier.fillMaxWidth()) {
                Text("GitHub")
            }
            if (Email.isNotEmpty()) FilledTonalButton({ Browse(Context, "mailto:$Email") }, Modifier.fillMaxWidth()) {
                Text("Email")
            }
        }
    }
}
