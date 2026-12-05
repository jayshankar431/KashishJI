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
 * 1. ANDROID_KEYSTORE_PATH env / androidKeystorePath property (if file exists) - prepared by CI or local override
 * 2. SIGNING_KEY / ANDROID_KEYSTORE_BASE64 / KEYSTORE_BASE64 env (base64-encoded JKS/PKCS12) - decoded to build temp file
 * 3. Local keystore/release.keystore - local build fallback
 * 4. Reconstruct PKCS12 from PEM key (kashish-signing-key.pem or SIGNING_KEY_PEM) + kashish-signing-cert.pem if keystore absent
 */
val keystorePathOverride = System.getenv("ANDROID_KEYSTORE_PATH")?.takeIf { it.isNotBlank() }
    ?: project.findProperty("androidKeystorePath")?.toString()?.takeIf { it.isNotBlank() }

val existingOverrideKeystore: File? = keystorePathOverride
    ?.let { file(it) }
    ?.takeIf { it.exists() && it.length() > 32L }

val rawSigningKeyEnv = listOf("SIGNING_KEY", "ANDROID_KEYSTORE_BASE64", "KEYSTORE_BASE64", "RELEASE_KEYSTORE_BASE64", "RELEASE_KEYSTORE", "ANDROID_SIGNING_KEY")
    .firstNotNullOfOrNull { System.getenv(it)?.trim()?.takeIf { v -> v.isNotBlank() } }
    ?.removeSurrounding("\"")
    ?.removeSurrounding("'")
    ?.trim()

val keystoreFromSecret: File? = if (existingOverrideKeystore == null && rawSigningKeyEnv != null) {
    val looksLikePem = rawSigningKeyEnv.contains("-----BEGIN") && rawSigningKeyEnv.contains("PRIVATE KEY-----")
    if (looksLikePem) {
        null
    } else {
        val tmpDir = layout.buildDirectory.dir("tmpSigning").get().asFile.apply { mkdirs() }
        val ksFile = File(tmpDir, "signing.jks")
        try {
            val cleanedB64 = rawSigningKeyEnv
                .replace(Regex("^data:[^;]+;base64,", RegexOption.IGNORE_CASE), "")
                .replace("\\r", "")
                .replace("\\n", "")
                .replace(Regex("\\s+"), "")
                .replace('-', '+')
                .replace('_', '/')
            val decoded = Base64.getMimeDecoder().decode(cleanedB64)
            val decodedText = String(decoded, Charsets.UTF_8)
            if (decodedText.contains("-----BEGIN") && decodedText.contains("PRIVATE KEY-----")) {
                null
            } else if (decoded.size > 32) {
                FileOutputStream(ksFile).use { it.write(decoded) }
                ksFile
            } else {
                null
            }
        } catch (e: Exception) {
            println("WARNING: Failed to decode SIGNING_KEY secret: ${e.message}")
            null
        }
    }
} else null

val fixedKeystoreFile = when {
    existingOverrideKeystore != null -> existingOverrideKeystore
    keystoreFromSecret != null -> keystoreFromSecret
    keystorePathOverride != null -> file(keystorePathOverride)
    else -> file("keystore/release.keystore")
}

val keyPemFile = file("kashish-signing-key.pem")
val certPemFile = file("kashish-signing-cert.pem")
val resolvedStorePassword = listOf("ANDROID_KEYSTORE_PASSWORD", "KEYSTORE_PASSWORD", "STORE_PASSWORD", "SIGNING_STORE_PASSWORD", "RELEASE_STORE_PASSWORD")
    .firstNotNullOfOrNull { System.getenv(it)?.takeIf { v -> v.isNotBlank() } }
    ?: project.findProperty("androidKeystorePassword")?.toString()?.takeIf { it.isNotBlank() }
    ?: "kashish123456"
val resolvedKeyAlias = listOf("ANDROID_KEY_ALIAS", "KEY_ALIAS", "SIGNING_KEY_ALIAS", "RELEASE_KEY_ALIAS")
    .firstNotNullOfOrNull { System.getenv(it)?.takeIf { v -> v.isNotBlank() } }
    ?: project.findProperty("androidKeyAlias")?.toString()?.takeIf { it.isNotBlank() }
    ?: "kashish_key"
val resolvedKeyPassword = listOf("ANDROID_KEY_PASSWORD", "KEY_PASSWORD", "SIGNING_KEY_PASSWORD", "RELEASE_KEY_PASSWORD")
    .firstNotNullOfOrNull { System.getenv(it)?.takeIf { v -> v.isNotBlank() } }
    ?: project.findProperty("androidKeyPassword")?.toString()?.takeIf { it.isNotBlank() }
    ?: resolvedStorePassword

val pemKeyText: String? = when {
    keyPemFile.exists() -> keyPemFile.readText()
    rawSigningKeyEnv != null && rawSigningKeyEnv.replace("\\n", "\n").contains("PRIVATE KEY-----") ->
        rawSigningKeyEnv.replace("\\n", "\n")
    System.getenv("SIGNING_KEY_PEM")?.isNotBlank() == true ->
        System.getenv("SIGNING_KEY_PEM")!!.trim().removeSurrounding("\"").removeSurrounding("'").replace("\\n", "\n")
    else -> null
}

// Never overwrite an existing production keystore; only reconstruct from PEM if keystore absent.
if (!fixedKeystoreFile.exists() && pemKeyText != null && certPemFile.exists()) {
    fixedKeystoreFile.parentFile?.mkdirs()
    val keyBase64 = pemKeyText
        .replace("-----BEGIN PRIVATE KEY-----", "")
        .replace("-----END PRIVATE KEY-----", "")
        .replace("\\s+".toRegex(), "")
    val keyBytes = Base64.getMimeDecoder().decode(keyBase64)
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
        versionCode = (project.findProperty("versionCodeProp")?.toString()?.toIntOrNull()) ?: 10000
        versionName = (project.findProperty("versionNameProp")?.toString()) ?: "3.4.0"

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
            isMinifyEnabled = false
            isShrinkResources = false
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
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
