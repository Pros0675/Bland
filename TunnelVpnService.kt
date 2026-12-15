package com.example.myvpn
import android.app.*; import android.content.Intent; import android.net.VpnService
import android.os.ParcelFileDescriptor
import android.util.Log

class TunnelVpnService : VpnService() {
    companion object { var pending: Session? = null; const val TAG = "MyVPN" }
    private var tun: ParcelFileDescriptor? = null
    private var worker: Thread? = null

    override fun onStartCommand(i: Intent?, f: Int, id: Int): Int {
        val ch = "vpn"; getSystemService(NotificationManager::class.java)
            .createNotificationChannel(NotificationChannel(ch, "VPN", NotificationManager.IMPORTANCE_LOW))
        startForeground(1, Notification.Builder(this, ch).setContentTitle("VPN inafanya kazi")
            .setSmallIcon(android.R.drawable.ic_lock_lock).build())
        worker = Thread { run() }.also { it.start() }
        return START_STICKY
    }

    private fun run() {
        val s = pending ?: return; val p = s.profiles.firstOrNull() ?: return
        try {
            // 1) DNSTT client: 127.0.0.1:7000 -> (DNS resolver) -> dnstt-server -> SSH server
            //    TODO: Dnstt.start(p.resolver, p.nsDomain, p.pubKey, "127.0.0.1:7000")  // gomobile .aar
            // 2) SSH ndani ya DNSTT + SOCKS ya ndani 127.0.0.1:1080
            //    TODO: sshj -> connect("127.0.0.1", 7000), authPassword(s.username, s.password),
            //          ForwardingServer / local SOCKS proxy kwenye 1080
            // 3) TUN interface
            tun = Builder().setSession("MyVPN").addAddress("10.0.0.2", 32).addRoute("0.0.0.0", 0)
                .addDnsServer("8.8.8.8").setMtu(1500).addDisallowedApplication(packageName).establish()
            // 4) tun2socks: peleka trafiki ya tun (fd) kwenye SOCKS 127.0.0.1:1080
            //    TODO: HevSocks5Tunnel.start(tun!!.fd, "127.0.0.1", 1080)
            Log.i(TAG, "Imeunganishwa: ${p.name}")
        } catch (e: Exception) { Log.e(TAG, "Hitilafu: ${e.message}"); stopSelf() }
    }

    override fun onDestroy() { tun?.close(); worker?.interrupt(); super.onDestroy() }
}
