-keep class com.jrx.injector.core.service.** { *; }
-keep class com.jrx.injector.core.IFileService { *; }
-keep class com.jrx.injector.core.IProcessService { *; }
-keep class com.jrx.injector.core.ISystemService { *; }
-keep class rikka.shizuku.** { *; }

-repackageclasses 'com.jrx.internal'
-allowaccessmodification
-optimizationpasses 5

-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
}