# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class com.io.github.com.ralvanos.mydose.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-if @kotlinx.serialization.Serializable class com.io.github.com.ralvanos.mydose.data.**
-keepclassmembers class com.io.github.com.ralvanos.mydose.data.** {
    *** Companion;
}
-keep,includedescriptorclasses class com.io.github.com.ralvanos.mydose.data.**$$serializer { *; }
