package Com.Xtm26.GitPulse.Ui.Navigation

import Com.Xtm26.GitPulse.Core.Lang
import Com.Xtm26.GitPulse.Core.Store
import Com.Xtm26.GitPulse.Data.Model.Profile
import Com.Xtm26.GitPulse.Feature.Code.CodeScreen
import Com.Xtm26.GitPulse.Feature.Detail.DetailScreen
import Com.Xtm26.GitPulse.Feature.Feed.FeedScreen
import Com.Xtm26.GitPulse.Feature.Login.LoginScreen
import Com.Xtm26.GitPulse.Feature.Profile.ProfileScreen
import Com.Xtm26.GitPulse.Feature.Settings.SettingsScreen
import Com.Xtm26.GitPulse.Feature.Stats.StatsScreen
import Com.Xtm26.GitPulse.Ui.Components.Dock
import Com.Xtm26.GitPulse.Ui.Components.EditorTab
import Com.Xtm26.GitPulse.Ui.Components.Liquid
import Com.Xtm26.GitPulse.Ui.Components.Page
import Com.Xtm26.GitPulse.Ui.Components.StatusBar
import Com.Xtm26.GitPulse.Ui.Theme.AppTheme
import android.app.Activity
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private data class Route(val Tab: Page, val Name: String, val Path: String?)

@Composable
fun AppRoot() {
    val Context = LocalContext.current
    val Prefs = remember { Store(Context.applicationContext) }
    val Device = LocalConfiguration.current.locales[0].language
    Lang.Code = if (Prefs.Language.Value != "System") Prefs.Language.Value else if (Device == "in" || Device == "id") "Indonesia" else "English"
    val SystemDark = isSystemInDarkTheme()
    val Dark = when (Prefs.Theme.Value) {
        "Light" -> false
        "Dark" -> true
        else -> SystemDark
    }
    var Selected by rememberSaveable { mutableStateOf(Page.Activity) }
    var Detail by rememberSaveable { mutableStateOf("") }
    var Path by rememberSaveable { mutableStateOf<String?>(null) }
    var Reload by remember { mutableIntStateOf(0) }
    val Nested = Detail.isNotEmpty()

    fun Back() {
        val Current = Path
        when {
            Current == null -> Detail = ""
            Current.isEmpty() -> Path = null
            else -> Path = Current.substringBeforeLast('/', "")
        }
    }
    BackHandler(Nested) {
        Back()
    }

    val View = LocalView.current
    SideEffect {
        WindowCompat.getInsetsController((View.context as Activity).window, View).apply {
            isAppearanceLightStatusBars = !Dark
            isAppearanceLightNavigationBars = !Dark
        }
    }

    AppTheme(Dark, Prefs.Typeface.Value == "System") {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Liquid()
            Box(Modifier.safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
                if (!Prefs.Active) {
                    SideEffect {
                        Selected = Page.Activity
                        Detail = ""
                        Path = null
                    }
                    LoginScreen(Prefs)
                } else {
                    Column(Modifier.widthIn(max = 720.dp).fillMaxSize().padding(horizontal = 16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (Nested) IconButton({ Back() }) {
                                Icon(Icons.Outlined.ArrowBack, "Back")
                            }
                            Box(Modifier.weight(1f).padding(vertical = 10.dp)) {
                                EditorTab(Selected.name, Selected.Symbol)
                            }
                            IconButton({ Reload++ }) {
                                Icon(Icons.Outlined.Refresh, "Refresh")
                            }
                            IconButton({ Prefs.Theme.Value = if (Dark) "Light" else "Dark" }) {
                                AnimatedContent(Dark, transitionSpec = { (scaleIn() + fadeIn()) togetherWith (scaleOut() + fadeOut()) }, label = "Mode") {
                                    Night ->
                                    Icon(if (Night) Icons.Outlined.LightMode else Icons.Outlined.DarkMode, "Theme")
                                }
                            }
                        }
                        AnimatedContent(
                            Route(Selected, Detail, Path),
                            Modifier.weight(1f).fillMaxWidth(),
                            transitionSpec = {
                                (fadeIn(tween(400)) + scaleIn(spring(0.6f), 0.92f) + slideInVertically(spring(0.7f)) {
                                    Height -> Height / 10
                                }) togetherWith
                                (fadeOut(tween(150)) + scaleOut(targetScale = 1.04f))
                            },
                            label = "Page"
                        ) {
                            Target ->
                            val Folder = Target.Path
                            when {
                                Folder != null -> CodeScreen(Target.Name, Folder, Prefs.Token.Value, Reload) {
                                    Next -> Path = Next
                                }
                                Target.Name.isNotEmpty() -> DetailScreen(Target.Name, Prefs.Token.Value, Reload) {
                                    Path = ""
                                }
                                Target.Tab == Page.Profile -> ProfileScreen(Prefs, Reload)
                                Target.Tab == Page.Stats -> StatsScreen(Prefs, Reload)
                                Target.Tab == Page.Settings -> SettingsScreen(Prefs)
                                else -> FeedScreen(Prefs, Target.Tab, Reload) {
                                    Next -> Detail = Next
                                }
                            }
                        }
                        Spacer(Modifier.height(124.dp))
                    }
                    Box(Modifier.align(Alignment.BottomCenter)) {
                        StatusBar("@${Prefs.User.Value}" + if (Prefs.Token.Value.isEmpty()) " · Guest" else "", Selected.name)
                    }
                    Dock(Selected, Modifier.align(Alignment.BottomCenter).padding(bottom = 28.dp)) {
                        Next ->
                        Selected = Next
                        Detail = ""
                        Path = null
                    }
                }
            }
        }
    }
}
