import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

val rootGoogleServices = rootProject.file("google-services.json")
val appGoogleServices = project.file("google-services.json")
val hasFirebaseConfig = rootGoogleServices.exists() || appGoogleServices.exists()
if (rootGoogleServices.exists()) {
    rootGoogleServices.copyTo(appGoogleServices, overwrite = true)
}
if (hasFirebaseConfig) {
    apply(plugin = "com.google.gms.google-services")
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) {
        keystorePropertiesFile.inputStream().use { load(it) }
    }
}

val envKeystorePath: String? = System.getenv("KEYSTORE_PATH")
val releaseStoreFile = when {
    keystoreProperties.getProperty("storeFile")?.isNotBlank() == true ->
        rootProject.file(keystoreProperties.getProperty("storeFile"))
    !envKeystorePath.isNullOrBlank() -> file(envKeystorePath)
    else -> null
}
val hasReleaseSigning = releaseStoreFile != null && releaseStoreFile.exists()

android {
    namespace = "com.kumkum.home"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.kumkum.home"
        minSdk = 26
        targetSdk = 35
        versionCode = 5
        versionName = "5.0.0"

        buildConfigField("boolean", "FIREBASE_CONFIGURED", hasFirebaseConfig.toString())

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    if (hasFirebaseConfig) {
        sourceSets.getByName("main") {
            java.srcDir("src/fcm/java")
        }
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = releaseStoreFile
                storePassword = keystoreProperties.getProperty("storePassword")
                    ?: System.getenv("KEYSTORE_PASSWORD")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                    ?: System.getenv("KEY_ALIAS")
                keyPassword = keystoreProperties.getProperty("keyPassword")
                    ?: System.getenv("KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    lint {
        abortOnError = true
        checkReleaseBuilds = false
    }
}

if (hasFirebaseConfig) {
    androidComponents {
        onVariants { variant ->
            variant.sources.manifests.addStaticManifestFile("src/fcm/AndroidManifest.xml")
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)

    if (hasFirebaseConfig) {
        implementation(libs.firebase.messaging)
    }

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.compose.material3)

    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
}
