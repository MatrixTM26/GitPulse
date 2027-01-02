package Com.Xtm26.GitPulse.Core

import Com.Xtm26.GitPulse.BuildConfig
import android.net.Uri
import android.util.Base64
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.security.MessageDigest
import java.security.SecureRandom

object Auth {
    const val Redirect = "gitpulse://auth"
    const val Register = "https://github.com/settings/applications/new?oauth_application[name]=GitPulse&oauth_application[url]=https://xtm26.vercel.app&oauth_application[callback_url]=gitpulse://auth"
    var Callback by mutableStateOf<Uri?>(null)
    val Ready get() = BuildConfig.ClientId.isNotEmpty() && BuildConfig.ClientSecret.isNotEmpty()

    fun Begin(Prefs: Store): String {
        val State = Nonce()
        val Verifier = Nonce()
        Prefs.Pending.Value = "$State $Verifier"
        val Challenge = Encode(MessageDigest.getInstance("SHA-256").digest(Verifier.toByteArray()))
        return Uri.parse("https://github.com/login/oauth/authorize").buildUpon()
            .appendQueryParameter("client_id", BuildConfig.ClientId)
            .appendQueryParameter("redirect_uri", Redirect)
            .appendQueryParameter("scope", "repo notifications read:user read:org read:project codespace")
            .appendQueryParameter("state", State)
            .appendQueryParameter("code_challenge", Challenge)
            .appendQueryParameter("code_challenge_method", "S256")
            .toString()
    }

    private fun Nonce() = Encode(ByteArray(32).also { Bytes -> SecureRandom().nextBytes(Bytes) })

    private fun Encode(Bytes: ByteArray) = Base64.encodeToString(Bytes, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
}
