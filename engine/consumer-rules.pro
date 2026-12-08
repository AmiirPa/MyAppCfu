# Konkur engine: models are read with kotlinx.serialization (books.json, plan files) — keep them as-is
-keep class ir.konkur.engine.** { *; }
-keep,includedescriptorclasses class ir.konkur.engine.**$$serializer { *; }
-keepclassmembers class ir.konkur.engine.** { *** Companion; }
