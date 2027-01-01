package Com.Xtm26.GitPulse.Data.Remote

import Com.Xtm26.GitPulse.Core.Syntax
import Com.Xtm26.GitPulse.Core.Word
import Com.Xtm26.GitPulse.Data.Model.Insight
import Com.Xtm26.GitPulse.Data.Model.Item
import Com.Xtm26.GitPulse.Data.Model.Node
import Com.Xtm26.GitPulse.Data.Model.Profile
import Com.Xtm26.GitPulse.Data.Model.Repo
import android.util.Base64
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

object GitHubClient {
    private val ValidPath = Regex("[A-Za-z0-9-]{1,39}(/[A-Za-z0-9._-]+)?")

    suspend fun FetchEvents(User: String, Token: String) =
        JSONArray(Request("users/${Check(User)}/events/public?per_page=50", Token)).Objects().map { Event ->
            val Name = Event.getJSONObject("repo").getString("name")
            Item(Name, Event.getString("type").removeSuffix("Event"), Event.getString("created_at"), Name)
        }

    suspend fun FetchRepos(User: String, Token: String) =
        JSONArray(Request("users/${Check(User)}/repos?sort=updated&per_page=100", Token)).Objects().map { Source ->
            val Detail = "${Source.Text("language")} ★ ${Source.getInt("stargazers_count")}"
            Item(Source.getString("name"), Detail.trim(), Source.getString("updated_at"), Source.getString("full_name"), Source.Text("language"))
        }

    suspend fun FetchProfile(User: String, Token: String): Profile {
        val Source = JSONObject(Request("users/${Check(User)}", Token))
        val Stats = listOf("Followers" to "followers", "Following" to "following", "Repos" to "public_repos")
        return Profile(Source.Text("name"), Source.getString("login"), Source.Text("bio"), Source.getString("avatar_url"), Stats.map { (Label, Key) -> Label to Source.getInt(Key) })
    }

    suspend fun FetchRepo(Name: String, Token: String): Repo {
        val Base = "repos/${Check(Name)}"
        val Source = JSONObject(Request(Base, Token))
        val Readme = runCatching { Request("$Base/readme", Token, "application/vnd.github.raw+json") }.getOrDefault("NoReadme")
        val Commits = runCatching {
            JSONArray(Request("$Base/commits?per_page=10", Token)).Objects().map { Entry ->
                val Commit = Entry.getJSONObject("commit")
                val Author = Commit.getJSONObject("author")
                Item(Commit.getString("message").lineSequence().first(), Author.getString("name"), Author.getString("date"), Entry.getString("html_url"))
            }
        }.getOrDefault(emptyList())
        val Stats = listOf("Stars" to "stargazers_count", "Forks" to "forks_count", "Issues" to "open_issues_count")
        return Repo(Source.getString("name"), Source.Text("description"), Stats.map { (Label, Key) -> Label to Source.getInt(Key) }, Readme, Commits)
    }

    private fun Check(Path: String): String {
        require(ValidPath.matches(Path) && ".." !in Path) {
            "InvalidName"
        }
        return Path
    }

    suspend fun FetchInbox(Token: String): List<Item> {
        require(Token.isNotBlank()) {
            Word.NeedLogin.Say
        }
        return JSONArray(Request("notifications?all=true&per_page=50", Token)).Objects().map { Note ->
            val Name = Note.getJSONObject("repository").getString("full_name")
            Item(Note.getJSONObject("subject").getString("title"), "$Name · ${Note.getString("reason")}", Note.getString("updated_at"), Name)
        }
    }

    suspend fun FetchInsight(User: String, Token: String): Insight {
        require(Token.isNotBlank()) {
            Word.NeedLogin.Say
        }
        val Query = "query(\$Login:String!){user(login:\$Login){contributionsCollection{contributionCalendar{totalContributions weeks{contributionDays{contributionCount}}}commitContributionsByRepository(maxRepositories:100){contributions{totalCount}repository{primaryLanguage{name}}}}repositories(first:100,ownerAffiliations:OWNER,isFork:false){nodes{primaryLanguage{name}}}}}"
        val Body = JSONObject().put("query", Query).put("variables", JSONObject().put("Login", Check(User)))
        val Owner = JSONObject(Request("graphql", Token, Method = "POST", Body = Body.toString())).getJSONObject("data").getJSONObject("user")
        val Collection = Owner.getJSONObject("contributionsCollection")
        val Calendar = Collection.getJSONObject("contributionCalendar")
        val Weeks = Calendar.getJSONArray("weeks").Objects().map { Week ->
            Week.getJSONArray("contributionDays").Objects().sumOf { Day -> Day.getInt("contributionCount") }
        }
        val ByRepo = Owner.getJSONObject("repositories").getJSONArray("nodes").Objects().map { Entry -> Entry.Language() to 1 }
        val ByCommit = Collection.getJSONArray("commitContributionsByRepository").Objects().map { Entry ->
            Entry.getJSONObject("repository").Language() to Entry.getJSONObject("contributions").getInt("totalCount")
        }
        return Insight(Calendar.getInt("totalContributions"), Weeks, Rank(ByRepo), Rank(ByCommit))
    }

    suspend fun FetchNode(Name: String, Path: String, Token: String): Node {
        val Raw = Request(Contents(Name, Path), Token)
        if (Raw.trimStart().startsWith("[")) {
            val Entries = JSONArray(Raw).Objects().map { Entry ->
                val File = Entry.getString("name")
                Item(File, Entry.getString("type"), "", Entry.getString("path"), Syntax.Language(File))
            }
            return Node(Entries.sortedBy { Entry -> Entry.Detail }, "", "")
        }
        val Source = JSONObject(Raw)
        require(Source.getString("encoding") == "base64") {
            Word.Unreadable.Say
        }
        val Content = String(Base64.decode(Source.getString("content"), Base64.DEFAULT))
        require('\u0000' !in Content && '\uFFFD' !in Content) {
            Word.Unreadable.Say
        }
        return Node(emptyList(), Content, Source.getString("sha"))
    }

