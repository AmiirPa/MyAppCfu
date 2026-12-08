# برنامه‌ریز کنکور انسانی — Build notes

## Project layout
```
settings.gradle.kts / build.gradle.kts / gradle.properties   Gradle 8.7 wrapper, AGP 8.5.2, Kotlin 1.9.24, Compose BOM 2024.06
engine/   pure Kotlin/JVM module: Jalali calendar, data loader, scheduling engine, rebalance diff, rule-based advisor (+ JUnit tests)
app/      Android app (Compose Material3, Room, DataStore, WorkManager, AlarmManager)
app/data/ bundled research data (overlaid at build time by ../data: books, exam, holidays, methodology, diagnostic, standards, exclusions, strategy)
tools/    research scripts (PDF page counting / books.json build & validation) + README
keystore/ release signing key
```

## Signing (release)
v8: without `keystore.properties` (a fresh checkout) `assembleRelease` still succeeds and produces an UNSIGNED
`app-release-unsigned.apk`; copy `keystore.properties.example` to `keystore.properties` and point it at your key to sign.
Machine-specific Gradle settings (custom aapt2 path, HTTP proxy) go in `~/.gradle/gradle.properties`, not in the project.
The release key is `keystore/konkur-release.jks` (alias `konkur`). Store/key passwords are read from
`keystore.properties` in the project root (keys `storeFile`, `storePassword`, `keyAlias`, `keyPassword`).
Keep both files private and backed up: losing them means future updates cannot be installed over this APK.
v2 is signed with the same key as v1, so it installs as an update and keeps v1 data (Room migration 1→2).

## Build
```
./gradlew :engine:test          # engine unit tests (Jalali, loader, planner, rebalance, advisor)
./gradlew assembleRelease       # -> app/build/outputs/apk/release/app-release.apk
```
Requirements: JDK 17, Android SDK platform 34 + build-tools 34 (`local.properties` → `sdk.dir=...`).

### Sandbox-specific settings (remove on a normal machine)
`gradle.properties` contains settings only needed in the aarch64 build sandbox:
`android.aapt2FromMavenOverride=...` (ARM aapt2) and `systemProp.http(s).proxyHost/Port=127.0.0.1:3128`
(local proxy started with `python3 /workspace/konkur/toolchain/localproxy.py &`). Delete these lines when building elsewhere.

## Data refresh
At build time the task `prepareKonkurAssets` copies `app/data/*.json` and then overlays any newer
`../data/*.json` (i.e. `/workspace/konkur/data`) into the APK assets (`assets/data/`). The loader tolerates
missing/null/mistyped fields; problems are listed in-app under «درباره».

## v2 (versionCode 2, versionName 2.0.0)
- App module rewritten: Compose Material 3 UI (home with live clock + start button, 5 plan views, Jalali calendar,
  stats with Canvas charts, quick/detailed logging with in-app keypad), themes (system/light/dark/AMOLED, 7 accents,
  font size, Vazirmatn or custom TTF/OTF), responsive (NavigationRail ≥600dp, two-column layouts ≥720dp).
- `data/EngineBridge.kt` is the single integration point with `:engine`.
- `data/Assessment.kt` parses `strategy.json → assessment` (questionnaire) and `institutes` (mock-exam dates, e.g. قلم‌چی).
- Room v2 (`schemas/.../2.json`), `MIGRATION_1_2` adds columns (notify, actualStart/End, read/test status, counts,
  credit map) and tables (`usage_days`); v1 rows are kept.
- Widgets: 10 `AppWidgetProvider`s in `widget/Widgets.kt`, drawn into bitmaps with Vazirmatn (RemoteViews can't use custom fonts).
- Launcher icon: adaptive icon with `mipmap-anydpi-v26` + `mipmap-night-anydpi-v26` (light/dark), `drawable-night`
  layers, `<monochrome>` for Android 13 themed icons; activity-aliases LauncherAuto/Light/Dark for a fixed choice.
  Regenerate all icon layers, the in-app logo paths and `../dist/logo-preview.png` with `python3 tools/logo.py`.

## v9 (versionCode 9, versionName 9.0.0)
- Tests: `./build_app.sh :app:testReleaseUnitTest --offline` (app, Robolectric; also writes the v9 screenshots to
  `../dist/v9-screens/`) and the engine suite (`kc.sh all`, same Kotlin 1.9.24 compiler as Gradle, or `./gradlew :engine:test`).
- Data: `prepareKonkurAssets` fails the build when any data file the app reads is missing or empty (list in
  `app/build.gradle.kts`, `konkurDataFiles`); the questionnaire lives in `strategy.json` (there is no questionnaire.json).
  `app/data/books.json` is kept byte-identical to `../data/books.json` (unit test `V9RowsTest.row35_dataCopy`).
- Network: `usesCleartextTraffic=false`; `res/xml/network_security_config.xml` allows plain http only to localhost,
  127.0.0.1, 10.0.2.2 and *.local / *.lan / *.home.arpa (local Ollama / LM Studio).
- Manifest: `BootReceiver` is `exported=false`.
- Release: `assembleRelease`, then `make_dist.sh v9`; verify with
  `JAVA_HOME=toolchain/jdk-17.0.21.1+2 toolchain/sdk/build-tools/34.0.0/apksigner verify --print-certs dist/konkur-planner-v9.apk`
  (signer SHA-256 72884bd1fe0b30b569da09715743c4ada3ce8f786552ab22f26592e7d23d7ed2). The source zip never contains the keystore.
