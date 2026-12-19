# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses, Signature, Exceptions
-keepclassmembers @kotlinx.serialization.Serializable class com.chronoweather.app.** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}
-keep class com.chronoweather.app.data.remote.** { *; }

# Retrofit
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-keep interface com.chronoweather.app.data.remote.OpenMeteoApi { *; }
-dontwarn okhttp3.**
-dontwarn okio.**

# Instantiated by reflection; R8 strips their no-arg constructors otherwise, which breaks
# every one-time WorkManager job (including Glance widget updates) and the widget refresh tap.
-keepclassmembers class * extends androidx.work.InputMerger { <init>(); }
-keepclassmembers class * implements androidx.glance.appwidget.action.ActionCallback { <init>(); }
