plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "ir.laghv11.poc"
    compileSdk = 35
    defaultConfig { applicationId = "ir.laghv11.poc"; minSdk = 30; targetSdk = 35; versionCode = 1; versionName = "0.1-poc" }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
