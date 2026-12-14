# ProGuard rules for Jetpack Compose, Firebase, Room, and Coroutines
# crash-jank-fix: shrinking + R8 optimisation stay ON, but class/method NAMES are no longer obfuscated
# (and classes are no longer repackaged). Reasons:
#  1) the in-app «گزارش آخرین خطا» (Settings) shows a stack trace a person can read without adb or a
#     mapping file — an obfuscated `a.b.c(Unknown Source)` trace was undiagnosable on users' phones;
#  2) nothing reached by reflection/name (Firestore DTOs, enum valueOf, saved route strings) can break
#     only in release builds because of renaming;
#  3) baseline-prof.txt rules (com/example/ui/calm/** …) keep matching the real class names.
# Dex size cost is small; R8 still removes unused code and inlines.
-dontobfuscate
-allowaccessmodification
-keepattributes SourceFile,LineNumberTable
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod

# Keep data models, Firestore DTOs, and Room entities for reflection & serialization
-keep class com.example.data.firebase.** { *; }
-keep class com.example.data.local.** { *; }
-keepclassmembers class com.example.data.** { *; }

-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

-keep class androidx.credentials.** { *; }
-dontwarn androidx.credentials.**

# hanofer-mode (APK/dex size for 2 GB phones): kotlinx-coroutines ships its own consumer R8 rules (MainDispatcherFactory /
# ServiceLoader); the blanket keep only stopped R8 from removing unused coroutine code.
-dontwarn kotlinx.coroutines.**

-keep class kotlinx.serialization.** { *; }
-dontwarn kotlinx.serialization.**

-keep class androidx.room.** { *; }
-dontwarn androidx.room.**

# perf (ui-beauty-performance): the old rule kept EVERY @Composable method of every library
# (`class **`), which stopped R8 from inlining/removing Compose code. Compose does not look up
# composables by reflection, so R8 may now optimise them like any other code.

-dontwarn **

# ViewModel created through a factory with KonkoorViewModel::class.java
-keep class com.example.ui.KonkoorViewModel { <init>(...); }
# Room generated implementations are looked up by name (<Db>_Impl)
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep class **_Impl { *; }
# Firestore needs no-arg constructors + property names of DTOs
-keepclassmembers class com.example.data.firebase.** { <init>(); *; }
# Enum names are persisted in SharedPreferences and backstack strings (valueOf/entries)
-keepclassmembers enum com.example.** { public static **[] values(); public static ** valueOf(java.lang.String); **[] $VALUES; public *; }
