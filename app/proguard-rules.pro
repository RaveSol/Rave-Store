# Rave Store ProGuard/R8 rules.
#
# The app uses org.json (part of Android, not reflection based) and no
# reflection-driven serialization, so R8 mostly needs the rules that
# ship with the libraries. The keeps below cover the entry points
# Android instantiates by name and a few library internals.

# App entry points referenced from the manifest / by the system.
-keep class app.ravestore.MainActivity { *; }
-keep class app.ravestore.RaveStoreApplication { *; }
-keep class app.ravestore.DownloadService { *; }

# LocalizedException carries a string resource id; keep it intact so
# error messages keep working after obfuscation.
-keep class app.ravestore.LocalizedException { *; }

# Compose: keep the runtime's reflection-free entry points and any
# @Composable functions (they are called directly, this is a safety net
# for the compiler-generated restart groups).
-keep class androidx.compose.runtime.** { *; }
-dontwarn androidx.compose.**

# Coil image loading (service-loader based components).
-keep class coil.** { *; }
-dontwarn coil.**
-keep class okhttp3.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**

# Kotlin coroutines: keep volatile fields used by the dispatcher
# machinery and the Main dispatcher service loader entry.
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}
-keep class kotlinx.coroutines.android.AndroidDispatcherFactory { *; }
-dontwarn kotlinx.coroutines.**

# AndroidX core / activity result contracts are referenced by name in
# some paths; keep them.
-keep class androidx.activity.result.** { *; }
-keep class androidx.core.content.FileProvider { *; }
-dontwarn androidx.**

# Source file names / line numbers help crash reports stay readable.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ZXing QR decoding (Wi-Fi QR scanner): keep reader classes intact
# under R8 so minified builds decode exactly like debug builds.
-keep class com.google.zxing.** { *; }
-dontwarn com.google.zxing.**
