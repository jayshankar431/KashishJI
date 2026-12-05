# Keep WebView @JavascriptInterface bridge intact under R8
-keepattributes JavascriptInterface,Annotation,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class com.kashish.world.AndroidAppInterface {
    @android.webkit.JavascriptInterface <methods>;
}
-keep class com.kashish.world.AndroidAppInterface { *; }

# Keep Android entrypoints, Services, Receivers, and native data models
-keep class com.kashish.world.MainActivity { *; }
-keep class com.kashish.world.KeepAliveWebView { *; }
-keep class com.kashish.world.FirestoreOverlayBackgroundService { *; }
-keep class com.kashish.world.KashishFirebaseMessagingService { *; }
-keep class com.kashish.world.UrgentOverlayWindowService { *; }
-keep class com.kashish.world.UrgentOverlayFallbackActivity { *; }
-keep class com.kashish.world.PermissionSetupActivity { *; }
-keep class com.kashish.world.BootCompletedReceiver { *; }
-keep class com.kashish.world.NotificationActionReceiver { *; }

# Keep Room entities, DAOs, and database
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }
-keepclassmembers class * {
    @androidx.room.* <methods>;
}

# Keep Firebase classes (Auth, Firestore, FCM, Messaging) used via reflection
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }

# Keep Coil, Media3/ExoPlayer, and Compose runtime classes
-keep class coil.** { *; }
-keep class androidx.media3.** { *; }
-keep class androidx.compose.** { *; }
-keep class androidx.lifecycle.** { *; }

# Keep Kotlin coroutines and serialization
-keep class kotlinx.coroutines.** { *; }
-keep class kotlinx.serialization.** { *; }

# Ignore missing classes referenced by libraries (required for R8 build to succeed)
-dontwarn androidx.media3.**
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**
-dontwarn org.codehaus.mojo.annotations.**
-dontwarn kotlinx.serialization.**

# Prevent optimization/obfuscation of release build even if minifyEnabled=false
-dontobfuscate
-dontoptimize
-dontshrink
