plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
}

android {
    namespace = "com.alanturing.dgwalker"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.alanturing.dgwalker"
        minSdk = 35
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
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
    buildFeatures {
        compose = true
    }
}

dependencies {
        val navVersion =
            "2.10.2"
        implementation(platform(libs.androidx.compose.bom))
        implementation(libs.androidx.activity.compose)
        implementation(libs.androidx.compose.material3)
        implementation("androidx.compose.material:material-icons-extended")
        implementation(libs.androidx.compose.ui)
        implementation(libs.androidx.compose.ui.graphics)
        implementation(libs.androidx.compose.ui.tooling.preview)
        implementation(libs.androidx.core.ktx)
        implementation(libs.androidx.lifecycle.runtime.ktx)
        implementation("androidx.navigation:navigation-compose:${navVersion}")
        implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
        implementation(libs.retrofit)
        implementation(libs.retrofit.converter.gson)
        implementation(libs.okhttp.logging)
        implementation(libs.androidx.datastore.preferences)
        implementation("io.coil-kt:coil-compose:2.7.0")
        testImplementation(libs.junit)
        testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
        androidTestImplementation(platform(libs.androidx.compose.bom))
        androidTestImplementation(libs.androidx.compose.ui.test.junit4)
        androidTestImplementation(libs.androidx.espresso.core)
        androidTestImplementation(libs.androidx.junit)
        debugImplementation(libs.androidx.compose.ui.test.manifest)
        debugImplementation(libs.androidx.compose.ui.tooling)

    //Hilt
        implementation("androidx.hilt:hilt-navigation-compose:1.2.0")
        implementation("com.google.dagger:hilt-android:2.60.1")
        ksp("com.google.dagger:hilt-android-compiler:2.60.1")

    //Room
        implementation("androidx.room3:room3-runtime:3.0.3")
        ksp("androidx.room3:room3-compiler:3.0.3")

    //Accompanist
    implementation("com.google.accompanist:accompanist-permissions:0.37.3")

    //WorkManager
    implementation("androidx.work:work-runtime-ktx:2.10.0")
    implementation("androidx.hilt:hilt-work:1.2.0")
    ksp("androidx.hilt:hilt-compiler:1.2.0")
    }