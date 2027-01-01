import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val keystoreProperties = Properties()
val keystorePropertiesFile = rootProject.file("keystore.properties")
if (keystorePropertiesFile.isFile) {
    keystorePropertiesFile.inputStream().use { keystoreProperties.load(it) }
}

fun signingValue(envName: String, propertyName: String): String? {
    val fromEnv = System.getenv(envName)?.trim().orEmpty()
    if (fromEnv.isNotEmpty()) return fromEnv
    return keystoreProperties.getProperty(propertyName)?.trim()?.takeIf { it.isNotEmpty() }
}

val releaseStorePath = signingValue("CHARLIE_DASH_KEYSTORE", "storeFile")
val releaseStorePassword = signingValue("CHARLIE_DASH_STORE_PASSWORD", "storePassword")
val releaseKeyAlias = signingValue("CHARLIE_DASH_KEY_ALIAS", "keyAlias")
val releaseKeyPassword = signingValue("CHARLIE_DASH_KEY_PASSWORD", "keyPassword")
val releaseStoreFile = releaseStorePath?.let { path ->
    val candidate = file(path)
    if (candidate.isAbsolute) candidate else rootProject.file(path)
}
val releaseSigningReady = releaseStoreFile?.isFile == true &&
    !releaseStorePassword.isNullOrBlank() &&
    !releaseKeyAlias.isNullOrBlank() &&
    !releaseKeyPassword.isNullOrBlank()

android {
    namespace = "com.culpen90.charliedash"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.culpen90.charliedash"
        minSdk = 26
        targetSdk = 35
        versionCode = 3
        versionName = "1.1.1"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            if (releaseSigningReady) {
                storeFile = releaseStoreFile
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

fun requireReleaseSigning() {
    if (releaseSigningReady) return
    throw GradleException(
        "Release signing is not configured. Set CHARLIE_DASH_KEYSTORE, " +
            "CHARLIE_DASH_STORE_PASSWORD, CHARLIE_DASH_KEY_ALIAS, and CHARLIE_DASH_KEY_PASSWORD, " +
            "or provide a local keystore.properties. Refusing to fall back to the debug key.",
    )
}

tasks.configureEach {
    if (name == "packageRelease" || name == "assembleRelease" || name == "bundleRelease" || name == "signReleaseBundle") {
        doFirst { requireReleaseSigning() }
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
