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
        val w = maxWidth
        val h = maxHeight

        // Panel and navigation are laid out directly on the app screen.
        // The Canva phone-frame/mockup is intentionally not part of the APK.
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = h * 0.024f)
                .fillMaxWidth(0.817f)
                .height(h * 0.255f)
                .background(Color(0xFF1D1F26), RoundedCornerShape(30.dp))
        ) {
            // The center area remains intentionally empty until its contents are agreed.
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = h * 0.155f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Pilih Bot", color = Color.White, fontSize = 20.sp)
            Spacer(Modifier.height(12.dp))
            Box {
                Surface(
                    onClick = { dropdownOpen = !dropdownOpen },
                    color = Color(0xFF1D1F26),
                    shape = RoundedCornerShape(40.dp),
                    border = androidx.compose.foundation.BorderStroke(2.7.dp, PageBackground),
                    modifier = Modifier.width(w * 0.5056f).height(h * 0.03539f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(selectedBot ?: "..........", color = Color.White, fontSize = 18.sp)
                        androidx.compose.foundation.Canvas(
                            modifier = Modifier.size(width = w * 0.0465f, height = h * 0.0229f)
                        ) {
                            val arrow = androidx.compose.ui.graphics.Path().apply {
                                moveTo(size.width / 2f, 0f)
                                lineTo(size.width, size.height)
                                lineTo(0f, size.height)
                                close()
                            }
                            drawPath(arrow, PageBackground)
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
                                onClick = {
                                    selectedBot = bot.name
                                    dropdownOpen = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Blank content region is deliberate; page-two content will be defined separately.
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = h * 0.03225f)
                .fillMaxWidth(0.80f)
                .height(h * 0.08968f)
                .background(Color(0xFF1D1F26), RoundedCornerShape(28.dp))
        ) {
            // Positions and dimensions below follow the actual Canva page-2 element bounds.
            DashboardNavIcon(
                type = "home",
                modifier = Modifier.offset(x = w * 0.07674f, y = h * 0.02907f)
                    .size(width = w * 0.06027f, height = h * 0.03153f),
                onClick = { selectedTab = "home" }
            )
            DashboardNavIcon(
                type = "bell",
                modifier = Modifier.offset(x = w * 0.22252f, y = h * 0.02681f)
                    .size(width = w * 0.06288f, height = h * 0.03887f),
                onClick = { selectedTab = "log" }
            )
            KotaLogo(
                contentDescription = "Logo KOTA KITA",
                modifier = Modifier.offset(x = w * 0.3490f, y = h * 0.01611f)
                    .size(width = w * 0.10212f, height = h * 0.05744f)
            )
            DashboardNavIcon(
                type = "settings",
                modifier = Modifier.offset(x = w * 0.50475f, y = h * 0.02681f)
                    .size(width = w * 0.07326f, height = h * 0.04080f),
                onClick = { selectedTab = "settings" }
            )
            DashboardNavIcon(
                type = "profile",
                modifier = Modifier.offset(x = w * 0.64190f, y = h * 0.02366f)
                    .size(width = w * 0.07533f, height = h * 0.04237f),
                onClick = { selectedTab = "profile" }
            )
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
