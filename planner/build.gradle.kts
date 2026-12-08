import java.time.Duration

/*
 * Konkur planner v15.1, integrated into MyAppCfu as an Android LIBRARY module.
 *
 * Why a library module (and the engine folded into it under ir.konkur.engine):
 *  - its own namespace (ir.konkur.planner → its own R class), its own manifest (merged into the app), its own Room
 *    database class + file and its own KSP / Room schema folder, so nothing in the app's build or database changes;
 *  - the source's pure-JVM :engine module is compiled here instead of as a separate kotlin-jvm module because CI runs
 *    `./gradlew testDebugUnitTest`, a task a plain JVM module does not have — its tests would silently never run — and
 *    because AGP 9's built-in Kotlin makes a second Kotlin plugin flavour in the build an avoidable risk.
 */
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.google.devtools.ksp)
}

android {
    namespace = "ir.konkur.planner"
    compileSdk = 36

    defaultConfig {
        // the host's minSdk; every planner component is disabled below API 26 (@bool/kp_planner_enabled)
        minSdk = 24
        consumerProguardFiles("consumer-rules.pro")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = false
    }
    testOptions { unitTests { isIncludeAndroidResources = false; isReturnDefaultValues = true } }
    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

kotlin {
    compilerOptions {
        optIn.addAll(
            "androidx.compose.material3.ExperimentalMaterial3Api",
            "androidx.compose.foundation.ExperimentalFoundationApi",
            "androidx.compose.foundation.layout.ExperimentalLayoutApi"
        )
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

tasks.withType<Test>().configureEach {
    timeout.set(Duration.ofMinutes(20))
    maxHeapSize = "2g"
    jvmArgs("-Xss16m")
    systemProperty("file.encoding", "UTF-8")
    testLogging { events("failed", "skipped") }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.compose.animation.graphics)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    testImplementation(libs.junit)
}
