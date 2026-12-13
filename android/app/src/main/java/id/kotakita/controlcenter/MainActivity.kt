package id.kotakita.controlcenter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
        setContent { MaterialTheme { KotaKitaApp() } }
    }
}

private val PageBackground = Color(0xFF484766)
private val LoginBlue = Color(0xFF1756F5)
private val FieldText = Color.Black.copy(alpha = 0.41f)

private data class DemoBot(val name: String, val description: String)

@Composable
private fun KotaKitaApp() {
    var loggedIn by remember { mutableStateOf(false) }

    Surface(modifier = Modifier.fillMaxSize(), color = PageBackground) {
        AnimatedContent(
            targetState = loggedIn,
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
            if (dashboard) {
                DemoDashboard(onLogout = { loggedIn = false })
            } else {
                LoginPage(onLoginSuccess = { loggedIn = true })
            }
        }
    }
}

@Composable
private fun LoginPage(onLoginSuccess: () -> Unit) {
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

        // Decorative treatment based on the Canva composition. The phone mockup itself
        // is intentionally not part of the installed application.
        Text(
            text = "KOTA KITA",
            color = Color.White.copy(alpha = 0.03f),
            fontSize = 88.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier
                .align(Alignment.Center)
                .rotate(-7.3f)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(pageHeight * 0.35f)
                .offset(y = pageHeight * 0.62f)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF7773A8).copy(alpha = 0.45f),
                            Color(0xFF5C6BC0).copy(alpha = 0.30f),
                            Color(0xFF484766).copy(alpha = 0.05f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = pageHeight * 0.13f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .background(Color.White.copy(alpha = 0.10f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "K",
                    color = Color.White,
                    fontSize = 88.sp,
                    fontWeight = FontWeight.Black
                )
            }
            Text(
                "KOTA KITA",
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp
            )
        }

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
                        val submittedUsername = username.trim()
                        val submittedPassword = password
                        androidx.compose.runtime.LaunchedEffect(loading) { }
                    },
                    enabled = !loading,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LoginBlue)
                ) {
                    if (loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Login", color = Color.White, fontSize = 16.sp)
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
            delay(3_000)
            when {
                submittedUsername != "demo" -> {
                    usernameError = true
                    passwordError = false
                    username = ""
                    password = ""
                    message = "Username salah."
                    loading = false
                }
                submittedPassword != "kotakita123" -> {
                    usernameError = false
                    passwordError = true
                    username = ""
                    password = ""
                    message = "Password salah."
                    loading = false
                }
                else -> {
                    showUsername = false
                    showPassword = false
                    showButton = false
                    delay(450)
                    loading = false
                    onLoginSuccess()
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
private fun DemoDashboard(onLogout: () -> Unit) {
    val bots = listOf(
        DemoBot("Pak Camat", "Bot komunitas • Mode demo"),
        DemoBot("Pak Polisi", "Bot moderasi • Mode demo"),
        DemoBot("AI Manager", "Bot pengelolaan • Mode demo"),
        DemoBot("AI Marketing", "Bot promosi • Mode demo")
    )

    Column(
        modifier = Modifier.fillMaxSize().background(PageBackground).padding(20.dp)
    ) {
        Text("KOTA KITA", color = Color.White, style = MaterialTheme.typography.titleMedium)
        Text(
            "Control Center",
            color = Color.White,
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(Modifier.height(6.dp))
        Surface(
            color = Color.White.copy(alpha = 0.12f),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                "MODE DEMO • Data contoh, belum terhubung ke Discord",
                color = Color.White,
                modifier = Modifier.padding(12.dp),
                style = MaterialTheme.typography.bodySmall
            )
        }
        Spacer(Modifier.height(18.dp))
        Text("Ringkasan Bot", color = Color.White, style = MaterialTheme.typography.titleLarge)
        Text("4 bot terdaftar dalam contoh dashboard.", color = Color.White.copy(alpha = 0.8f))
        Spacer(Modifier.height(12.dp))
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(bots) { bot ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(bot.name, style = MaterialTheme.typography.titleMedium)
                        Text(bot.description, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(6.dp))
                        Text("Belum terhubung", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        Button(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
            Text("Keluar")
        }
    }
}
