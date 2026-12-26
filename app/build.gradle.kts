plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val smflixVersionCode = providers.environmentVariable("SMFLIX_VERSION_CODE").orNull?.toIntOrNull() ?: 1
val smflixVersionName = providers.environmentVariable("SMFLIX_VERSION_NAME").orNull ?: "1.0"

val releaseStorePath = providers.environmentVariable("SMFLIX_KEYSTORE_PATH").orNull
val releaseStorePassword = providers.environmentVariable("SMFLIX_KEYSTORE_PASSWORD").orNull
val releaseKeyAlias = providers.environmentVariable("SMFLIX_KEY_ALIAS").orNull
val releaseKeyPassword = providers.environmentVariable("SMFLIX_KEY_PASSWORD").orNull

android {
    namespace = "com.myapp.streamingapp"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.myapp.streamingapp"
        minSdk = 24
        targetSdk = 34
        versionCode = smflixVersionCode
        versionName = smflixVersionName
    }

    signingConfigs {
        create("release") {
            if (!releaseStorePath.isNullOrBlank()) {
                storeFile = file(releaseStorePath)
                storeType = "JKS"
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        getByName("release") {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
        }
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.webkit:webkit:1.12.1")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation(platform("androidx.compose:compose-bom:2024.05.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.compose.material:material-icons-extended:1.6.7")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("io.coil-kt:coil-compose:2.6.0")
    implementation("androidx.palette:palette-ktx:1.0.0")
}
