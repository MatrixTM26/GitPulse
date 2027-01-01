package Com.Xtm26.GitPulse.Core

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.Font

enum class ThemeMode {
    System, Light, Dark
}

class Preference(private val Source: SharedPreferences, private val Key: String, Default: String) {
    private var State by mutableStateOf(Source.getString(Key, Default) ?: Default)
    var Value: String
    get() = State
    set(Next) {
        State = Next
        Source.edit().putString(Key, Next).apply()
    }
}

class Secret(private val Sealed: Preference) {
    private var State by mutableStateOf(Vault.Open(Sealed.Value))
    var Value: String
    get() = State
    set(Next) {
        State = Next
        Sealed.Value = if (Next.isEmpty()) "" else Vault.Seal(Next)
    }
}

class Store(Context: Context) {
    private val Source = Context.getSharedPreferences("Settings", 0)
    val Theme = Preference(Source, "Theme", ThemeMode.System.name)
    val User = Preference(Source, "Username", "")
    val Language = Preference(Source, "Language", "English")
    val Typeface = Preference(Source, "Font", "GitPulse")
    val Pending = Preference(Source, "Pending", "")
    val Guest = Preference(Source, "Guest", "")
    val Token = Secret(Preference(Source, "Vault", ""))
    val Active get() = Token.Value.isNotEmpty() || Guest.Value.isNotEmpty()

    init {
        Source.edit().remove("Token").remove("ClientId").apply()
    }

    fun Logout() {
        Token.Value = ""
        Guest.Value = ""
        User.Value = ""
    }
}
