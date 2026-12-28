import java.util.Properties
plugins { alias(libs.plugins.android); alias(libs.plugins.kotlin.android); alias(libs.plugins.kotlin.compose); alias(libs.plugins.roborazzi) }
val signPath = System.getenv("MI5G_HUB_SIGNING") ?: "/workspace/apps/mi5g-hub-release-keystore/signing.properties"
val signingProps = file(signPath).takeIf { it.isFile }?.let { Properties().apply { it.inputStream().use(::load) } }
android {
 namespace = "com.midroid.hub"; compileSdk = 36
 defaultConfig { applicationId = "com.midroid.hub"; minSdk = 26; targetSdk = 36; versionCode = 19; versionName = "1.4.4"; testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner" }
 signingConfigs { if (signingProps != null) create("release") { storeFile = file(signingProps.getProperty("storeFile")); storePassword = signingProps.getProperty("storePassword"); keyAlias = signingProps.getProperty("keyAlias"); keyPassword = signingProps.getProperty("keyPassword") } }
 buildTypes { release { isMinifyEnabled = true; isShrinkResources = true; isDebuggable = false; signingConfig = signingConfigs.findByName("release"); proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"),"proguard-rules.pro"); if (signingProps == null) logger.warn("Mi5G Hub: signing properties missing; release will be unsigned") } }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 buildFeatures { compose = true; buildConfig = true }
 testOptions { unitTests.isIncludeAndroidResources = true; unitTests.all { it.environment("MI5G_NETWORK_TEST", System.getenv("MI5G_NETWORK_TEST") ?: "") } }
}
kotlin { jvmToolchain(17) }
roborazzi { outputDir = file("../docs/screenshots") }
dependencies {
 implementation(libs.core); implementation(libs.lifecycle.runtime); implementation(libs.lifecycle.vm); implementation(libs.activity)
 implementation(platform(libs.compose.bom)); implementation(libs.compose.ui); implementation(libs.material3); implementation(libs.icons)
 implementation(libs.work); implementation(libs.datastore); implementation(libs.serialization); implementation(libs.okhttp); implementation(libs.zxing.core)
 debugImplementation(libs.compose.tooling)
 testImplementation(libs.junit); testImplementation(libs.robolectric); testImplementation(libs.compose.test); testImplementation(libs.roborazzi.compose); testImplementation(libs.roborazzi.rule); testImplementation(libs.mockwebserver)
}
