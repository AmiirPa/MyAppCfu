import java.time.Duration

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.devtools.ksp)
    alias(libs.plugins.secrets)
    alias(libs.plugins.google.services)
}

composeCompiler {
  // v70 smoothness: read-only curriculum models count as stable (see compose_stability.conf)
  stabilityConfigurationFiles.add(project.layout.projectDirectory.file("compose_stability.conf"))
}

android {
    namespace = "com.example"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.aistudio.konkoorensani.fhkzqp"
        minSdk = 24
        targetSdk = 36
        versionCode = 785
        versionName = "78.5"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // CI build number: every CI build gets a higher versionCode and a visible build tag,
    // kept outside defaultConfig so simple Gradle parsers always read the literal values above.
    System.getenv("BUILD_NUMBER")?.toIntOrNull()?.let { build ->
        defaultConfig.versionCode = 785000 + build
        defaultConfig.versionName = "78.5-b$build"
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
      // v70 smoothness: R8 (minify + resource shrinking) ON like Moalem28 — an un-optimised release build of a Compose
      // app runs Compose unoptimised and janks badly. Not debuggable (release default); ProfileInstaller + baseline-prof.txt.
      isMinifyEnabled = true
      isShrinkResources = true
      isDebuggable = false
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
  // CI job "lint" (build-apk.yml) runs lintDebug: only these checks run, and any hit fails the build.
  // They catch crashes on the API 24-27 phones (Android 8.1 Hanofer): calls to newer APIs without a version
  // check, PendingIntents without FLAG_IMMUTABLE/MUTABLE, wrong int constants. assembleRelease never runs lint.
  lint {
    checkOnly += setOf("NewApi", "UnspecifiedImmutableFlag", "WrongConstant")
    error += setOf("NewApi", "UnspecifiedImmutableFlag", "WrongConstant")
    abortOnError = true
    checkReleaseBuilds = false
    checkDependencies = false
    ignoreTestSources = true
    htmlReport = true
    xmlReport = true
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
    // minSdk is 24 but SmartRoadmapPlannerEngine (and its screen) use java.time (LocalDate, ChronoUnit),
    // which Android only ships from API 26: on Android 7.0/7.1 opening the smart planner crashed with
    // NoClassDefFoundError (lint NewApi). Core library desugaring backports java.time for API 24/25.
    isCoreLibraryDesugaringEnabled = true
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

tasks.withType<Test> {
    // v78: 40 → 55 min (CI run 53016664151: 742 tests on the 2-core runner hit 40 min; 20 of them were four AppNotIdle
    // hangs, now fixed in M28Bind). The build-apk job allows 80 min for tests + release build.
    timeout.set(Duration.ofMinutes((project.findProperty("testTimeoutMin") as String?)?.toLong() ?: 55L))
    // -PtestHeap=2g on small machines (sandbox: tools/screens.sh); CI keeps 4g.
    maxHeapSize = (project.findProperty("testHeap") as String?) ?: "4g"
    jvmArgs("-Xss16m")
    // v72: sandbox runs can pass -PtestForks=1 -PtestForkEvery=150 (the v71 full run lost its Gradle daemon to memory).
    maxParallelForks = (project.findProperty("testForks") as String?)?.toInt() ?: 1
    (project.findProperty("testForkEvery") as String?)?.toLong()?.let { setForkEvery(it) }
    // tools/screens.sh: ScreenHarness writes its PNGs here; a local Maven dir for Robolectric's android-all jar.
    (project.findProperty("screensDir") as String?)?.let { systemProperty("screensDir", it) }
    // v78: CI run 53042591154 hit the 55-min limit; the Robolectric screenshot classes (*ShotsTest) are slow and
    // only produce PNGs for local review, so the default run skips them. Local shot runs pass -PscreensDir or -PincludeShots.
    if (project.findProperty("screensDir") == null && project.findProperty("includeShots") == null) {
        filter { excludeTestsMatching("*ShotsTest"); isFailOnNoMatchingTests = false }
    }
    (project.findProperty("robolectricM2") as String?)?.let { systemProperty("maven.repo.local", it) }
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
  coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")
  // Konkur planner (library module; bridge: com.example.planner.bridge)
  implementation(project(":planner"))
  implementation(libs.androidx.work.runtime.ktx)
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
  // -ProbolectricVersion=4.18.1 (tools/screens.sh): the native-graphics runtime of 4.16 has no Linux aarch64 build
  testImplementation((project.findProperty("robolectricVersion") as String?)?.let { "org.robolectric:robolectric:$it" } ?: libs.robolectric.get())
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
