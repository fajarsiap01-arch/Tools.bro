-keep class com.jrx.injector.core.service.** { *; }
-keep class com.jrx.injector.core.IFileService { *; }
-keep class com.jrx.injector.core.IProcessService { *; }
-keep class com.jrx.injector.core.ISystemService { *; }
-keep class rikka.shizuku.** { *; }

# Rename internal classes so package list isn't obvious
-repackageclasses 'com.jrx.internal'
-allowaccessmodification
-optimizationpasses 5

# Strip debug info
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
}