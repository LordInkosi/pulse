# Keep data classes for serialization
-keepclassmembers class com.musicplayer.premium.core.domain.model.** { *; }
-keepclassmembers class com.musicplayer.premium.core.data.local.entity.** { *; }

# Keep Room entities
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *

# Keep Hilt generated classes
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }

# Keep Jaudiotagger
-keep class org.jaudiotagger.** { *; }

# Keep Media3
-dontwarn androidx.media3.**
-keep class androidx.media3.** { *; }

# Keep Coil
-dontwarn coil.**
-keep class coil.** { *; }

# Keep Kotlin serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
