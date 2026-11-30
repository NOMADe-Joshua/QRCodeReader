# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile
# Keep line numbers so a crash report from a colleague is still readable.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ScanStatus is persisted by name (ScanStatus.valueOf / .name in ScanDbHelper).
-keepclassmembers enum com.example.labqrscanner.data.ScanStatus {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# ML Kit loads its barcode models and native bridge reflectively.
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.internal.mlkit_vision_barcode.** { *; }
-dontwarn com.google.mlkit.**
