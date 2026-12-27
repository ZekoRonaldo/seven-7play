plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "com.seven.play7"
    compileSdkVersion("android-37.2")

    defaultConfig {
        applicationId = "com.seven.play7"
        minSdk = 26
        targetSdk = 37
        versionCode = 22
        versionName = "1.0.21"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables { useSupportLibrary = true }
    }

    // The signing key never lives in source control. CI materialises it from a repository
    // secret and points these environment variables at it; a local build falls back to the
    // machine's own debug key. See docs/signing.md.
    val pinnedKeystore = System.getenv("SEVEN_KEYSTORE_PATH")?.let { file(it) }
    val pinnedAlias = System.getenv("SEVEN_KEYSTORE_ALIAS") ?: "seven7play"
    val pinnedStorePass = System.getenv("SEVEN_KEYSTORE_PASSWORD") ?: ""
    val pinnedKeyPass = System.getenv("SEVEN_KEY_PASSWORD") ?: pinnedStorePass

    signingConfigs {
        if (pinnedKeystore != null && pinnedKeystore.exists()) {
            create("pinned") {
                storeFile = pinnedKeystore
                keyAlias = pinnedAlias
                storePassword = pinnedStorePass
                keyPassword = pinnedKeyPass
            }
        }
    }

    buildTypes {
        debug {
            signingConfig = if (pinnedKeystore != null && pinnedKeystore.exists()) {
                signingConfigs.getByName("pinned")
            } else {
                signingConfigs.getByName("debug")
            }
            // This is the build that ships, so this is the build that shrinks. Debug builds
            // skip R8 and resource shrinking by default, which is why the APK was 27 MB: it
            // carried 2,080 icons the app never draws and a pile of Guava it never calls.
            // The package id and the signing key are untouched, so it installs over the last
            // build exactly as before.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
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

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all { it.systemProperty("robolectric.graphicsMode", "NATIVE") }
        }
    }

    packaging {
        resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("room.incremental", "true")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.service)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.session)
    implementation(libs.androidx.media3.ui)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.palette.ktx)
    implementation(libs.coil.compose)
    implementation(libs.kotlinx.coroutines.android)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.compose.ui.test.junit4)
    testImplementation(platform(libs.androidx.compose.bom))
    debugImplementation(libs.compose.ui.test.manifest)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
