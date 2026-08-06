# Keep Room Entities, DAOs and Database
-keep class com.example.data.** { *; }
-keepclassmembers class * extends androidx.room.RoomDatabase { *; }
-dontwarn androidx.room.paging.**

# Keep Moshi JSON Codegen & Models
-keepclassmembers class * {
    @com.squareup.moshi.* <fields>;
    @com.squareup.moshi.* <methods>;
}

# Keep Jetpack Compose
-keepclassmembers class * extends androidx.compose.ui.node.Owner { *; }

# Line numbers for crash report debugging
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
