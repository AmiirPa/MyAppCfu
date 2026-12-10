import com.android.tools.profgen.ArtProfileSerializer
import com.android.tools.profgen.extractProfileAsDm
import java.io.ByteArrayOutputStream
import java.time.Duration
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.devtools.ksp)
    alias(libs.plugins.secrets)
    alias(libs.plugins.google.services)
}

android {
    namespace = "com.example"
    compileSdk = 36

    defaultConfig {
        // applicationId "com.aistudio.konkoorensani.fhkzqp"
        applicationId = "com.aistudio.konkoorensani.fhkzqp"
        minSdk = 24
        targetSdk = 36
        // versionCode 59
        versionCode = 59
        // versionName "58.1"
        versionName = "58.1"
        // CI build number: every CI build gets a higher versionCode and a visible build tag,
        // so a newly installed APK is never mistaken for (or silently kept as) an older one.
        System.getenv("BUILD_NUMBER")?.toIntOrNull()?.let { build ->
            versionCode = 581000 + build
            versionName = "58.1-b$build"
        }

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

  // Do not remove or modify these signingConfigs. They are necessary for building, installing,
  // and updating Android apps in AI Studio.
  signingConfigs {
    create("release") {
      val customPath = System.getenv("KEYSTORE_PATH")
      val keystoreFile = if (customPath != null) file(customPath) else file("${rootDir}/my-upload-key.jks")
      if (keystoreFile.exists() && !System.getenv("STORE_PASSWORD").isNullOrBlank()) {
        storeFile = keystoreFile
        storePassword = System.getenv("STORE_PASSWORD")
        keyAlias = if (!System.getenv("KEY_ALIAS").isNullOrBlank()) System.getenv("KEY_ALIAS") else "upload"
        keyPassword = if (!System.getenv("KEY_PASSWORD").isNullOrBlank()) System.getenv("KEY_PASSWORD") else System.getenv("STORE_PASSWORD")
      } else {
        storeFile = file("${rootDir}/debug.keystore")
        storePassword = "android"
        keyAlias = "androiddebugkey"
        keyPassword = "android"
      }
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  // Official-release gate (CI job "official-release" sets REQUIRE_UPLOAD_KEY=true): the "release"
  // signingConfig above silently falls back to debug.keystore when the upload key or STORE_PASSWORD is
  // missing. That fallback is kept for AI Studio / everyday CI builds, but an official release must fail.
  if (System.getenv("REQUIRE_UPLOAD_KEY") == "true") {
    val officialKeystore = System.getenv("KEYSTORE_PATH")?.let { file(it) } ?: file("${rootDir}/my-upload-key.jks")
    if (!officialKeystore.exists() || System.getenv("STORE_PASSWORD").isNullOrBlank()) {
      throw GradleException(
        "REQUIRE_UPLOAD_KEY=true but the upload keystore (${officialKeystore.path}) or STORE_PASSWORD is missing; " +
          "refusing to sign an official release with debug.keystore."
      )
    }
  }

  buildTypes {
    release {
      isCrunchPngs = true
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("release")
    }
    debug {
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("debugConfig")
    }
  }
  lint {
    abortOnError = false
    checkReleaseBuilds = false
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  // v7-ui: فقط منابع فارسی و انگلیسی (ترجمه‌های ده‌ها زبان دیگر کتابخانه‌ها از APK حذف می‌شوند).
  androidResources {
    localeFilters += setOf("fa", "en")
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
  packaging {
    resources {
      excludes += setOf(
        "META-INF/*.kotlin_module", "META-INF/*.version", "META-INF/LICENSE*", "META-INF/NOTICE*",
        "META-INF/AL2.0", "META-INF/LGPL2.1", "DebugProbesKt.bin", "kotlin/**/*.kotlin_builtins"
      )
    }
  }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}


// perf-jank: install-time AOT for the APK the user installs by hand.
// AGP puts the baseline profile only at assets/dexopt/baseline.prof, which androidx.profileinstaller hands to ART for
// the phone's *idle* background compile. A sideloaded APK therefore runs interpreted/JIT ("verify") after every
// install until the phone is idle and charging — and every new build starts that over. ART Service (Android 14+)
// also reads an embedded profile at assets/art-profile/baseline.prof and compiles it during the install itself.
// This task transcodes AGP's compiled profile (keyed to the final R8 dex) to ART's v0.1.5 format with AGP's own
// profgen and adds it as that asset. If anything is missing it adds nothing (the APK is then exactly as before).
abstract class EmbeddedArtProfileTask : DefaultTask() {
    @get:InputFiles
    abstract val compiledProfileDirs: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun run() {
        val out = outputDir.get().asFile
        out.deleteRecursively()
        out.mkdirs()
        val files = compiledProfileDirs.asFileTree.files
        val prof = files.firstOrNull { it.name == "baseline.prof" }
        val profm = files.firstOrNull { it.name == "baseline.profm" }
        if (prof == null || profm == null) {
            logger.warn("embedded ART profile: compiled baseline.prof/.profm not found, APK keeps only assets/dexopt")
            return
        }
        // profgen's extractor reads the two files from an APK-shaped zip and writes a .dm (zip with primary.prof).
        val src = File(temporaryDir, "profile-src.zip")
        ZipOutputStream(src.outputStream()).use { z ->
            for ((name, f) in listOf("assets/dexopt/baseline.prof" to prof, "assets/dexopt/baseline.profm" to profm)) {
                z.putNextEntry(ZipEntry(name)); f.inputStream().use { it.copyTo(z) }; z.closeEntry()
            }
        }
        val dm = ByteArrayOutputStream()
        extractProfileAsDm(
            src,
            ArtProfileSerializer.V0_1_5_S,
            ArtProfileSerializer.METADATA_0_0_2,
            dm
        )
        var written = 0L
        ZipInputStream(dm.toByteArray().inputStream()).use { zin ->
            while (true) {
                val e = zin.nextEntry ?: break
                if (e.name == "primary.prof") {
                    val dest = File(out, "art-profile/baseline.prof")
                    dest.parentFile.mkdirs()
                    dest.outputStream().use { zin.copyTo(it) }
                    written = dest.length()
                }
            }
        }
        if (written <= 0L) {
            File(out, "art-profile").deleteRecursively()
            logger.warn("embedded ART profile: profgen produced no primary.prof")
        } else {
            logger.lifecycle("embedded ART profile: assets/art-profile/baseline.prof ($written bytes)")
        }
    }
}

androidComponents {
    onVariants(selector().withBuildType("release")) { variant ->
        val cap = variant.name.replaceFirstChar { it.uppercase() }
        val embed = tasks.register<EmbeddedArtProfileTask>("embed${cap}ArtProfile") {
            dependsOn("compile${cap}ArtProfile")
            compiledProfileDirs.from(
                layout.buildDirectory.dir("intermediates/binary_art_profile/${variant.name}"),
                layout.buildDirectory.dir("intermediates/binary_art_profile_metadata/${variant.name}")
            )
        }
        variant.sources.assets?.addGeneratedSourceDirectory(embed, EmbeddedArtProfileTask::outputDir)
    }
}

tasks.withType<Test> {
    timeout.set(Duration.ofMinutes(20))
    maxHeapSize = "4g"
    jvmArgs("-Xss16m")
    testLogging {
        events("passed", "failed", "skipped")
    }
}


// Configure the Secrets Gradle Plugin to use .env and .env.example files
// to match the convention used in Web projects.
secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
  ignoreList.add("FIREBASE_APPCHECK_DEBUG_TOKEN")
}

googleServices { missingGoogleServicesStrategy = com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy.WARN }

// Room schema export location (required now that exportSchema = true in KonkoorDatabase;
// version is 1 and fallbackToDestructiveMigration() was removed, so no silent data loss)
ksp {
  arg("room.schemaLocation", "$projectDir/schemas")
}

// kspDebugKotlin and kspReleaseKotlin both read/write the same Room schema JSON in
// app/schemas; when Gradle runs them in parallel one can read a half-written file
// ("JsonDecodingException: Expected start of the object '{', but had 'EOF'").
// Serialize the KSP tasks so the schema file is never read mid-write.
tasks.matching { it.name == "kspReleaseKotlin" }.configureEach { mustRunAfter("kspDebugKotlin") }
tasks.matching { it.name == "kspDebugUnitTestKotlin" }.configureEach { mustRunAfter("kspDebugKotlin", "kspReleaseKotlin") }

dependencies {
  // Konkur planner (library module; bridge: com.example.planner.bridge)
  implementation(project(":planner"))
  implementation(platform(libs.androidx.compose.bom))
  // Baseline Profile: AOT-compiles hot startup/navigation paths on install (smoother first launch & scrolling)
  implementation("androidx.profileinstaller:profileinstaller:1.4.1")
  implementation(platform(libs.firebase.bom))
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  implementation(libs.firebase.ai)
  implementation(libs.firebase.firestore)
  implementation(libs.firebase.auth)
  implementation(libs.androidx.credentials)
  implementation(libs.androidx.credentials.play.services)
  implementation(libs.googleid)
  implementation(libs.firebase.appcheck.recaptcha)
  // v58.1: App Check for Firebase AI Logic — Play Integrity in release (src/release), the debug provider only in debug
  // builds (src/debug + debugImplementation), so a release build never contains or needs the debug provider.
  implementation(libs.firebase.appcheck.playintegrity)
  debugImplementation(libs.firebase.appcheck.debug)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  "ksp"(libs.androidx.room.compiler)
}

// Print test output in CI logs for prerequisite coverage reporting.
tasks.withType<Test>().configureEach {
  testLogging { showStandardStreams = true }
}
