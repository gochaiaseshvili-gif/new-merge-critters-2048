# Keep Capacitor & AndroidAds JavascriptInterface methods under R8
-keepattributes JavascriptInterface
-keepclassmembers class com.iasegstudio.mergecritters2048.MainActivity$AndroidAdsBridge {
    @android.webkit.JavascriptInterface <methods>;
}
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
