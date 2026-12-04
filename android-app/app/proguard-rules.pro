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

# Keep Room entities/DAOs and Media3/ExoPlayer
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keepclassmembers class * {
    @androidx.room.* <methods>;
}
-dontwarn androidx.media3.**
-dontwarn com.google.firebase.**
-dontwarn org.codehaus.mojo.annotations.**
