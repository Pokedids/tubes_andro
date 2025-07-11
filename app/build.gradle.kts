plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.tubes_andro"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.tubes_andro"
        minSdk = 28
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // Dependensi Room Persistence Library
    implementation(libs.room.runtime)
    implementation(libs.room.common.jvm)
    // Untuk Java, gunakan 'annotationProcessor'
    annotationProcessor(libs.room.compiler)
    // Room KTX untuk dukungan Coroutines (opsional, tapi bisa digunakan di Java untuk async ops dengan ExecutorService)
    implementation(libs.room.ktx)

    // Dependensi Glide
    implementation(libs.glide)
    annotationProcessor(libs.glide.compiler)

    // Dependensi Google play service location
    implementation(libs.playservices.location)

    // Dependensi SwipeRefreshLayout
    implementation(libs.swiperefreshlayout)

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}