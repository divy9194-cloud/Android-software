# Keep kotlinx.serialization models.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class com.example.mylauncher.data.** {
    *** Companion;
}
-keepclasseswithmembers class com.example.mylauncher.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}
