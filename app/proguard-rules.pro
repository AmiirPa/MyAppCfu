# ProGuard / R8 rules for Jetpack Compose, Firebase, WorkManager, Credentials, and Coroutines
-keepattributes SourceFile,LineNumberTable,*Annotation*,Signature,InnerClasses,EnclosingMethod

# Keep Entry Activity & Curriculum Models
-keep class com.example.MainActivity { *; }
-keep class com.example.data.curriculum.** { *; }
-keep class com.example.reminder.** { *; }
-keep class com.example.backup.** { *; }
-keep class com.example.update.** { *; }

# Keep Firebase POJO models & core SDKs
-keepclassmembers class com.example.data.firebase.** { *; }
-keep class com.example.data.firebase.** { *; }
-keep class com.google.firebase.** { *; }
-keepclassmembers class com.google.firebase.** { *; }
-keep interface com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# Keep WorkManager & AndroidX Startup Initializers
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class androidx.work.** { *; }
-keep class androidx.startup.** { *; }
-dontwarn androidx.work.**

# Google Sign-In / Credential Manager
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn androidx.credentials.**

# Compose Runtime, Coroutines ServiceLoader & Serialization
-keepclassmembers class ** {
    @androidx.compose.runtime.Composable <methods>;
}
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** { *; }
-keep class kotlinx.serialization.** { *; }
-dontwarn kotlinx.serialization.**
-dontwarn kotlinx.coroutines.**

# Safe third-party optional warnings
-dontwarn org.jetbrains.annotations.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
