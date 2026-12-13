package id.kotakita.controlcenter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { ControlScreen() } }
    }
}

private data class DemoBot(val name: String, val description: String)

@Composable
fun ControlScreen() {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loggedIn by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Masuk menggunakan akun demo untuk melihat isi aplikasi.") }

    val bots = listOf(
        DemoBot("Pak Camat", "Bot komunitas • Mode demo"),
        DemoBot("Pak Polisi", "Bot moderasi • Mode demo"),
        DemoBot("AI Manager", "Bot pengelolaan • Mode demo"),
        DemoBot("AI Marketing", "Bot promosi • Mode demo")
    )

    if (!loggedIn) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("KOTA KITA", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Text("Control Center", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            Text("Login Demo Lokal", style = MaterialTheme.typography.titleLarge)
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
                    if (username.trim() == "demo" && password == "kotakita123") {
                        loggedIn = true
                        message = "Login demo berhasil"
                    } else {
                        message = "Username atau password demo salah."
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Masuk") }
            Spacer(Modifier.height(12.dp))
            Text("Akun demo: demo")
            Text("Password demo: kotakita123")
            Spacer(Modifier.height(12.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(24.dp))
            Text(
                "Mode demo berjalan sepenuhnya di HP. Tidak perlu internet atau server.",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(8.dp))
            Text("KOTA KITA — Satu Kota, Banyak Cerita", style = MaterialTheme.typography.bodySmall)
        }
    } else {
        Column(Modifier.fillMaxSize().padding(20.dp)) {
            Text("KOTA KITA", style = MaterialTheme.typography.titleMedium)
            Text("Control Center", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(6.dp))
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "MODE DEMO • Data contoh, belum terhubung ke Discord",
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(Modifier.height(18.dp))
            Text("Ringkasan Bot", style = MaterialTheme.typography.titleLarge)
            Text("4 bot terdaftar dalam contoh dashboard.")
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
            Button(
                onClick = {
                    loggedIn = false
                    username = ""
                    password = ""
                    message = "Kamu sudah keluar dari mode demo."
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Keluar") }
        }
    }
}
