package id.kotakita.controlcenter

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                LoginScreen()
            }
        }
    }
}

private val httpClient = OkHttpClient.Builder()
    .connectTimeout(15, TimeUnit.SECONDS)
    .readTimeout(20, TimeUnit.SECONDS)
    .build()

@Composable
private fun LoginScreen() {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var authenticated by remember { mutableStateOf(false) }
    var accessToken by remember { mutableStateOf<String?>(null) }

    val apiBaseUrl = BuildConfig.API_BASE_URL.trim().trimEnd('/')

    Surface(modifier = Modifier.fillMaxSize()) {
        if (authenticated) {
            Column(
                modifier = Modifier.fillMaxSize().padding(28.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("KOTA KITA", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(12.dp))
                Text("Login berhasil.", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Text("Autentikasi server berhasil. Sesi tersimpan selama aplikasi terbuka.")
                Spacer(Modifier.height(24.dp))
                Button(onClick = {
                    authenticated = false
                    accessToken = null
                    username = ""
                    password = ""
                    status = ""
                }) {
                    Text("Keluar")
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("KOTA KITA", style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(28.dp))
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it; status = "" },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Username") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    enabled = !loading
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; status = "" },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Password") },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    enabled = !loading
                )
                androidx.compose.material3.TextButton(
                    onClick = { passwordVisible = !passwordVisible },
                    enabled = !loading
                ) {
                    Text(if (passwordVisible) "Sembunyikan password" else "Tampilkan password")
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (username.isBlank() || password.isBlank()) {
                            status = "Username dan password wajib diisi."
                        } else if (apiBaseUrl.isBlank()) {
                            status = "Alamat API belum diatur. Build APK dengan API_BASE_URL."
                        } else {
                            loading = true
                            status = "Menghubungkan ke server..."
                            submitLogin(
                                baseUrl = apiBaseUrl,
                                username = username.trim(),
                                password = password,
                                onResult = { success, message, token ->
                                    loading = false
                                    status = message
                                    authenticated = success
                                    accessToken = token
                                }
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !loading,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.height(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Login")
                    }
                }
                if (status.isNotBlank()) {
                    Spacer(Modifier.height(14.dp))
                    Text(status, style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(Modifier.height(40.dp))
                Text("Versi 1.0.0", style = MaterialTheme.typography.bodySmall)
                Text("Rizz - KOTA KITA", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

private fun submitLogin(
    baseUrl: String,
    username: String,
    password: String,
    onResult: (Boolean, String, String?) -> Unit
) {
    val payload = JSONObject()
        .put("username", username)
        .put("password", password)
        .toString()
        .toRequestBody("application/json; charset=utf-8".toMediaType())

    val request = Request.Builder()
        .url("$baseUrl/api/auth/login")
        .post(payload)
        .build()

    val mainHandler = Handler(Looper.getMainLooper())

    httpClient.newCall(request).enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            mainHandler.post {
                onResult(false, "Tidak bisa menghubungi server. Periksa koneksi dan alamat API.", null)
            }
        }

        override fun onResponse(call: Call, response: Response) {
            response.use {
                val body = it.body?.string().orEmpty()
                val result = if (it.isSuccessful) {
                    try {
                        val json = JSONObject(body)
                        val token = json.optString("access_token")
                        if (token.isNotBlank()) {
                            Triple(true, "Login berhasil.", token)
                        } else {
                            Triple(false, "Respons server tidak valid.", null)
                        }
                    } catch (_: Exception) {
                        Triple(false, "Respons server tidak dapat dibaca.", null)
                    }
                } else {
                    val detail = try {
                        JSONObject(body).optString("detail")
                    } catch (_: Exception) {
                        ""
                    }
                    Triple(false, when (it.code) {
                        401 -> "Username atau password salah."
                        503 -> "Akun admin belum dikonfigurasi di server."
                        else -> if (detail.isNotBlank()) detail else "Login gagal (HTTP ${it.code})."
                    }, null)
                }
                mainHandler.post { onResult(result.first, result.second, result.third) }
            }
        }
    })
}
