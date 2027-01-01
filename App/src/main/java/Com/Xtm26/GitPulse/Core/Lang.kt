package Com.Xtm26.GitPulse.Core

import Com.Xtm26.GitPulse.Ui.Components.Browse
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object Lang {
    var Code by mutableStateOf("English")
}

enum class Word(private val English: String, private val Indonesian: String) {
    Paste("Paste token and sign in", "Tempel token lalu masuk"),
    NoToken("Copy the token on GitHub first.", "Salin dulu token di GitHub."),
    Hint("On GitHub, tap Generate token, copy it, then come back.", "Di GitHub, tekan Generate token, salin, lalu kembali ke sini."),
    Guest("Continue as guest", "Lanjut sebagai tamu"),
    NoClient("Sign-in is not configured in this build.", "Login belum diatur di build ini."),
    SignIn("Sign in with GitHub", "Masuk dengan GitHub"),
    SignOut("Sign out", "Keluar"),
    EnterCode("Code copied. Paste it on GitHub.", "Kode disalin. Tempel di GitHub."),
    OpenGitHub("Open GitHub", "Buka GitHub"),
    Commit("Commit changes", "Commit perubahan"),
    Message("Commit message", "Pesan commit"),
    Saved("Changes committed.", "Perubahan tersimpan."),
    Empty("Nothing here yet.", "Belum ada data."),
    RateLimit("GitHub API rate limit reached. Sign in under Settings.", "Batas API GitHub tercapai. Masuk lewat Settings."),
    Failed("GitHub request failed.", "Permintaan ke GitHub gagal."),
    NeedLogin("Sign in under Settings to see this.", "Masuk lewat Settings untuk melihat ini."),
    Unreadable("This file is binary or too large to edit.", "File biner atau terlalu besar untuk diedit."),
    Browse("Browse code", "Jelajahi kode"),
    Contributions("contributions in the past year", "kontribusi setahun terakhir"),
    ByRepo("Top languages by repository", "Bahasa teratas per repositori"),
    ByCommit("Top languages by commit", "Bahasa teratas per commit");

    val Say get() = if (Lang.Code == "Indonesia") Indonesian else English
}
