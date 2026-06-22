# Retrofit
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.squareup.okhttp3.** { *; }
-keep interface com.squareup.okhttp3.** { *; }
-dontwarn com.squareup.okhttp3.**
-dontwarn okhttp3.**
-dontwarn okio.**
-keep class retrofit2.** { *; }
-keepclasseswithmembers class retrofit2.** { *; }
-dontwarn retrofit2.**

# Gson
-keepattributes EnclosingMethod
-keep class sun.misc.Unsafe { *; }
-keep class com.google.gson.stream.** { *; }
-keepattributes InnerClasses
-keep class **.Z { *; }
-keep class com.google.gson.** { *; }

# Models
-keep class com.pulmoscan.data.models.** { *; }

# Coroutines
-dontwarn kotlinx.coroutines.**

# Android X
-keep class androidx.** { *; }
-dontwarn androidx.**

# Compose
-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**
