package Com.Xtm26.GitPulse.Feature.Profile

import Com.Xtm26.GitPulse.Core.Store
import Com.Xtm26.GitPulse.Data.Remote.GitHubClient
import Com.Xtm26.GitPulse.Ui.Components.Browse
import Com.Xtm26.GitPulse.Ui.Components.Loader
import Com.Xtm26.GitPulse.Ui.Components.Raised
import Com.Xtm26.GitPulse.Ui.Components.Stat
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

@Composable
fun ProfileScreen(Prefs: Store, Reload: Int) {
    val Context = LocalContext.current
    val User = Prefs.User.Value
    Loader(listOf(User, Reload), {
        delay(600)
        GitHubClient.FetchProfile(User, Prefs.Token.Value)
    }) {
        Owner ->
        Column(Modifier.fillMaxWidth().then(Raised()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(Owner.Avatar, Owner.Login, Modifier.size(80.dp).clip(CircleShape))
                Column(Modifier.weight(1f)) {
                    Text(Owner.Name.ifEmpty { Owner.Login }, style = MaterialTheme.typography.titleLarge)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Owner.Stats.forEach { (Label, Value) -> Stat(Label, Value) }
                    }
                }
            }
            Text("@${Owner.Login}\n${Owner.Bio}", style = MaterialTheme.typography.bodySmall)
            FilledTonalButton({ Browse(Context, "https://github.com/${Owner.Login}") }, Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)) {
                Text("Open profile")
            }
        }
    }
}