    suspend fun Commit(Name: String, Path: String, Token: String, Content: String, Sha: String, Message: String): String {
        val Body = JSONObject().put("message", Message).put("sha", Sha).put("content", Base64.encodeToString(Content.toByteArray(), Base64.NO_WRAP))
        return JSONObject(Request(Contents(Name, Path), Token, Method = "PUT", Body = Body.toString())).getJSONObject("content").getString("sha")
    }

    suspend fun Login(Client: String, OnCode: (String, String) -> Unit): String {
        val Begin = JSONObject().put("client_id", Client).put("scope", "repo notifications read:user")
        val Start = JSONObject(Request("https://github.com/login/device/code", "", "application/json", "POST", Begin.toString()))
        OnCode(Start.getString("user_code"), Start.getString("verification_uri"))
        val Body = JSONObject().put("client_id", Client).put("device_code", Start.getString("device_code"))
            .put("grant_type", "urn:ietf:params:oauth:grant-type:device_code").toString()
        val End = System.currentTimeMillis() + Start.getLong("expires_in") * 1000
        var Wait = Start.getLong("interval")
        while (System.currentTimeMillis() < End) {
            delay(Wait * 1000)
            val Reply = runCatching { JSONObject(Request("https://github.com/login/oauth/access_token", "", "application/json", "POST", Body)) }.getOrNull() ?: continue
            val Token = Reply.optString("access_token")
            if (Token.isNotEmpty()) return Token
            val Problem = Reply.optString("error")
            if (Problem == "slow_down") Wait += 5 else if (Problem != "authorization_pending") break
        }
        throw IOException(Word.Failed.Say)
    }

    suspend fun FetchViewer(Token: String) = JSONObject(Request("user", Token)).getString("login")

    suspend fun Upload(Name: String, Path: String, Token: String, Bytes: ByteArray) {
        val Body = JSONObject().put("message", "Add $Path").put("content", Base64.encodeToString(Bytes, Base64.NO_WRAP))
        Request(Contents(Name, Path), Token, Method = "PUT", Body = Body.toString())
    }

    suspend fun Delete(Name: String, Path: String, Token: String, Sha: String) {
        val Body = JSONObject().put("message", "Delete $Path").put("sha", Sha)
        Request(Contents(Name, Path), Token, Method = "DELETE", Body = Body.toString())
    }

    suspend fun FetchIssues(Name: String, Token: String) =
        JSONArray(Request("repos/${Check(Name)}/issues?per_page=30", Token)).Objects().map { Issue ->
            val Number = Issue.getInt("number")
            Item(Issue.getString("title"), "#$Number", Issue.getString("updated_at"), "$Number")
        }

    suspend fun CreateIssue(Name: String, Token: String, Title: String) {
        Request("repos/${Check(Name)}/issues", Token, Method = "POST", Body = JSONObject().put("title", Title).toString())
    }

    suspend fun CloseIssue(Name: String, Token: String, Number: String) {
        Request("repos/${Check(Name)}/issues/$Number", Token, Method = "PATCH", Body = JSONObject().put("state", "closed").toString())
    }

    private fun Contents(Name: String, Path: String): String {
        require(".." !in Path.split('/')) {
            Word.Failed.Say
        }
        val Safe = Path.split('/').joinToString("/") {
            Part -> URLEncoder.encode(Part, "UTF-8").replace("+", "%20")
        }
        return "repos/${Check(Name)}/contents/$Safe"
    }

    private fun Rank(Entries: List<Pair<String, Int>>) = Entries.filter { Entry -> Entry.first.isNotEmpty() }
        .groupBy({ Entry -> Entry.first }, { Entry -> Entry.second })
        .map { (Name, Counts) -> Name to Counts.sum() }
        .sortedByDescending { Entry -> Entry.second }

    private fun JSONObject.Language() = optJSONObject("primaryLanguage")?.getString("name").orEmpty()

    private suspend fun Request(Path: String, Token: String, Accept: String = "application/vnd.github+json", Method: String = "GET", Body: String? = null) = withContext(Dispatchers.IO) {
        val Target = if (Path.startsWith("https://")) Path else "https://api.github.com/$Path"
        val Connection = URL(Target).openConnection() as HttpURLConnection
        try {
            Connection.connectTimeout = 10000
            Connection.readTimeout = 10000
            Connection.requestMethod = Method
            Connection.setRequestProperty("Accept", Accept)
            Connection.setRequestProperty("User-Agent", "GitPulse")
            if (Token.isNotBlank()) Connection.setRequestProperty("Authorization", "Bearer $Token")
            if (Body != null) {
                Connection.doOutput = true
                Connection.setRequestProperty("Content-Type", "application/json")
                Connection.outputStream.use { Stream -> Stream.write(Body.toByteArray()) }
            }
            val Status = Connection.responseCode
            val Limited = Status == 429 || (Status == 403 && Connection.getHeaderField("X-RateLimit-Remaining") == "0")
            if (Status !in 200..299) throw IOException(if (Limited) Word.RateLimit.Say else "${Word.Failed.Say} (HTTP $Status)")
            Connection.inputStream.bufferedReader().use { Reader -> Reader.readText() }
        } finally {
            Connection.disconnect()
        }
    }

    private fun JSONArray.Objects() = List(length()) {
        Index -> getJSONObject(Index)
    }

    private fun JSONObject.Text(Key: String) = if (isNull(Key)) "" else getString(Key)
}
