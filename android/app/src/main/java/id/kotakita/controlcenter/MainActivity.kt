package id.kotakita.controlcenter

import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import kotlin.math.cos
import kotlin.math.sin

private val ScreenBackground = Color(0xFF484766)
private val PanelColor = Color(0xFF1D1F26)
private val IconWhite = Color(0xFFFFFFFF)
private val httpClient = OkHttpClient()

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(72, 71, 102)
        window.navigationBarColor = android.graphics.Color.rgb(72, 71, 102)
        setContent { MaterialTheme { ControlScreen() } }
    }
}

private data class BotItem(val key: String, val name: String)
private data class ApiLoginResult(val token: String?, val error: String?)

// API_BASE_URL diisi saat build dengan -PAPI_BASE_URL=https://alamat-api-kamu.
// Jika kosong, aplikasi menggunakan login demo lokal dan daftar bot tetap kosong.
private fun loginToApi(baseUrl: String, username: String, password: String): ApiLoginResult {
    return try {
        val payload = JSONObject()
            .put("username", username)
            .put("password", password)
            .toString()
        val body = payload.toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url("${baseUrl.trimEnd('/')}/api/auth/login")
            .post(body)
            .build()
        httpClient.newCall(request).execute().use { response ->
            val responseBody = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val detail = runCatching { JSONObject(responseBody).optString("detail") }.getOrNull()
                ApiLoginResult(null, detail?.takeIf { it.isNotBlank() } ?: "Login server gagal (${response.code}).")
            } else {
                val token = JSONObject(responseBody).optString("access_token")
                ApiLoginResult(token.takeIf { it.isNotBlank() }, null)
            }
        }
    } catch (_: Exception) {
        ApiLoginResult(null, "Server tidak dapat dijangkau. Periksa alamat API dan koneksi.")
    }
}

private fun fetchBotsFromApi(baseUrl: String, token: String): List<BotItem> {
    return try {
        val request = Request.Builder()
            .url("${baseUrl.trimEnd('/')}/api/bots")
            .header("Authorization", "Bearer $token")
            .get()
            .build()
        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return emptyList()
            val items = JSONObject(response.body?.string().orEmpty()).optJSONArray("items")
                ?: return emptyList()
            buildList {
                for (index in 0 until items.length()) {
                    val item = items.optJSONObject(index) ?: continue
                    val key = item.optString("key")
                    val name = item.optString("name")
                    if (key.isNotBlank() && name.isNotBlank()) add(BotItem(key, name))
                }
            }
        }
    } catch (_: Exception) {
        emptyList()
    }
}

@Composable
fun ControlScreen() {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loggedIn by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var authToken by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf("Masuk menggunakan akun demo untuk melihat isi aplikasi.") }
    val scope = rememberCoroutineScope()
    val apiBaseUrl = BuildConfig.API_BASE_URL.trimEnd('/')

    if (!loggedIn) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("KOTA KITA", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Text("Control Center", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                if (apiBaseUrl.isBlank()) "Login Demo Lokal" else "Login Control Center",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.height(20.dp))
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    if (isLoading) return@Button
                    if (apiBaseUrl.isBlank()) {
                        if (username.trim() == "demo" && password == "kotakita123") {
                            loggedIn = true
                            message = "Login demo berhasil"
                        } else {
                            message = "Username atau password demo salah."
                        }
                    } else {
                        isLoading = true
                        scope.launch {
                            val result = withContext(Dispatchers.IO) {
                                loginToApi(apiBaseUrl, username.trim(), password)
                            }
                            isLoading = false
                            if (result.token != null) {
                                authToken = result.token
                                loggedIn = true
                                message = "Login berhasil"
                            } else {
                                message = result.error ?: "Login gagal."
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Masuk")
                }
            }
            Spacer(Modifier.height(12.dp))
            if (apiBaseUrl.isBlank()) {
                Text("Akun demo: demo")
                Text("Password demo: kotakita123")
            }
            Spacer(Modifier.height(12.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(24.dp))
            Text(
                if (apiBaseUrl.isBlank())
                    "Mode demo berjalan sepenuhnya di HP. Tidak perlu internet atau server."
                else
                    "Terhubung ke server Control Center.",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(8.dp))
            Text("KOTA KITA — Satu Kota, Banyak Cerita", style = MaterialTheme.typography.bodySmall)
        }
    } else {
        DashboardScreen(authToken = authToken)
    }
}

