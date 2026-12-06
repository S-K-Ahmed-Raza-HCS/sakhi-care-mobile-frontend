import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.google.services)
    id("org.sonarqube") version "7.3.1.8318"
}

val localProperties = Properties().apply{
    val localPropertiesFile = rootProject.file("local.properties")
    if(localPropertiesFile.exists()){
        localPropertiesFile.inputStream().use (::load)
    }
}

android {
    namespace = "com.buildsol.sakhicare"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        buildConfigField("String", "CLIENT_ID", "\"${localProperties.getProperty("CLIENT_ID") ?: ""}\"")
        buildConfigField("String", "GOOGLE_AUTH_ID", "\"${localProperties.getProperty("GOOGLE_AUTH_ID") ?: ""}\"")
        applicationId = "com.buildsol.sakhicare"
        minSdk = 27
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    buildToolsVersion = "36.0.0"
}

sonar {
    properties {
        property("sonar.projectKey", "SakhiCare")
        property("sonar.projectName", "Sakhi Care")
        property("sonar.host.url", "http://localhost:9000")
        property("sonar.token", System.getenv("SONAR_TOKEN"))
    }
}

dependencies {
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.foundation.layout)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.androidx.junit.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.core.ktx)
    implementation(libs.google.firebase.auth)
    implementation(libs.googleid)
    implementation(libs.material3)
    implementation(libs.navigation3.runtime)
    implementation(libs.ui.graphics)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Core Android
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // Jetpack Compose
    implementation(platform(libs.androidx.compose.bom))


    // Navigation
    implementation(libs.androidx.navigation.compose)


    // Room Database
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // Firebase
    implementation(platform(libs.firebase.bom))
//    implementation(libs.firebase.auth)
//    implementation(libs.firebase.firestore)
//    implementation(libs.firebase.analytics)
//    implementation(libs.firebase.crashlytics)
//    implementation(libs.firebase.config)
    implementation(libs.firebase.messaging)

    // Google Play Billing
    implementation(libs.billing)

    // WorkManager
    implementation(libs.work.runtime)

    // DataStore
    implementation(libs.datastore)

    // Kotlin Serialization
    implementation(libs.serialization.json)

    // Image Loading
    implementation(libs.coil.compose)
    implementation(libs.coil.network)

    // Charts (Premium Insights)
    implementation(libs.vico.compose)

    // Runtime Permissions
    implementation(libs.permissions)

    // Lottie Animations
    implementation(libs.lottie)

    // Splash Screen
    implementation(libs.splashscreen)

    // Logging
    implementation(libs.timber)

    // Encrypted Storage
    implementation(libs.security.crypto)

    //Retrofit
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx)
    implementation(libs.okhttp)
    implementation(libs.logging)

    //test
    testImplementation(libs.kotlinx.coroutines.test)

    //Dagger Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)

    implementation(libs.androidx.compose.material.icons.extended)

    //Kizitonwose Calendar
    implementation(libs.compose)

    implementation(libs.androidx.lifecycle.viewmodel.navigation3)

}