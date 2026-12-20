# Adapted from Ekjahan Android R8 rules for AGP 9 full mode
-keepattributes *Annotation*, InnerClasses, Signature, EnclosingMethod, RuntimeVisibleAnnotations

# Keep Room entities & DAOs safely
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class com.dailyplazaa.pos.core.database.entity.** { *; }

# Keep Firebase Crashlytics line numbers & source file names for readable stack traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Ignore optional Play / ML Kit warnings
-dontwarn com.google.mlkit.**
-dontwarn com.google.android.play.**
