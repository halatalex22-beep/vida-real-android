# Keep kotlinx.serialization classes
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.vidareal.game.model.**$$serializer { *; }
-keepclassmembers class com.vidareal.game.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.vidareal.game.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
