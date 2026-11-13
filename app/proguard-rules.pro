# ProGuard rules for Jetpack Compose, Firebase, Room, and Coroutines
-dontobfuscate
-dontoptimize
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

-keepclassmembers class ** {
    @androidx.compose.runtime.Composable <methods>;
}

-dontwarn **
