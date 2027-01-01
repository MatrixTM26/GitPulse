package Com.Xtm26.GitPulse.Feature.Code

import Com.Xtm26.GitPulse.Core.Syntax
import Com.Xtm26.GitPulse.Core.Word
import Com.Xtm26.GitPulse.Data.Model.Node
import Com.Xtm26.GitPulse.Data.Remote.GitHubClient
import Com.Xtm26.GitPulse.Ui.Components.ItemList
import Com.Xtm26.GitPulse.Ui.Components.Loader
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun CodeScreen(Name: String, Path: String, Token: String, Reload: Int, OnOpen: (String) -> Unit) {
    Loader(listOf(Name, Path, Reload), { GitHubClient.FetchNode(Name, Path, Token) }) {
        Source ->
        if (Source.Sha.isEmpty()) ItemList(Source.Entries, OnOpen) else Editor(Name, Path, Token, Source)
    }
}

@Composable
private fun Editor(Name: String, Path: String, Token: String, Source: Node) {
    val Colors = MaterialTheme.colorScheme
    val Dark = Colors.background.luminance() < 0.5f
    val Scope = rememberCoroutineScope()
    var Code by remember(Source) {
        mutableStateOf(Source.Content)
    }
    var Saved by remember(Source) {
        mutableStateOf(Source.Content)
    }
    var Sha by remember(Source) {
        mutableStateOf(Source.Sha)
    }
    var Message by remember { mutableStateOf("") }
    var Status by remember { mutableStateOf("") }
    var Busy by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(Path, style = MaterialTheme.typography.titleMedium)
        if (Token.isNotBlank()) Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(Message, { Next -> Message = Next }, Modifier.weight(1f), placeholder = { Text(Word.Message.Say) }, singleLine = true)
            FilledIconButton(
                onClick = {
                    Busy = true
                    val Draft = Code
                    Scope.launch {
                        runCatching { GitHubClient.Commit(Name, Path, Token, Draft, Sha, Message) }
                            .onSuccess { Next ->
                                Sha = Next
                                Saved = Draft
                                Message = ""
                                Status = Word.Saved.Say
                            }
                            .onFailure { Problem -> Status = Problem.message.orEmpty() }
                        Busy = false
                    }
                },
                enabled = !Busy && Code != Saved && Message.isNotBlank()
            ) {
                Icon(Icons.Outlined.ArrowUpward, Word.Commit.Say)
            }
        }
        if (Status.isNotEmpty()) Text(Status, color = Colors.primary)
        Surface(Modifier.fillMaxSize(), RoundedCornerShape(18.dp), Colors.surface) {
            Box(Modifier.verticalScroll(rememberScrollState()).horizontalScroll(rememberScrollState()).padding(12.dp)) {
                BasicTextField(value = Code, onValueChange = { Next -> Code = Next }, textStyle = MaterialTheme.typography.bodySmall.copy(color = Colors.onSurface), cursorBrush = SolidColor(Colors.primary), visualTransformation = VisualTransformation { Raw -> TransformedText(Syntax.Paint(Raw.text, Path, Dark), OffsetMapping.Identity) })
            }
        }
    }
}
