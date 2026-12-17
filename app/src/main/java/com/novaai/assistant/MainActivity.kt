package com.novaai.assistant

import android.os.Bundle
import androidx.fragment.app.FragmentActivity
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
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
import kotlinx.coroutines.withContext

private val Night = Color(0xFF090D18)
private val Panel = Color(0xFF151D2E)
private val Violet = Color(0xFF8B7CFF)
private val SoftText = Color(0xFFADB8CC)
private val Green = Color(0xFF69E0B0)

data class ChatMessage(val text: String, val fromUser: Boolean)

private val navItems = listOf("Home", "Chat", "Agents", "Settings")

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NovaSecurityGate { NovaApp() } }
    }
}

@Composable
fun NovaApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    MaterialTheme(colorScheme = darkColorScheme(
        background = Night, surface = Panel, primary = Violet,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Column(
            modifier = Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF11182B), Night)))
        ) {
            when (selectedTab) {
                0 -> DashboardScreen(onOpenChat = { selectedTab = 1 }, onOpenAgents = { selectedTab = 2 })
                1 -> ChatScreen()
                2 -> AgentsScreen()
                else -> SettingsScreen()
            }
            NavigationBar(
                containerColor = Color(0xFF101727),
                contentColor = SoftText
            ) {
                navItems.forEachIndexed { index, label ->
                    val icon = when (index) {
                        0 -> Icons.Default.Home
                        1 -> Icons.Default.Chat
                        2 -> Icons.Default.Bolt
                        else -> Icons.Default.Settings
                    }
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Violet,
                            selectedTextColor = Color.White,
                            indicatorColor = Color(0xFF292447),
                            unselectedIconColor = SoftText,
                            unselectedTextColor = SoftText
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun ScreenHeader(subtitle: String = "YOUR PERSONAL AI ASSISTANT") {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(44.dp).background(
                Brush.linearGradient(listOf(Violet, Color(0xFF4BC6D9))), CircleShape
            ),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White)
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text("NOVA AI", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(subtitle, fontSize = 9.sp, color = SoftText, letterSpacing = 1.sp)
        }
        Surface(color = Color(0xFF392B22), shape = RoundedCornerShape(20.dp)) {
            Text("STARTER", modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                color = Color(0xFFFFC078), fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun DashboardScreen(onOpenChat: () -> Unit, onOpenAgents: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { ScreenHeader("PROJECT DASHBOARD") }
        item {
            Column(Modifier.padding(horizontal = 18.dp)) {
                Text("नमस्ते! 👋", color = SoftText, fontSize = 14.sp)
                Text("Welcome to NOVA", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Text("तुम्हारे AI Assistant का कंट्रोल सेंटर।", color = SoftText, fontSize = 13.sp)
            }
        }
        item {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF201D3B)
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Violet)
                        Spacer(Modifier.width(8.dp))
                        Text("NOVA PROJECT STATUS", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("Starter build is ready", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("अभी ऐप का बेसिक Android ढाँचा और डेमो चैट मौजूद है। असली AI और बाकी एजेंट अभी कनेक्ट नहीं हैं।",
                        color = SoftText, fontSize = 12.sp, lineHeight = 18.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill("Android app", Green)
                        StatusPill("Demo mode", Color(0xFFFFC078))
                    }
                }
            }
        }
        item {
            Row(Modifier.padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("01", "Starter app", Modifier.weight(1f))
                MetricCard("04", "Planned sections", Modifier.weight(1f))
                MetricCard("0", "Live AI services", Modifier.weight(1f))
            }
        }
        item {
            Column(Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("NOVA MODULES", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Text("View all", color = Violet, fontSize = 11.sp)
                }
                ModuleRow("AI Chat Assistant", "डेमो चैट उपलब्ध • असली AI कनेक्शन बाकी", Icons.Default.Chat, "DEMO") { onOpenChat() }
                ModuleRow("Voice Assistant", "Hindi speech और voice replies जोड़ने हैं", Icons.Default.AutoAwesome, "PLANNED") { onOpenAgents() }
                ModuleRow("Instagram Creator", "Reels titles, captions और hashtags", Icons.Default.CameraAlt, "PLANNED") { onOpenAgents() }
                ModuleRow("Automation Agent", "अनुमति के साथ काम automate करना", Icons.Default.Bolt, "PLANNED") { onOpenAgents() }
            }
        }
        item {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                color = Panel, shape = RoundedCornerShape(18.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("NEXT DEVELOPMENT STEP", color = Violet, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("Secure AI backend connection", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text("API key को Android ऐप में रखने के बजाय सुरक्षित server पर रखा जाएगा।",
                        color = SoftText, fontSize = 12.sp)
                    Button(onClick = onOpenChat, colors = ButtonDefaults.buttonColors(containerColor = Violet)) {
                        Text("Open NOVA Chat")
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusPill(label: String, tint: Color) {
    Surface(color = tint.copy(alpha = 0.12f), shape = RoundedCornerShape(20.dp)) {
        Text(label, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            color = tint, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun MetricCard(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, color = Panel, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(value, color = Violet, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(label, color = SoftText, fontSize = 10.sp, lineHeight = 13.sp)
        }
    }
}

@Composable
private fun ModuleRow(title: String, detail: String, icon: androidx.compose.ui.graphics.vector.ImageVector,
                      status: String, onClick: () -> Unit) {
    Surface(onClick = onClick, color = Panel, shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).background(Color(0xFF292447), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = Violet)
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(detail, color = SoftText, fontSize = 10.sp, lineHeight = 14.sp)
            }
            Text(status, color = if (status == "DEMO") Green else Color(0xFFFFC078),
                fontSize = 8.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AgentsScreen() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { ScreenHeader("AI AGENTS") }
        item {
            Column(Modifier.padding(horizontal = 18.dp)) {
                Text("AI Agents", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text("ये NOVA के प्रस्तावित modules हैं। अभी live services से जुड़े नहीं हैं।",
                    color = SoftText, fontSize = 12.sp)
            }
        }
        item { AgentCard("Personal AI Assistant", "Chat interface और demo replies अभी उपलब्ध हैं।", "DEMO", Icons.Default.AutoAwesome) }
        item { AgentCard("Hindi Voice Agent", "Speech-to-text और text-to-speech integration बाकी है।", "PLANNED", Icons.Default.AutoAwesome) }
        item { AgentCard("Instagram AI Agent", "Reels के लिए title, caption और hashtag generator।", "PLANNED", Icons.Default.CameraAlt) }
        item { AgentCard("Automation AI Agent", "हर action से पहले user approval और सुरक्षित permissions।", "PLANNED", Icons.Default.Bolt) }
    }
}

@Composable
private fun AgentCard(title: String, detail: String, status: String,
                      icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Surface(Modifier.fillMaxWidth().padding(horizontal = 18.dp), color = Panel, shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Violet, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(detail, color = SoftText, fontSize = 11.sp, lineHeight = 16.sp)
            }
            Text(status, color = if (status == "DEMO") Green else Color(0xFFFFC078), fontSize = 8.sp)
        }
    }
}

@Composable
private fun SettingsScreen() {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("APP SETTINGS")
        Column(Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Settings", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Surface(color = Panel, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("NOVA AI", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("Version 1.0 • Early starter build", color = SoftText, fontSize = 12.sp)
                    Divider(color = Color(0xFF2B354A))
                    Text("Package: com.novaai.assistant", color = SoftText, fontSize = 11.sp)
                    Text("Minimum Android: 7.0 (API 24)", color = SoftText, fontSize = 11.sp)
                    Text("Repository: tushardudhrejia-cmyk/nova-ai", color = SoftText, fontSize = 11.sp)
                }
            }
            Text("Security", color = Color.White, fontWeight = FontWeight.SemiBold)
            NovaBiometricSetting()
            NovaChangePinSetting()
            Text("ऐप 6-digit PIN से सुरक्षित है। Background में जाने पर दोबारा लॉक होगा; पाँच गलत प्रयासों पर अस्थायी लॉक लगेगा।",
                color = SoftText, fontSize = 12.sp, lineHeight = 18.sp)
            Text("AI API keys को ऐप के अंदर hard-code नहीं किया जाएगा। Automation फीचर्स user approval के बाद ही चलेंगे।",
                color = SoftText, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun ChatScreen() {
    var input by remember { mutableStateOf("") }
    var messages by remember {
        mutableStateOf(listOf(ChatMessage("नमस्ते! मैं NOVA हूँ। अब जवाब सुरक्षित AI backend से आएँगे, जब server configure होगा।", false)))
    }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    fun sendMessage(text: String) {
        val clean = text.trim()
        if (clean.isEmpty() || busy) return
        messages = messages + ChatMessage(clean, true)
        input = ""
        error = null
        busy = true
        scope.launch {
            try {
                val answer = NovaApi.chat(clean)
                messages = messages + ChatMessage(answer, false)
            } catch (e: Exception) {
                error = e.message ?: "NOVA से कनेक्शन नहीं हो पाया।"
            } finally {
                busy = false
                listState.animateScrollToItem(messages.lastIndex)
            }
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        ScreenHeader("AI AGENT CHAT")
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            state = listState,
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("NOVA PERSONAL AGENT", color = Violet, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                    Text("आपका स्मार्ट AI साथी", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
                    Text("Hindi • English • Auto language", color = SoftText, fontSize = 12.sp)
                }
            }
            items(messages) { message -> MessageBubble(message) }
            if (busy) item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Violet, strokeWidth = 2.dp)
                    Text("NOVA जवाब तैयार कर रहा है…", color = SoftText, fontSize = 12.sp)
                }
            }
        }
        if (error != null) {
            Surface(color = Color(0xFF3B2028), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                Text(error ?: "", color = Color(0xFFFFB8B8), modifier = Modifier.padding(12.dp), fontSize = 12.sp)
            }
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
            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp)
                .background(Panel, RoundedCornerShape(28.dp)).padding(horizontal = 15.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add", tint = SoftText)
            Spacer(Modifier.width(8.dp))
            BasicTextField(
                value = input, onValueChange = { input = it },
                modifier = Modifier.weight(1f).padding(vertical = 9.dp),
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { sendMessage(input) }),
                decorationBox = { inner ->
                    if (input.isEmpty()) Text("NOVA से कुछ पूछें...", color = SoftText, fontSize = 14.sp)
                    inner()
                }
            )
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = { sendMessage(input) }, enabled = !busy,
                modifier = Modifier.size(42.dp).background(Violet, CircleShape)) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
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
    Surface(onClick = onClick, color = Color(0xFF202943), shape = RoundedCornerShape(18.dp)) {
        Text(label, modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            color = Color(0xFFD9D5FF), fontSize = 11.sp)
    }
}
