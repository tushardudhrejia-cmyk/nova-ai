package com.novaai.assistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val Night = Color(0xFF090D18)
private val Panel = Color(0xFF151D2E)
private val Violet = Color(0xFF8B7CFF)
private val SoftText = Color(0xFFADB8CC)

data class ChatMessage(val text: String, val fromUser: Boolean)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NovaApp() }
    }
}

@Composable
fun NovaApp() {
    var input by remember { mutableStateOf("") }
    var messages by remember {
        mutableStateOf(listOf(ChatMessage("नमस्ते! मैं NOVA AI हूँ। आज मैं आपकी क्या मदद करूँ?", false)))
    }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    fun sendMessage(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        messages = messages + ChatMessage(clean, true)
        input = ""
        val answer = localReply(clean)
        messages = messages + ChatMessage(answer, false)
        scope.launch { listState.animateScrollToItem(messages.lastIndex) }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Night, surface = Panel, primary = Violet,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF11182B), Night)))
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(46.dp).background(
                        Brush.linearGradient(listOf(Violet, Color(0xFF4BC6D9))), CircleShape
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("NOVA AI", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("YOUR PERSONAL AI ASSISTANT", fontSize = 10.sp, color = SoftText, letterSpacing = 1.2.sp)
                }
                Surface(color = Color(0xFF173B36), shape = RoundedCornerShape(20.dp)) {
                    Text("● READY", modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                        color = Color(0xFF69E0B0), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                state = listState,
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Column(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("HELLO, I'M NOVA", color = Violet, fontSize = 11.sp, letterSpacing = 2.sp,
                            fontWeight = FontWeight.Bold)
                        Text("आपका स्मार्ट AI साथी", color = Color.White, fontSize = 23.sp,
                            fontWeight = FontWeight.SemiBold)
                        Text("पूछिए कुछ भी — शुरुआत यहीं से करें।", color = SoftText, fontSize = 13.sp)
                    }
                }
                items(messages) { message -> MessageBubble(message) }
            }

            if (messages.size == 1) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 12.dp)) {
                    Text("TRY ASKING", color = SoftText, fontSize = 10.sp, letterSpacing = 1.5.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Suggestion("एक मोटिवेशनल लाइन") { sendMessage("एक मोटिवेशनल लाइन बताओ") }
                        Suggestion("NOVA क्या कर सकता है?") { sendMessage("NOVA क्या कर सकता है?") }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp)
                    .background(Panel, RoundedCornerShape(28.dp)).padding(horizontal = 15.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add", tint = SoftText)
                Spacer(Modifier.width(8.dp))
                BasicTextField(
                    value = input, onValueChange = { input = it },
                    modifier = Modifier.weight(1f).padding(vertical = 9.dp),
                    singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { sendMessage(input) }),
                    decorationBox = { inner ->
                        if (input.isEmpty()) Text("NOVA से कुछ पूछें...", color = SoftText, fontSize = 14.sp)
                        inner()
                    }
                )
                Spacer(Modifier.width(8.dp))
                IconButton(onClick = { sendMessage(input) },
                    modifier = Modifier.size(42.dp).background(Violet, CircleShape)) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = if (message.fromUser) Color(0xFF5145A8) else Panel,
            shape = RoundedCornerShape(
                topStart = 18.dp, topEnd = 18.dp,
                bottomStart = if (message.fromUser) 18.dp else 5.dp,
                bottomEnd = if (message.fromUser) 5.dp else 18.dp
            ),
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Text(message.text, modifier = Modifier.padding(horizontal = 15.dp, vertical = 12.dp),
                color = Color.White, fontSize = 14.sp, lineHeight = 21.sp)
        }
    }
}

@Composable
private fun Suggestion(label: String, onClick: () -> Unit) {
    Surface(onClick = onClick, color = Color(0xFF202943),
        shape = RoundedCornerShape(18.dp), modifier = Modifier.weight(1f)) {
        Text(label, modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            color = Color(0xFFD9D5FF), fontSize = 11.sp)
    }
}

private fun localReply(message: String): String {
    val q = message.lowercase()
    return when {
        listOf("hello", "hi", "नमस्ते", "हेलो").any { q.contains(it) } ->
            "नमस्ते! 😊 बताइए, आज किस काम में आपकी मदद करूँ?"
        listOf("क्या कर", "features", "कर सकते", "nova").any { q.contains(it) } ->
            "मैं NOVA AI का शुरुआती वर्जन हूँ। आगे इसमें AI चैट, Voice Assistant, Instagram Creator और Automation जैसे फीचर्स जोड़े जाएँगे।"
        listOf("मोटिवेशन", "motivation").any { q.contains(it) } ->
            "हर छोटा कदम आपको आपके बड़े लक्ष्य के करीब ले जाता है। बस लगातार आगे बढ़ते रहिए! ✨"
        listOf("समय", "time").any { q.contains(it) } ->
            "समय बताने और लाइव जानकारी देने के लिए अगले चरण में डिवाइस और ऑनलाइन सेवाओं से कनेक्शन जोड़ा जाएगा।"
        else -> "आपका सवाल मिल गया। अभी मैं शुरुआती डेमो मोड में हूँ। असली AI जवाब पाने के लिए अगले चरण में सुरक्षित AI API कनेक्शन जोड़ेंगे।"
    }
}
