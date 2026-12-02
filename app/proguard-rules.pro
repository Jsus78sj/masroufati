# Keep Room annotations, Hilt generated classes, and Kotlinx Serialization metadata
-keepattributes *Annotation*, InnerClasses, Signature
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keep class com.masroufati.navigation.** { *; }
-keepclassmembers class * extends androidx.room.RoomDatabase {
    <init>(...);
}
