package com.suhelai.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SuhelAIApp() }
    }
}

data class ChatLine(val text: String, val user: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuhelAIApp() {
    val bg = Color(0xFFF5F3FF)
    var apiKey by remember { mutableStateOf("") }
    var showKey by remember { mutableStateOf(true) }
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf(ChatLine("আসসালামু আলাইকুম! আমি Suhel AI। কীভাবে সাহায্য করতে পারি?", false)) }
    val scope = rememberCoroutineScope()

    MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF6650A4), background = bg)) {
        Column(Modifier.fillMaxSize().background(bg).imePadding()) {
            Surface(color = Color(0xFF211A35), shadowElevation = 4.dp) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("✦", color = Color(0xFFC9B7FF), style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("suhel AI", color = Color.White, style = MaterialTheme.typography.titleLarge)
                        Text("আপনার ব্যক্তিগত AI সহকারী", color = Color(0xFFD6CDEC), style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = { messages.clear(); messages.add(ChatLine("নতুন চ্যাট শুরু হলো। কী জানতে চান?", false)) }) {
                        Text("নতুন চ্যাট", color = Color.White)
                    }
                }
            }

            if (showKey) {
                Card(Modifier.fillMaxWidth().padding(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Gemini API Key", style = MaterialTheme.typography.titleMedium)
                        Text("Google AI Studio থেকে নিজের API key তৈরি করে এখানে দিন। এটি শুধু এই ফোনের অ্যাপের মেমোরিতে থাকবে; অ্যাপ বন্ধ করলে আবার দিতে হবে।", style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = apiKey, onValueChange = { apiKey = it },
                            modifier = Modifier.fillMaxWidth(), singleLine = true,
                            placeholder = { Text("আপনার API key") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions.Default
                        )
                        Spacer(Modifier.height(6.dp))
                        Button(onClick = { if (apiKey.isNotBlank()) showKey = false }, enabled = apiKey.isNotBlank()) {
                            Text("Key সংরক্ষণ করে শুরু করুন")
                        }
                        TextButton(onClick = { /* key instructions */ }) { Text("Key তৈরি করুন: aistudio.google.com/apikey") }
                    }
                }
            } else {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { showKey = true }) { Text("API Key পরিবর্তন") }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
                reverseLayout = false,
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages) { line ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (line.user) Arrangement.End else Arrangement.Start) {
                        Surface(
                            color = if (line.user) Color(0xFF6650A4) else Color.White,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.widthIn(max = 310.dp)
                        ) {
                            Text(line.text, modifier = Modifier.padding(13.dp), color = if (line.user) Color.White else Color(0xFF252238))
                        }
                    }
                }
                if (busy) item { Text("Suhel AI লিখছে…", color = Color.Gray, modifier = Modifier.padding(8.dp)) }
                if (error.isNotBlank()) item { Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(8.dp)) }
            }

            Surface(color = Color.White, shadowElevation = 8.dp) {
                Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = input, onValueChange = { input = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("আপনার মেসেজ লিখুন…") },
                        maxLines = 4,
                        shape = RoundedCornerShape(24.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Button(
                        enabled = !busy && input.isNotBlank() && apiKey.isNotBlank(),
                        onClick = {
                            val prompt = input.trim()
                            input = ""
                            messages.add(ChatLine(prompt, true))
                            busy = true
                            error = ""
                            scope.launch {
                                try {
                                    val answer = withContext(Dispatchers.IO) { askGemini(apiKey, prompt) }
                                    messages.add(ChatLine(answer, false))
                                } catch (e: Exception) {
                                    error = "উত্তর আনা যায়নি: ${e.message ?: "নেটওয়ার্ক বা API Key পরীক্ষা করুন"}"
                                } finally { busy = false }
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
                    ) { Text("পাঠান") }
                }
            }
        }
    }
}

@Throws(IOException::class)
fun askGemini(key: String, prompt: String): String {
    val client = OkHttpClient()
    val parts = JSONArray().put(JSONObject().put("text", prompt))
    val contents = JSONArray().put(JSONObject().put("role", "user").put("parts", parts))
    val body = JSONObject().put("contents", contents).toString()
        .toRequestBody("application/json; charset=utf-8".toMediaType())
    val request = Request.Builder()
        .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.8-flash:generateContent")
        .addHeader("x-goog-api-key", key)
        .post(body)
        .build()
    client.newCall(request).execute().use { response ->
        val raw = response.body?.string().orEmpty()
        if (!response.isSuccessful) throw IOException("HTTP ${response.code}: ${raw.take(350)}")
        val json = JSONObject(raw)
        return json.getJSONArray("candidates").getJSONObject(0)
            .getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text")
    }
}
