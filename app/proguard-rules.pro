# Shizuku jangan di-strip
-keep class rikka.shizuku.** { *; }
-keep class moe.shizuku.** { *; }
-dontwarn rikka.shizuku.**

# Aktivitas entrypoint
-keep class com.jarx.bananax.LoginActivity { *; }
-keep class com.jarx.bananax.MainActivity { *; }
-keep class com.jarx.bananax.GameSpaceActivity { *; }
-keep class com.jarx.bananax.SensitivityService { *; }
-keep class com.jarx.bananax.OverlayService { *; }

# Obfuscate nama class jadi satu huruf + repackage ke x
-repackageclasses 'x'
-allowaccessmodification
-optimizationpasses 5
-optimizations !code/simplification/arithmetic,!field/*,!class/merging/*

# Hilangkan log debug
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
}