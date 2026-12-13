package id.kotakita.controlcenter

import android.os.Bundle
import android.graphics.BitmapFactory
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Draw the app behind the status bar so the login screen reaches the top edge.
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        setContent { MaterialTheme { KotaKitaApp() } }
    }
}

private val PageBackground = Color(0xFF484766)
private val LoginBlue = Color(0xFF1756F5)
private val FieldText = Color.Black.copy(alpha = 0.41f)

private val DemoBots = listOf(
    BotInfo("polisi", "Pak Polisi", "Mode simulasi"),
    BotInfo("camat", "Pak Camat", "Mode simulasi"),
    BotInfo("manager", "AI Manager", "Mode simulasi"),
    BotInfo("marketing", "AI Marketing", "Mode simulasi")
)

@Composable
private fun KotaKitaApp() {
    var session by remember { mutableStateOf<AppSession?>(null) }

    Surface(modifier = Modifier.fillMaxSize(), color = PageBackground) {
        AnimatedContent(
            targetState = session != null,
            transitionSpec = {
                if (targetState) {
                    (slideInVertically { it / 3 } + fadeIn()) togetherWith
                        (slideOutVertically { -it / 3 } + fadeOut())
                } else {
                    (slideInVertically { -it / 3 } + fadeIn()) togetherWith
                        (slideOutVertically { it / 3 } + fadeOut())
                }
            },
            label = "login-dashboard-transition"
        ) { dashboard ->
            if (dashboard && session != null) {
                DemoDashboard(
                    onLogout = { session = null },
                    isDemo = session!!.isDemo,
                    bots = session!!.bots
                )
            } else {
                LoginPage(onLoginSuccess = { session = it })
            }
        }
    }
}

@Composable
private fun KotaLogo(
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val logo = remember {
        context.assets.open("logo_utama.png").use {
            BitmapFactory.decodeStream(it).asImageBitmap()
        }
    }
    Image(
        bitmap = logo,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = ContentScale.Fit
    )
}

@Composable
private fun LoginPage(onLoginSuccess: (AppSession) -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var usernameError by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var showUsername by remember { mutableStateOf(false) }
    var showPassword by remember { mutableStateOf(false) }
    var showButton by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(120)
        showUsername = true
        delay(150)
        showPassword = true
        delay(150)
        showButton = true
    }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().background(PageBackground)
    ) {
        val pageHeight = maxHeight

        // Decorative 3% watermark uses the real transparent logo asset.
        KotaLogo(
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = 72.dp)
                .size(420.dp)
                .rotate(-7.3f)
                .graphicsLayer { alpha = 0.03f }
        )

        // Full-screen vertical gradient: transparent at the top, blue at the bottom.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent,
                            Color(0xFF2659C0)
                        )
                    )
                )
        )

        KotaLogo(
            contentDescription = "Logo KOTA KITA",
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = pageHeight * 0.08f)
                .size(210.dp)
        )

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = pageHeight * 0.414f)
                .fillMaxWidth(0.80f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = showUsername,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
            ) {
                LoginInput(
                    value = username,
                    onValueChange = {
                        username = it
                        usernameError = false
                        message = ""
                    },
                    placeholder = "Username",
                    isError = usernameError,
                    keyboardType = KeyboardType.Text
                )
            }

            Spacer(Modifier.height(22.dp))

            AnimatedVisibility(
                visible = showPassword,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
            ) {
                LoginInput(
                    value = password,
                    onValueChange = {
                        password = it
                        passwordError = false
                        message = ""
                    },
                    placeholder = "Password",
                    isError = passwordError,
                    keyboardType = KeyboardType.Password,
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailing = {
                        TextButton(
                            onClick = { passwordVisible = !passwordVisible },
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp)
                        ) {
                            Text(
                                if (passwordVisible) "Sembunyikan" else "Lihat",
                                color = FieldText,
                                fontSize = 11.sp
                            )
                        }
                    }
                )
            }

            if (message.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    message,
                    color = Color(0xFFFFD5D5),
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(22.dp))

            AnimatedVisibility(
                visible = showButton,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
            ) {
                Button(
                    onClick = {
                        if (loading) return@Button
                        loading = true
                        message = ""
                        usernameError = false
                        passwordError = false

                        // Demo authentication is local/offline. Keep the spinner visible
                        // for at least three seconds before showing the result.
                    },
                    enabled = true,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LoginBlue)
                ) {
                    // Keep the label's layout and the button surface stable while loading.
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Login",
                            color = if (loading) Color.Transparent else Color.White,
                            fontSize = 16.sp
                        )
                        if (loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Versi 1.0.0", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
            Text("Rizz - KOTA KITA", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
        }
    }

    LaunchedEffect(loading) {
        if (loading) {
            val submittedUsername = username.trim()
            val submittedPassword = password
            if (submittedUsername.equals("demo", ignoreCase = true)) {
                delay(3_000)
                if (submittedPassword != "kotakita123") {
                    usernameError = false
                    passwordError = true
                    password = ""
                    message = "Password demo salah."
                    loading = false
                } else {
                    showUsername = false
                    showPassword = false
                    showButton = false
                    delay(450)
                    loading = false
                    onLoginSuccess(AppSession(isDemo = true, token = null, bots = DemoBots))
                }
            } else {
                try {
                    val result = ControlCenterApi.login(submittedUsername, submittedPassword)
                    showUsername = false
                    showPassword = false
                    showButton = false
                    delay(350)
                    loading = false
                    onLoginSuccess(AppSession(isDemo = false, token = result.first, bots = result.second))
                } catch (error: Exception) {
                    message = error.message ?: "Gagal terhubung ke server."
                    loading = false
                }
            }
        }
    }
}

