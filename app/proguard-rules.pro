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

-keep class kotlinx.coroutines.** { *; }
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

# v70: R8 re-enabled for release (smoothness). Extra safety keeps:
-keepclassmembers enum ir.konkur.** { public static **[] values(); public static ** valueOf(java.lang.String); **[] $VALUES; public *; }
-keep class ir.konkur.planner.data.** { *; }
-keep class ir.konkur.planner.db.** { *; }
-keepclassmembers class * implements android.os.Parcelable { public static final ** CREATOR; }
-keep class * extends androidx.work.ListenableWorker { <init>(...); }
-keep class * extends android.content.BroadcastReceiver { <init>(...); }
# kotlinx.serialization models of the planner/engine modules (serializers looked up through Companion)
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault
-keepclassmembers class ir.konkur.** { *** Companion; }
-keepclasseswithmembers class ir.konkur.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class ir.konkur.**$$serializer { *; }
-keepclassmembers @kotlinx.serialization.Serializable class ir.konkur.** { <fields>; <init>(...); }
-keepclassmembers class com.example.** { *** Companion; }
-keepclasseswithmembers class com.example.** { kotlinx.serialization.KSerializer serializer(...); }
# Planner host is instantiated by name from manifest meta-data (PlannerSync.host → Class.forName)
-keep class com.example.planner.bridge.MainAppPlannerHost { <init>(); *; }
-keep class * implements ir.konkur.planner.bridge.PlannerHost { <init>(); }
