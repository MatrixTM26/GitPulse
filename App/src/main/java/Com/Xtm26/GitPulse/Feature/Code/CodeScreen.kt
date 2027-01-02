package Com.Xtm26.GitPulse.Feature.Code

import Com.Xtm26.GitPulse.Core.Syntax
import Com.Xtm26.GitPulse.Core.Word
import Com.Xtm26.GitPulse.Data.Remote.GitHubClient
import Com.Xtm26.GitPulse.Ui.Components.Confirm
import Com.Xtm26.GitPulse.Ui.Components.ItemList
import Com.Xtm26.GitPulse.Ui.Components.Loader
import Com.Xtm26.GitPulse.Ui.Components.Markdown
import Com.Xtm26.GitPulse.Ui.Components.Raised
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Redo
import androidx.compose.material.icons.outlined.Undo
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun CodeScreen(Name: String, Path: String, Token: String, Reload: Int, OnOpen: (String) -> Unit) {
    val Scope = rememberCoroutineScope()
    val Resolver = LocalContext.current.contentResolver
    val Clipboard = LocalClipboardManager.current
    var Version by remember { mutableIntStateOf(0) }
    var Status by remember { mutableStateOf("") }
    var Input by remember(Path) {
        mutableStateOf("")
    }
    var Draft by remember(Path) {
        mutableStateOf("")
    }
    var Removing by remember { mutableStateOf("") }

    fun Act(Task: suspend () -> Unit) {
        Scope.launch {
            runCatching { Task() }
                .onSuccess {
                    Status = "Done"
                    Version++
                }
                .onFailure { Problem -> Status = Problem.message.orEmpty() }
        }
    }
    fun Child(File: String) = if (Path.isEmpty()) File else "$Path/$File"

    val Save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) {
        Target ->
        if (Target != null) Resolver.openOutputStream(Target)?.use {
            Stream -> Stream.write(Draft.toByteArray())
        }
    }
    val Pick = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
        Source ->
        if (Source != null) Act {
            val File = Resolver.query(Source, null, null, null, null)?.use { Cursor ->
                Cursor.moveToFirst()
                Cursor.getString(Cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME))
            } ?: "Upload"
            val Bytes = Resolver.openInputStream(Source)?.use { Stream -> Stream.readBytes() } ?: ByteArray(0)
            GitHubClient.Upload(Name, Child(File), Token, Bytes)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("$Name / $Path", style = MaterialTheme.typography.labelLarge)
        if (Status.isNotEmpty()) Text(Status, color = MaterialTheme.colorScheme.primary)
        Loader(listOf(Name, Path, Reload, Version), { GitHubClient.FetchNode(Name, Path, Token) }) {
            Source ->
            val Folder = Source.Sha.isEmpty()
            LaunchedEffect(Source) {
                Draft = Source.Content
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (Token.isNotEmpty()) Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(Input, { Next -> Input = Next }, Modifier.weight(1f), placeholder = { Text(if (Folder) "New file name" else Word.Message.Say) }, singleLine = true)
                    IconButton(
                        onClick = {
                            val Text = Input
                            Input = ""
                            Act {
                                if (Folder) GitHubClient.Upload(Name, Child(Text), Token, ByteArray(0))
                                else GitHubClient.Commit(Name, Path, Token, Draft, Source.Sha, Text)
                            }
                        },
                        enabled = Input.isNotBlank()
                    ) {
                        Icon(if (Folder) Icons.Outlined.Add else Icons.Outlined.Check, "Save")
                    }
                    if (Folder) IconButton({ Pick.launch("*/*") }) {
                        Icon(Icons.Outlined.Upload, "Upload")
                    } else IconButton({ Removing = Source.Sha }) {
                        Icon(Icons.Outlined.Delete, "Delete")
                    }
                }
                if (Folder) ItemList(Source.Entries, OnOpen) else {
                    Row {
                        IconButton({ Clipboard.setText(AnnotatedString(Draft)) }) {
                            Icon(Icons.Outlined.ContentCopy, "Copy")
                        }
                        IconButton({ Save.launch(Path.substringAfterLast('/')) }) {
                            Icon(Icons.Outlined.Download, "Download")
                        }
                    }
                    Editor(Path, Draft) {
                        Next -> Draft = Next
                    }
                }
            }
        }
    }
    if (Removing.isNotEmpty()) Confirm("Delete $Path?", { Removing = "" }) {
        val Sha = Removing
        Scope.launch {
            runCatching { GitHubClient.Delete(Name, Path, Token, Sha) }
                .onSuccess { OnOpen(Path.substringBeforeLast('/', "")) }
                .onFailure { Problem -> Status = Problem.message.orEmpty() }
        }
    }
}

@Composable
private fun Editor(Path: String, Code: String, OnChange: (String) -> Unit) {
    val Colors = MaterialTheme.colorScheme
    val Dark = Colors.background.luminance() < 0.5f
    val Style = MaterialTheme.typography.bodySmall
    var Past by remember(Path) {
        mutableStateOf(listOf<String>())
    }
    var Future by remember(Path) {
        mutableStateOf(listOf<String>())
    }
    var Viewing by remember(Path) {
        mutableStateOf(true)
    }
    Column(Modifier.fillMaxSize().then(Raised())) {
        Row(Modifier.fillMaxWidth().background(Colors.surfaceVariant).padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(Path.substringAfterLast('/'), Modifier.weight(1f), style = Style)
            IconButton({
                Future = Future + Code
                OnChange(Past.last())
                Past = Past.dropLast(1)
            }, enabled = Past.isNotEmpty()) {
                Icon(Icons.Outlined.Undo, "Undo")
            }
            IconButton({
                Past = Past + Code
                OnChange(Future.last())
                Future = Future.dropLast(1)
            }, enabled = Future.isNotEmpty()) {
                Icon(Icons.Outlined.Redo, "Redo")
            }
            TextButton({ Viewing = !Viewing }) {
                Text(if (Viewing) "Edit" else "View")
            }
        }
        if (Viewing && Path.endsWith(".md", true)) {
            Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp)) {
                Markdown(Code)
            }
        } else Row(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 8.dp)) {
            Text((1..Code.count { Mark -> Mark == '\n' } + 1).joinToString("\n"), Modifier.padding(horizontal = 8.dp), color = Colors.onSurfaceVariant, textAlign = TextAlign.End, style = Style)
            Box(Modifier.weight(1f).horizontalScroll(rememberScrollState())) {
                BasicTextField(
                    value = Code,
                    onValueChange = {
                        Next ->
                        if (Next != Code) {
                            Past = (Past + Code).takeLast(100)
                            Future = emptyList()
                            OnChange(Next)
                        }
                    },
                    readOnly = Viewing,
                    textStyle = Style.copy(color = Colors.onSurface),
                    cursorBrush = SolidColor(Colors.primary),
                    visualTransformation = VisualTransformation { Raw -> TransformedText(Syntax.Paint(Raw.text, Path, Dark), OffsetMapping.Identity) }
                )
            }
        }
    }
}
