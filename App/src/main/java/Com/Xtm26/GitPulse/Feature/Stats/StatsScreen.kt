package Com.Xtm26.GitPulse.Feature.Stats

import Com.Xtm26.GitPulse.Core.Store
import Com.Xtm26.GitPulse.Core.Word
import Com.Xtm26.GitPulse.Data.Remote.GitHubClient
import Com.Xtm26.GitPulse.Ui.Components.LangBadge
import Com.Xtm26.GitPulse.Ui.Components.Loader
import Com.Xtm26.GitPulse.Ui.Components.Section
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp

@Composable
fun StatsScreen(Prefs: Store, Reload: Int) {
    val User = Prefs.User.Value
    val Token = Prefs.Token.Value
    Loader(listOf(User, Token, Reload), { GitHubClient.FetchInsight(User, Token) }) {
        Report ->
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 88.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("${Report.Total} ${Word.Contributions.Say}", style = MaterialTheme.typography.titleLarge)
            Section("Commit graph") {
                Chart(Report.Weeks)
            }
            Section("Repositories") {
                Ranking(Word.ByRepo.Say, Report.ByRepo)
            }
            Section("Commits") {
                Ranking(Word.ByCommit.Say, Report.ByCommit)
            }
        }
    }
}

@Composable
private fun Chart(Weeks: List<Int>) {
    var Ready by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        Ready = true
    }
    val Grow by animateFloatAsState(if (Ready) 1f else 0f, tween(900), label = "Grow")
    val Shade = MaterialTheme.colorScheme.primary
    Canvas(Modifier.fillMaxWidth().height(140.dp)) {
        val Step = size.width / Weeks.size.coerceAtLeast(1)
        val Peak = (Weeks.maxOrNull() ?: 1).coerceAtLeast(1)
        Weeks.forEachIndexed { Index, Value ->
            val Tall = size.height * Value / Peak * Grow
            drawRoundRect(Shade, Offset(Index * Step, size.height - Tall), Size(Step * 0.7f, Tall), CornerRadius(6f))
        }
    }
}

@Composable
private fun Ranking(Title: String, Entries: List<Pair<String, Int>>) {
    val Peak = Entries.firstOrNull()?.second ?: 1
    Text(Title, style = MaterialTheme.typography.titleLarge)
    Entries.forEach { (Name, Count) ->
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            LangBadge(Name)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("$Name  $Count")
                LinearProgressIndicator(progress = { Count / Peak.toFloat() }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
