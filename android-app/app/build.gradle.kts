import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileOutputStream
import java.security.KeyFactory
import java.security.KeyStore
import java.security.cert.CertificateFactory
import java.security.spec.PKCS8EncodedKeySpec
import java.util.Base64

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("kotlin-kapt")
}

if (file("google-services.json").exists() && file("google-services.json").length() > 10L) {
    apply(plugin = "com.google.gms.google-services")
}

/**
 * Keystore resolution priority (highest first):
 * 1. SIGNING_KEY secret (base64-encoded .jks) - decoded to temp file, used for CI
 * 2. ANDROID_KEYSTORE_PATH env / androidKeystorePath property - explicit file path
 * 3. Local keystore/release.keystore - committed fallback for local builds
 * 4. Reconstruct from PEM files - legacy fallback if keystore absent
 *
 * This ensures CI always uses the permanent keystore from SIGNING_KEY secret,
 * while local builds work without any secrets set.
 */
val signingKeyBase64 = System.getenv("SIGNING_KEY")?.takeIf { it.isNotBlank() }
val keystoreFromSecret: File? = if (signingKeyBase64 != null) {
    // Decode base64 JKS to a temp file in build directory (never committed)
    val tmpDir = file("$buildDir/tmpSigning").apply { mkdirs() }
    val ksFile = File(tmpDir, "signing.jks")
    try {
        val decoded = Base64.getDecoder().decode(signingKeyBase64)
        FileOutputStream(ksFile).use { it.write(decoded) }
        ksFile
    } catch (e: Exception) {
        println("WARNING: Failed to decode SIGNING_KEY secret: ${e.message}")
        null
    }
} else null

val keystorePathOverride = System.getenv("ANDROID_KEYSTORE_PATH")?.takeIf { it.isNotBlank() }
    ?: project.findProperty("androidKeystorePath")?.toString()?.takeIf { it.isNotBlank() }

val fixedKeystoreFile = when {
    keystoreFromSecret != null -> keystoreFromSecret
    keystorePathOverride != null -> file(keystorePathOverride)
    else -> file("keystore/release.keystore")
}

val keyPemFile = file("kashish-signing-key.pem")
val certPemFile = file("kashish-signing-cert.pem")
val resolvedStorePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")?.takeIf { it.isNotBlank() }
    ?: project.findProperty("androidKeystorePassword")?.toString()?.takeIf { it.isNotBlank() }
    ?: "kashish123456"
val resolvedKeyAlias = System.getenv("ANDROID_KEY_ALIAS")?.takeIf { it.isNotBlank() }
    ?: project.findProperty("androidKeyAlias")?.toString()?.takeIf { it.isNotBlank() }
    ?: "kashish_key"
val resolvedKeyPassword = System.getenv("ANDROID_KEY_PASSWORD")?.takeIf { it.isNotBlank() }
    ?: project.findProperty("androidKeyPassword")?.toString()?.takeIf { it.isNotBlank() }
    ?: resolvedStorePassword

// Never overwrite an existing production keystore; only reconstruct from PEM if keystore absent.
if (!fixedKeystoreFile.exists() && keyPemFile.exists() && certPemFile.exists()) {
    fixedKeystoreFile.parentFile?.mkdirs()
    val keyBase64 = keyPemFile.readText()
        .replace("-----BEGIN PRIVATE KEY-----", "")
        .replace("-----END PRIVATE KEY-----", "")
        .replace("\\s+".toRegex(), "")
    val keyBytes = Base64.getDecoder().decode(keyBase64)
    val privateKey = KeyFactory.getInstance("RSA").generatePrivate(PKCS8EncodedKeySpec(keyBytes))

    val certFactory = CertificateFactory.getInstance("X.509")
    val cert = certFactory.generateCertificate(ByteArrayInputStream(certPemFile.readBytes()))

    val ks = KeyStore.getInstance("PKCS12")
    ks.load(null, null)
    ks.setKeyEntry(resolvedKeyAlias, privateKey, resolvedKeyPassword.toCharArray(), arrayOf(cert))
    FileOutputStream(fixedKeystoreFile).use { out ->
        ks.store(out, resolvedStorePassword.toCharArray())
    }
}

android {
    namespace = "com.kashish.world"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.kashishhh.app"
        // Firebase 33.x requires API 23+; lowering from 24 lets Android 6.0 devices install.
        minSdk = 23
        targetSdk = 34
        versionCode = (project.findProperty("versionCodeProp")?.toString()?.toIntOrNull()) ?: 2000
        versionName = (project.findProperty("versionNameProp")?.toString()) ?: "3.2.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            storeFile = fixedKeystoreFile
            storePassword = resolvedStorePassword
            keyAlias = resolvedKeyAlias
            keyPassword = resolvedKeyPassword
            enableV1Signing = true
            enableV2Signing = true
            enableV3Signing = true
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
            isShrinkResources = false
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            matchingFallbacks = ["release"]
        }
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = false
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
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.documentfile:documentfile:1.0.1")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.activity:activity-ktx:1.9.2")
    implementation("androidx.activity:activity-compose:1.9.2")

    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.4")
    implementation("androidx.profileinstaller:profileinstaller:1.3.1")
    implementation("io.coil-kt:coil-compose:2.7.0")

    // Room Database for fast indexed local storage (liked songs, play history, offline site cache)
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")

    implementation("androidx.annotation:annotation-experimental:1.4.0")

    // Native Media3 ExoPlayer + MediaSessionService + Disk Cache for zero-stutter background music & hardware Equalizer
    implementation("androidx.media3:media3-exoplayer:1.4.1")
    implementation("androidx.media3:media3-session:1.4.1")
    implementation("androidx.media3:media3-datasource:1.4.1")
    implementation("androidx.media3:media3-database:1.4.1")
    implementation("androidx.media3:media3-common:1.4.1")

    // Firebase Cloud Messaging for high-priority data push notifications
    implementation(platform("com.google.firebase:firebase-bom:33.1.2"))
    implementation("com.google.firebase:firebase-messaging")
    implementation("com.google.firebase:firebase-firestore")
}
