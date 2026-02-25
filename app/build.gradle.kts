plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // Kotlin 2.0+ ve K2 derleyicisi için en uyumlu KSP sürümü
    id("com.google.devtools.ksp") version "2.0.21-1.0.28"
}

android {
    namespace = "com.ec.fieldops"
    compileSdk = 36 // Daha stabil olan 34'ten devam edelim

    defaultConfig {
        applicationId = "com.ec.fieldops"
        minSdk = 24
        targetSdk = 36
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

    // Modern Kotlin 2.x yapılandırması
    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
            // K2 derleyicisi uyarısını ve KSP çakışmasını önlemek için
            freeCompilerArgs.add("-Xjdk-release=17")
        }
    }

    buildFeatures {
        compose = true
    }
}

ksp {
    arg("room.generateKotlin", "true")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)

    // Kotlin 2.0+ ile uyumlu Room sürümü (2.7.0-alpha11 veya üstü önerilir)
    val room_vs = "2.7.0-alpha11"
    implementation("androidx.room:room-runtime:$room_vs")
    ksp("androidx.room:room-compiler:$room_vs")
    implementation("androidx.room:room-ktx:$room_vs")
    testImplementation("androidx.room:room-testing:$room_vs")

    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.activity:activity-compose:1.9.0")

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
