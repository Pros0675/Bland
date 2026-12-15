package com.example.myvpn
import android.app.Activity; import android.content.Intent; import android.net.VpnService
import android.os.Bundle; import android.widget.*
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private var session: Session? = null
    private lateinit var status: TextView

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val user = EditText(this).apply { hint = "Username" }
        val pass = EditText(this).apply { hint = "Password"; inputType = 129 }
        status = TextView(this).apply { text = "Haijaunganishwa" }
        val login = Button(this).apply { text = "Ingia" }
        val connect = Button(this).apply { text = "Connect" }
        login.setOnClickListener { thread {
            Api.login(user.text.toString(), pass.text.toString())
                .onSuccess { session = it; runOnUiThread { status.text = "Servers: ${it.profiles.size}" } }
                .onFailure { runOnUiThread { status.text = it.message } }
        } }
        connect.setOnClickListener {
            val s = session ?: return@setOnClickListener
            TunnelVpnService.pending = s
            VpnService.prepare(this)?.let { startActivityForResult(it, 1) } ?: startVpn()
        }
        setContentView(LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40, 80, 40, 40)
            listOf(user, pass, login, connect, status).forEach { addView(it) } })
    }
    override fun onActivityResult(r: Int, c: Int, d: Intent?) { if (r == 1 && c == RESULT_OK) startVpn() }
    private fun startVpn() = startForegroundService(Intent(this, TunnelVpnService::class.java))
}
