# ProGuard / R8 rules for Horizon Map release builds

# Preserve Firestore data models and their fields / constructors
-keep class com.example.data.firebase.** { *; }
-keepclassmembers class com.example.data.firebase.** { *; }
-keep @androidx.annotation.Keep class * { *; }

# Preserve core domain models
-keep class com.example.data.** { *; }

# Preserve line numbers and source file names for crash reporting clarity
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Credentials / Play Services Auth
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# WorkManager Workers instantiated via reflection
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class com.example.notifications.** { *; }
-keep class com.example.core.** { *; }
-keep class com.example.billing.** { *; }

# Strip debug/verbose logs from R8 release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
