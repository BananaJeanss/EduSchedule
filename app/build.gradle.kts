plugins { alias(libs.plugins.android.application); alias(libs.plugins.kotlin.compose) }
android {
    namespace = "dev.bananajeans.eduschedule"
    compileSdk = 37
    compileSdkMinor = 2
    defaultConfig {
        applicationId = "dev.bananajeans.eduschedule"
        minSdk = 26
        targetSdk = 37
        versionCode = providers.gradleProperty("versionCode").orElse("1").get().toInt()
        versionName = providers.gradleProperty("versionName").orElse("0.4.0").get()
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    val signingFile = providers.environmentVariable("SIGNING_KEYSTORE_PATH")
    signingConfigs {
        if (signingFile.isPresent) create("release") {
            storeFile = file(signingFile.get())
            storePassword = providers.environmentVariable("SIGNING_STORE_PASSWORD").get()
            keyAlias = providers.environmentVariable("SIGNING_KEY_ALIAS").get()
            keyPassword = providers.environmentVariable("SIGNING_KEY_PASSWORD").get()
        }
    }
    buildTypes {
        debug { applicationIdSuffix = ".debug"; versionNameSuffix = "-debug" }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            if (signingFile.isPresent) signingConfig = signingConfigs.getByName("release")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    testOptions { unitTests.isReturnDefaultValues = true }
    lint { abortOnError = true; checkReleaseBuilds = true; disable += "NewerVersionAvailable" }
}
kotlin { jvmToolchain(17) }
configurations.matching { it.name.contains("AndroidTest") }.configureEach {
    // AndroidX Test 1.3 / Espresso 3.7 require 1.2.0, while published
    // transitive metadata still carries a strict 1.1.0 lock constraint.
    resolutionStrategy.force(
        "androidx.concurrent:concurrent-futures:1.2.0",
        "androidx.concurrent:concurrent-futures-ktx:1.2.0"
    )
}
dependencies {
    implementation(project(":sync"))
    implementation(libs.wearable)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.preview)
    implementation(libs.compose.material3)
    implementation(libs.activity)
    implementation(libs.lifecycle)
    implementation(libs.lifecycle.runtime)
    implementation(libs.core)
    implementation(libs.work)
    implementation(libs.coroutines)
    debugImplementation(libs.compose.tooling)
    debugImplementation(libs.compose.test.manifest)
    testImplementation(libs.junit)
    testImplementation(libs.json)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.test)
    androidTestImplementation(libs.test.runner)
    androidTestImplementation(libs.test.ext)
    // Keep the Android test runtime aligned with AndroidX Test 1.3's futures dependency.
    androidTestImplementation("androidx.concurrent:concurrent-futures:1.2.0")
    androidTestImplementation("androidx.concurrent:concurrent-futures-ktx:1.2.0")
}
