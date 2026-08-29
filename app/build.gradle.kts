plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android { namespace = "com.example.consumeradvocatespike"; compileSdk = 37
    defaultConfig { applicationId = "com.example.consumeradvocatespike"; minSdk = 24; targetSdk = 36; versionCode = 1; versionName = "1.0" }
    buildFeatures { buildConfig = true }
    buildTypes { getByName("debug") { buildConfigField("String", "PLANNER_PROXY_URL", "\"http://127.0.0.1:8765/v1/plan\"") } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_1_8; targetCompatibility = JavaVersion.VERSION_1_8 }
}

kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_1_8) } }

dependencies { implementation("androidx.core:core-ktx:1.17.0") }
