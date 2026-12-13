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
    var selectedBot by remember { mutableStateOf<String?>(null) }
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
                    border = androidx.compose.foundation.BorderStroke(2.dp, PageBackground),
                    modifier = Modifier.width(w * 0.506f).height(52.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(selectedBot ?: "..........", color = Color.White, fontSize = 18.sp)
                        Text(if (dropdownOpen) "⌃" else "⌄", color = PageBackground, fontSize = 25.sp)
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
                .padding(bottom = h * 0.035f)
                .fillMaxWidth(0.80f)
                .height(h * 0.09f)
                .background(Color(0xFF1D1F26), RoundedCornerShape(28.dp))
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DashboardNavIcon("home", selectedTab == "home") { selectedTab = "home" }
                DashboardNavIcon("log", selectedTab == "log") { selectedTab = "log" }
                KotaLogo(
                    contentDescription = "Logo KOTA KITA",
                    modifier = Modifier.size(54.dp)
                )
                DashboardNavIcon("settings", selectedTab == "settings") { selectedTab = "settings" }
                DashboardNavIcon("profile", selectedTab == "profile") {
                    selectedTab = "profile"
                }
            }
        }
    }
}

@Composable
private fun DashboardNavIcon(
    type: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier.size(42.dp).clickable { onClick() }.background(
            if (selected) Color.White.copy(alpha = 0.08f) else Color.Transparent,
            CircleShape
        ),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(
            modifier = Modifier.size(27.dp)
        ) {
            val c = Color.White
            val sw = 2.2.dp.toPx()
            when (type) {
                "home" -> {
                    val p = androidx.compose.ui.graphics.Path().apply {
                        moveTo(size.width * .08f, size.height * .48f)
                        lineTo(size.width * .50f, size.height * .10f)
                        lineTo(size.width * .92f, size.height * .48f)
                        lineTo(size.width * .82f, size.height * .48f)
                        lineTo(size.width * .82f, size.height * .90f)
                        lineTo(size.width * .57f, size.height * .90f)
                        lineTo(size.width * .57f, size.height * .62f)
                        lineTo(size.width * .42f, size.height * .62f)
                        lineTo(size.width * .42f, size.height * .90f)
                        lineTo(size.width * .18f, size.height * .90f)
                        lineTo(size.width * .18f, size.height * .48f)
                        close()
                    }
                    drawPath(p, c)
                }
                "log" -> {
                    drawRoundRect(c, topLeft = androidx.compose.ui.geometry.Offset(size.width*.18f,size.height*.08f), size = androidx.compose.ui.geometry.Size(size.width*.64f,size.height*.84f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()), style = androidx.compose.ui.graphics.drawscope.Stroke(sw))
                    repeat(3) { i ->
                        val y = size.height * (.35f + i * .22f)
                        drawLine(c, androidx.compose.ui.geometry.Offset(size.width*.32f,y), androidx.compose.ui.geometry.Offset(size.width*.70f,y), sw)
                    }
                }
                "settings" -> {
                    drawCircle(c, radius = size.minDimension*.32f, style = androidx.compose.ui.graphics.drawscope.Stroke(sw))
                    drawCircle(c, radius = size.minDimension*.10f)
                    repeat(8) { i ->
                        val a = i * (Math.PI / 4)
                        val r1 = size.minDimension*.37f
                        val r2 = size.minDimension*.49f
                        val cx = size.width/2
                        val cy = size.height/2
                        drawLine(c, androidx.compose.ui.geometry.Offset(cx + kotlin.math.cos(a).toFloat()*r1, cy + kotlin.math.sin(a).toFloat()*r1), androidx.compose.ui.geometry.Offset(cx + kotlin.math.cos(a).toFloat()*r2, cy + kotlin.math.sin(a).toFloat()*r2), sw)
                    }
                }
                else -> {
                    drawCircle(c, radius = size.minDimension*.20f, center = androidx.compose.ui.geometry.Offset(size.width/2,size.height*.32f))
                    drawArc(c, 180f, 180f, false, androidx.compose.ui.geometry.Offset(size.width*.12f,size.height*.48f), androidx.compose.ui.geometry.Size(size.width*.76f,size.height*.60f), style = androidx.compose.ui.graphics.drawscope.Stroke(sw))
                }
            }
        }
    }
}
