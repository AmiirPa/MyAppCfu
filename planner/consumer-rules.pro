# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class ir.konkur.**$$serializer { *; }
-keepclassmembers class ir.konkur.** { *** Companion; }
-keepclasseswithmembers class ir.konkur.** { kotlinx.serialization.KSerializer serializer(...); }
-keep class ir.konkur.engine.** { *; }
# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *

# ---- v5: kotlinx.serialization models (engine data models, Tip/TipFile, quotes, prefs, backups, plan_v5.json) ----
# keep every @Serializable class of the app and the engine with its members, generated $$serializer and Companion.serializer()
-keep @kotlinx.serialization.Serializable class ir.konkur.** { *; }
-keep class ir.konkur.**$$serializer { *; }
-keepclassmembers @kotlinx.serialization.Serializable class ir.konkur.** {
    *** Companion;
    *** INSTANCE;
    kotlinx.serialization.KSerializer serializer(...);
}
-if @kotlinx.serialization.Serializable class ir.konkur.**
-keepclassmembers class <1>$Companion { kotlinx.serialization.KSerializer serializer(...); }
-keep class ir.konkur.planner.data.Tip { *; }
-keep class ir.konkur.planner.data.TipFile { *; }
-keep class ir.konkur.planner.data.V5** { *; }
-keepattributes Signature, RuntimeVisibleAnnotations, AnnotationDefault, EnclosingMethod

# ---- integration (MyAppCfu) ----
# the host's PlannerHost implementation is created by reflection from the manifest meta-data «ir.konkur.planner.HOST»
-keep class * implements ir.konkur.planner.bridge.PlannerHost { public <init>(); }
-keep class ir.konkur.planner.PlannerInitProvider { *; }
-keep class ir.konkur.planner.PlannerFileProvider { *; }