@Composable
private fun DashboardScreen(authToken: String?) {
    var selectedBot by remember { mutableStateOf<String?>(null) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var activeNavigation by remember { mutableStateOf("home") }
    var bots by remember { mutableStateOf(emptyList<BotItem>()) }
    var isLoadingBots by remember { mutableStateOf(false) }
    val apiBaseUrl = BuildConfig.API_BASE_URL.trimEnd('/')
    val scope = rememberCoroutineScope()

    fun refreshBots() {
        if (authToken.isNullOrBlank() || apiBaseUrl.isBlank()) return
        scope.launch {
            isLoadingBots = true
            bots = withContext(Dispatchers.IO) { fetchBotsFromApi(apiBaseUrl, authToken) }
            isLoadingBots = false
        }
    }

    LaunchedEffect(authToken) { refreshBots() }

    val context = LocalContext.current
    val logo = remember {
        runCatching {
            context.assets.open("logo_utama.png").use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        }.getOrNull()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(226.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(PanelColor)
        ) {
            CitySilhouette(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
                    .align(Alignment.BottomCenter)
            )

            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 22.dp, top = 22.dp, end = 22.dp)
            ) {
                Text(
                    text = "Pilih Bot",
                    color = IconWhite,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(12.dp))
                Box {
                    Row(
                        modifier = Modifier
                            .widthIn(min = 178.dp)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF292B34))
                            .border(1.dp, Color(0xFF3A3C48), RoundedCornerShape(12.dp))
                            .clickable {
                                dropdownExpanded = true
                                refreshBots()
                            }
                            .padding(horizontal = 15.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedBot ?: "..........",
                            color = IconWhite,
                            fontSize = 15.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text("⌄", color = Color(0xFFAAA9C5), fontSize = 22.sp)
                    }

                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false },
                        modifier = Modifier.background(Color(0xFF292B34))
                    ) {
                        when {
                            isLoadingBots -> DropdownMenuItem(
                                text = { Text("Memuat daftar bot...", color = Color(0xFFB9B8C8)) },
                                onClick = {},
                                enabled = false
                            )
                            bots.isEmpty() -> DropdownMenuItem(
                                text = { Text("Belum ada bot terdaftar", color = Color(0xFFB9B8C8)) },
                                onClick = { dropdownExpanded = false },
                                enabled = false
                            )
                            else -> bots.forEach { bot ->
                                DropdownMenuItem(
                                    text = { Text(bot.name, color = IconWhite) },
                                    onClick = {
                                        selectedBot = bot.name
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.weight(1f))

        BottomNavigationBar(
            activeItem = activeNavigation,
            logo = logo,
            onSelect = { activeNavigation = it }
        )
    }
}

@Composable
private fun CitySilhouette(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val skyline = Color(0xFF08090D).copy(alpha = 0.38f)
        val buildings = listOf(
            0.00f to 0.34f, 0.055f to 0.58f, 0.12f to 0.43f,
            0.19f to 0.76f, 0.255f to 0.50f, 0.32f to 0.66f,
            0.39f to 0.40f, 0.45f to 0.88f, 0.515f to 0.57f,
            0.58f to 0.72f, 0.65f to 0.45f, 0.715f to 0.80f,
            0.78f to 0.52f, 0.845f to 0.68f, 0.91f to 0.43f,
            0.965f to 0.61f
        )
        buildings.forEachIndexed { index, building ->
            val x = building.first * size.width
            val width = size.width * (if (index % 3 == 0) 0.075f else 0.06f)
            val height = building.second * size.height
            drawRect(
                color = skyline,
                topLeft = androidx.compose.ui.geometry.Offset(x, size.height - height),
                size = androidx.compose.ui.geometry.Size(width, height)
            )
            if (index % 4 == 1) {
                val roof = Path().apply {
                    moveTo(x, size.height - height)
                    lineTo(x + width / 2f, size.height - height - 9.dp.toPx())
                    lineTo(x + width, size.height - height)
                    close()
                }
                drawPath(roof, skyline)
            }
        }
        drawRect(
            color = skyline,
            topLeft = androidx.compose.ui.geometry.Offset(0f, size.height - 5.dp.toPx()),
            size = androidx.compose.ui.geometry.Size(size.width, 5.dp.toPx())
        )
    }
}

@Composable
private fun BottomNavigationBar(
    activeItem: String,
    logo: androidx.compose.ui.graphics.ImageBitmap?,
    onSelect: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(82.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(PanelColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavigationSlot("home", activeItem, onSelect, Modifier.weight(1f))
            NavigationSlot("log", activeItem, onSelect, Modifier.weight(1f))
            Box(Modifier.weight(1f))
            NavigationSlot("settings", activeItem, onSelect, Modifier.weight(1f))
            NavigationSlot("profile", activeItem, onSelect, Modifier.weight(1f))
        }

        Box(
            modifier = Modifier
                .size(62.dp)
                .align(Alignment.Center)
                .offset(y = (-8).dp)
                .clip(CircleShape)
                .background(PanelColor)
                .border(2.dp, IconWhite, CircleShape)
                .clickable { onSelect("main") },
            contentAlignment = Alignment.Center
        ) {
            if (logo != null) {
                Image(
                    bitmap = logo,
                    contentDescription = "Logo utama KOTA KITA",
                    modifier = Modifier.size(43.dp)
                )
            } else {
                Text("K", color = IconWhite, fontWeight = FontWeight.Bold, fontSize = 24.sp)
            }
        }
    }
}

@Composable
private fun NavigationSlot(
    item: String,
    activeItem: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clickable { onSelect(item) },
        contentAlignment = Alignment.Center
    ) {
        NavigationGlyph(
            item = item,
            selected = activeItem == item,
            modifier = Modifier.size(25.dp)
        )
    }
}

@Composable
private fun NavigationGlyph(item: String, selected: Boolean, modifier: Modifier = Modifier) {
    val color = if (selected) IconWhite else Color(0xFFB8B7C7)
    Canvas(modifier = modifier) {
        val stroke = 1.9.dp.toPx()
        val c = color
        when (item) {
            "home" -> {
                val path = Path().apply {
                    moveTo(size.width * 0.12f, size.height * 0.46f)
                    lineTo(size.width * 0.50f, size.height * 0.14f)
                    lineTo(size.width * 0.88f, size.height * 0.46f)
                    moveTo(size.width * 0.23f, size.height * 0.42f)
                    lineTo(size.width * 0.23f, size.height * 0.88f)
                    lineTo(size.width * 0.77f, size.height * 0.88f)
                    lineTo(size.width * 0.77f, size.height * 0.42f)
                    moveTo(size.width * 0.43f, size.height * 0.88f)
                    lineTo(size.width * 0.43f, size.height * 0.62f)
                    lineTo(size.width * 0.58f, size.height * 0.62f)
                    lineTo(size.width * 0.58f, size.height * 0.88f)
                }
                drawPath(path, c, style = Stroke(stroke, cap = StrokeCap.Round))
            }
            "log" -> {
                drawRoundRect(
                    c,
                    topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.20f, size.height * 0.10f),
                    size = androidx.compose.ui.geometry.Size(size.width * 0.60f, size.height * 0.80f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()),
                    style = Stroke(stroke)
                )
                for (i in 0..2) {
                    val y = size.height * (0.36f + i * 0.19f)
                    drawLine(c, androidx.compose.ui.geometry.Offset(size.width * 0.34f, y), androidx.compose.ui.geometry.Offset(size.width * 0.68f, y), stroke, StrokeCap.Round)
                }
            }
            "settings" -> {
                drawCircle(c, radius = size.minDimension * 0.23f, style = Stroke(stroke))
                drawCircle(c, radius = size.minDimension * 0.07f)
                for (i in 0 until 8) {
                    val angle = i * Math.PI / 4.0
                    val start = androidx.compose.ui.geometry.Offset(
                        size.width / 2f + cos(angle).toFloat() * size.minDimension * 0.31f,
                        size.height / 2f + sin(angle).toFloat() * size.minDimension * 0.31f
                    )
                    val end = androidx.compose.ui.geometry.Offset(
                        size.width / 2f + cos(angle).toFloat() * size.minDimension * 0.43f,
                        size.height / 2f + sin(angle).toFloat() * size.minDimension * 0.43f
                    )
                    drawLine(c, start, end, stroke, StrokeCap.Round)
                }
            }
            "profile" -> {
                drawCircle(
                    c,
                    radius = size.minDimension * 0.18f,
                    center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height * 0.31f),
                    style = Stroke(stroke)
                )
                drawArc(
                    color = c,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.17f, size.height * 0.43f),
                    size = androidx.compose.ui.geometry.Size(size.width * 0.66f, size.height * 0.48f),
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
            }
        }
    }
}
