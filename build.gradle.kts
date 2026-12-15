plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "com.example.myvpn"; compileSdk = 34
    defaultConfig { applicationId = "com.example.myvpn"; minSdk = 24; targetSdk = 34; versionCode = 1; versionName = "0.1" }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.hierynomus:sshj:0.38.0")          // SSH + SOCKS (dynamic forwarding)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    // TODO: dnstt-client.aar (gomobile) na hev-socks5-tunnel (.so) kwenye app/libs
}
