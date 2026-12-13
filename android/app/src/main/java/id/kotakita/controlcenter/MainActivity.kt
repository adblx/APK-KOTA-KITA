package id.kotakita.controlcenter

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { ControlScreen() } }
    }
}

@Composable
fun ControlScreen() {
    var api by remember { mutableStateOf("https://YOUR-API-DOMAIN") }
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var token by remember { mutableStateOf("") }
    var info by remember { mutableStateOf("Masukkan HTTPS API URL dan akun admin.") }
    var names by remember { mutableStateOf(listOf<String>()) }
    val client = remember { OkHttpClient() }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("KOTA KITA", style = MaterialTheme.typography.labelLarge)
        Text("Control Center", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(api, { api = it }, label = { Text("HTTPS API URL") }, modifier = Modifier.fillMaxWidth())
        if (token.isEmpty()) {
            OutlinedTextField(user, { user = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(pass, { pass = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth())
            Button(onClick = {
                val body = JSONObject().put("username", user).put("password", pass).toString()
                    .toRequestBody("application/json".toMediaType())
                val req = Request.Builder().url(api.trimEnd('/') + "/api/auth/login").post(body).build()
                client.newCall(req).enqueue(object : Callback {
                    override fun onFailure(call: Call, e: IOException) {
                        mainHandler.post { info = e.message ?: "Koneksi gagal" }
                    }
                    override fun onResponse(call: Call, response: Response) {
                        val raw = response.body?.string().orEmpty()
                        mainHandler.post {
                            if (response.isSuccessful) {
                                token = JSONObject(raw).optString("access_token")
                                info = "Login berhasil"
                            } else info = "Login gagal: $raw"
                        }
                    }
                })
            }) { Text("Masuk") }
        } else {
            Button(onClick = {
                val req = Request.Builder().url(api.trimEnd('/') + "/api/bots")
                    .header("Authorization", "Bearer $token").get().build()
                client.newCall(req).enqueue(object : Callback {
                    override fun onFailure(call: Call, e: IOException) {
                        mainHandler.post { info = e.message ?: "Koneksi gagal" }
                    }
                    override fun onResponse(call: Call, response: Response) {
                        val raw = response.body?.string().orEmpty()
                        mainHandler.post {
                            if (response.isSuccessful) {
                                val array = JSONObject(raw).getJSONArray("items")
                                names = (0 until array.length()).map {
                                    array.getJSONObject(it).getString("name") + " — belum terhubung"
                                }
                                info = "Data bot dimuat"
                            } else info = "Gagal: $raw"
                        }
                    }
                })
            }) { Text("Muat status bot") }
            Button(onClick = { token = ""; names = emptyList() }) { Text("Keluar") }
            LazyColumn { items(names) { Text(it, Modifier.padding(vertical = 8.dp)) } }
        }
        Text(info)
        Text("KOTA KITA — Satu Kota, Banyak Cerita", style = MaterialTheme.typography.bodySmall)
    }
}