@Composable
private fun LoginInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isError: Boolean,
    keyboardType: KeyboardType,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .background(Color.White, RoundedCornerShape(9.dp))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(placeholder, color = FieldText, fontSize = 14.sp)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(
                    color = Color.Black,
                    fontSize = 14.sp
                ),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                visualTransformation = visualTransformation,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (isError) {
            Text("!", color = Color(0xFFD93025), fontWeight = FontWeight.Bold, fontSize = 18.sp)
        } else if (trailing != null) {
            trailing()
        }
    }
}

@Composable
private fun DemoDashboard(onLogout: () -> Unit, isDemo: Boolean, bots: List<BotInfo>) {
    var dropdownOpen by remember { mutableStateOf(false) }
    var selectedBot by remember(bots) { mutableStateOf(bots.firstOrNull { it.name == "Pak Camat" }?.name ?: bots.firstOrNull()?.name) }
    var selectedTab by remember { mutableStateOf("home") }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().background(PageBackground)
    ) {
        val wide = maxWidth >= 600.dp
        val contentWidth = if (wide) 620.dp else maxWidth * 0.90f
        val panelHeight = if (wide) 250.dp else maxHeight * 0.29f
        val navHeight = if (wide) 76.dp else (maxHeight * 0.09f).coerceIn(62.dp, 82.dp)

        // Dashboard panel: the supplied skyline is a real vector asset, not a phone mockup.
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = maxHeight * 0.025f)
                .widthIn(max = 720.dp)
                .width(contentWidth)
                .height(panelHeight)
                .background(Color(0xFF1D1F26), RoundedCornerShape(26.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.city_silhouette),
                contentDescription = "Siluet kota KOTA KITA",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(panelHeight * 0.88f),
                contentScale = ContentScale.FillBounds
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = maxHeight * 0.115f)
                .widthIn(max = 420.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Pilih Bot", color = Color.White, fontSize = if (wide) 22.sp else 20.sp)
            Spacer(Modifier.height(10.dp))
            Box {
                Surface(
                    onClick = { dropdownOpen = !dropdownOpen },
                    color = Color(0xFF1D1F26),
                    shape = RoundedCornerShape(40.dp),
                    border = androidx.compose.foundation.BorderStroke(2.dp, PageBackground),
                    modifier = Modifier.fillMaxWidth(0.88f).height(if (wide) 48.dp else 44.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(selectedBot ?: "Pilih bot", color = Color.White, fontSize = 16.sp)
                        androidx.compose.foundation.Canvas(Modifier.size(16.dp)) {
                            val p = androidx.compose.ui.graphics.Path().apply {
                                moveTo(size.width * 0.12f, size.height * 0.34f)
                                lineTo(size.width * 0.5f, size.height * 0.72f)
                                lineTo(size.width * 0.88f, size.height * 0.34f)
                            }
                            drawPath(
                                p,
                                PageBackground,
                                style = androidx.compose.ui.graphics.drawscope.Stroke(
                                    width = 2.2.dp.toPx(),
                                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                                    join = androidx.compose.ui.graphics.StrokeJoin.Round
                                )
                            )
                        }
                    }
                }
                androidx.compose.material3.DropdownMenu(
                    expanded = dropdownOpen,
                    onDismissRequest = { dropdownOpen = false }
                ) {
                    if (bots.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("Belum ada bot terdaftar") },
                            onClick = { dropdownOpen = false },
                            enabled = false
                        )
                    } else {
                        bots.forEach { bot ->
                            DropdownMenuItem(
                                text = { Text(bot.name) },
                                onClick = { selectedBot = bot.name; dropdownOpen = false }
                            )
                        }
                    }
                }
            }
        }

        // Responsive bottom navigation: fixed maximum width on tablets, proportional on phones.
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = maxHeight * 0.032f)
                .width(contentWidth)
                .widthIn(max = 620.dp)
                .height(navHeight)
                .background(Color(0xFF1D1F26), RoundedCornerShape(26.dp))
                .padding(horizontal = if (wide) 28.dp else 18.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DashboardNavIcon("home", Modifier.size(if (wide) 30.dp else 26.dp)) { selectedTab = "home" }
            DashboardNavIcon("bell", Modifier.size(if (wide) 30.dp else 26.dp)) { selectedTab = "log" }
            KotaLogo(
                contentDescription = "Logo KOTA KITA",
                modifier = Modifier.size(if (wide) 46.dp else 40.dp)
            )
            DashboardNavIcon("settings", Modifier.size(if (wide) 30.dp else 26.dp)) { selectedTab = "settings" }
            DashboardNavIcon("profile", Modifier.size(if (wide) 30.dp else 26.dp)) { selectedTab = "profile" }
        }
    }
}

@Composable
private fun DashboardNavIcon(
    type: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val iconUrl = when (type) {
        "home" -> "https://media-public.canva.com/jwU34/MAFAf2jwU34/1/t.png"
        "bell" -> "https://media-public.canva.com/davTY/MAEtzidavTY/1/t.png"
        "settings" -> "https://media-public.canva.com/XrSHo/MAEF7qXrSHo/1/t.png"
        else -> "https://media-public.canva.com/2Q3HY/MAFDfd2Q3HY/1/t.png"
    }
    var iconBitmap by remember(type) { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }

    LaunchedEffect(iconUrl) {
        iconBitmap = try {
            withContext(Dispatchers.IO) {
                URL(iconUrl).openStream().use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    Box(modifier = modifier.clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        iconBitmap?.let { bitmap ->
            Image(
                bitmap = bitmap,
                contentDescription = type,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
                colorFilter = ColorFilter.tint(Color.White)
            )
        }
    }
}
