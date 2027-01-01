package Com.Xtm26.GitPulse

import Com.Xtm26.GitPulse.Core.Auth
import Com.Xtm26.GitPulse.Ui.Navigation.AppRoot
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(State: Bundle?) {
        super.onCreate(State)
        Receive(intent)
        enableEdgeToEdge()
        setContent { AppRoot() }
    }

    override fun onNewIntent(Request: Intent) {
        super.onNewIntent(Request)
        Receive(Request)
    }

    private fun Receive(Request: Intent) {
        Request.data?.let { Link -> Auth.Callback = Link }
    }
}
