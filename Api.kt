package com.example.myvpn
import okhttp3.*; import okhttp3.MediaType.Companion.toMediaType; import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

data class Profile(val name: String, val nsDomain: String, val pubKey: String,
                   val resolver: String, val sshHost: String, val sshPort: Int)
data class Session(val username: String, val password: String, val profiles: List<Profile>)

object Api {
    // TODO: weka URL ya backend yako (HTTPS ukishahamisha kwenye VPS)
    const val BASE = "http://10.0.2.2:3000"
    private val http = OkHttpClient()

    fun login(user: String, pass: String): Result<Session> = runCatching {
        val body = JSONObject().put("username", user).put("password", pass).toString()
            .toRequestBody("application/json".toMediaType())
        http.newCall(Request.Builder().url("$BASE/api/login").post(body).build()).execute().use { r ->
            val j = JSONObject(r.body!!.string())
            if (!r.isSuccessful) error(j.optString("error", "Imeshindikana"))
            val arr = j.getJSONArray("servers")
            Session(user, pass, (0 until arr.length()).map {
                val s = arr.getJSONObject(it)
                Profile(s.getString("name"), s.getString("nsDomain"), s.getString("pubKey"),
                    s.optString("resolver", "8.8.8.8"), s.getString("sshHost"), s.optInt("sshPort", 22))
            })
        }
    }
}
