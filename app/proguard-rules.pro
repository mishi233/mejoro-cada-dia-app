# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

# Keep Room entities
-keep class com.mejorocadadia.data.db.entities.** { *; }

# Keep Glance widget
-keep class com.mejorocadadia.widget.** { *; }

# Keep enums
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.mejorocadadia.**$$serializer { *; }
-keepclassmembers class com.mejorocadadia.** {
    *** Companion;
}
-keepclasseswithmembers class com.mejorocadadia.** {
    kotlinx.serialization.KSerializer serializer(...);
}

