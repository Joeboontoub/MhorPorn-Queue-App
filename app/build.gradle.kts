import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.services) // reads app/google-services.json (Firebase)
}

// Server address comes from server.properties (not in git), so each developer/phone setup can differ.
// Emulator default: 10.0.2.2 = the computer running Android Studio.
val serverProps = Properties().apply {
    val f = rootProject.file("server.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
val serverUrl: String = serverProps.getProperty("mhorporn.serverUrl", "http://10.0.2.2:8080/")

android {
    namespace = "com.jojocode.mhorporn"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.jojocode.mhorporn"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "SERVER_URL", "\"$serverUrl\"")
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        debug {
            // Development: allow plain HTTP to a server on the local Wi-Fi
            manifestPlaceholders["usesCleartext"] = "true"
        }
        release {
            // Production must use HTTPS
            manifestPlaceholders["usesCleartext"] = "false"
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)

    // Push notifications (Firebase Cloud Messaging)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)

    // REST API client for the Spring Boot server
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)

    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}

// Show details of deprecated API use when compiling
tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.add("-Xlint:deprecation")
}
