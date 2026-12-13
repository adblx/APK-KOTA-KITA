package id.kotakita.controlcenter

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

data class BotInfo(
    val key: String,
    val name: String,
    val description: String = "",
    val status: String = "unknown"
)

data class AppSession(
    val isDemo: Boolean,
    val token: String?,
    val bots: List<BotInfo>
)

object ControlCenterApi {
    private val jsonType = "application/json; charset=utf-8".toMediaType()
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .callTimeout(25, TimeUnit.SECONDS)
        .build()

    suspend fun login(username: String, password: String): Pair<String, List<BotInfo>> =
        withContext(Dispatchers.IO) {
            val baseUrl = BuildConfig.API_BASE_URL.trim().trimEnd('/')
            if (baseUrl.isBlank()) {
                throw IOException("Server belum dikonfigurasi. Isi API_BASE_URL terlebih dahulu.")
            }
            if (!baseUrl.startsWith("https://", ignoreCase = true)) {
                throw IOException("Alamat server wajib menggunakan HTTPS.")
            }

            val payload = JSONObject()
                .put("username", username)
                .put("password", password)
                .toString()
            val loginRequest = Request.Builder()
                .url("$baseUrl/api/auth/login")
                .post(payload.toRequestBody(jsonType))
                .build()

            val token = client.newCall(loginRequest).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IOException(errorMessage(body, response.code))
                }
                JSONObject(body).optString("access_token").takeIf { it.isNotBlank() }
                    ?: throw IOException("Server tidak mengirim token autentikasi.")
            }

            val botsRequest = Request.Builder()
                .url("$baseUrl/api/bots")
                .header("Authorization", "Bearer $token")
                .get()
                .build()

            val bots = client.newCall(botsRequest).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IOException(errorMessage(body, response.code))
                }
                val items = JSONObject(body).optJSONArray("items")
                buildList {
                    if (items != null) {
                        for (index in 0 until items.length()) {
                            val item = items.optJSONObject(index) ?: continue
                            add(
                                BotInfo(
                                    key = item.optString("key"),
                                    name = item.optString("name", item.optString("key")),
                                    description = item.optString("description"),
                                    status = item.optString("status", "unknown")
                                )
                            )
                        }
                    }
                }
            }
            token to bots
        }

    private fun errorMessage(body: String, statusCode: Int): String {
        val detail = runCatching { JSONObject(body).optString("detail") }.getOrNull()
        return detail?.takeIf { it.isNotBlank() } ?: when (statusCode) {
            401 -> "Username atau password salah."
            503 -> "Server belum siap menerima login."
            else -> "Server mengembalikan kesalahan ($statusCode)."
        }
    }
}
