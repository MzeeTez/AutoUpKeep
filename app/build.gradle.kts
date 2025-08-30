plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.gms.google.services)
    id("org.jetbrains.kotlin.android") version "1.9.22" // ✅ Added Kotlin plugin
}

android {
    namespace = "com.example.autoupkeep"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.autoupkeep"
        minSdk = 30
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // ✅ Kotlin options only work if kotlin-android plugin is applied
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // AndroidX libraries
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.activity:activity-ktx:1.9.0")

    // Firebase
    implementation("com.google.firebase:firebase-database-ktx:21.0.0")
    implementation("com.google.firebase:firebase-firestore-ktx:25.0.0")

    // Splash screen API
    implementation("androidx.core:core-splashscreen:1.0.1")

    // MPAndroidChart (needs JitPack)
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")

    // GraphView (alternative)
    implementation("com.jjoe64:graphview:4.2.2")
    implementation(libs.activity)

    // Test libraries
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}
