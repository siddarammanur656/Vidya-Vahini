# ProGuard rules for Vidya-Vahini

# Enable aggressive optimization for low-end devices
-optimizationpasses 5
-allowaccessmodification
-dontusemixedcaseclassnames
-dontskipnonpubliclibraryclasses
-dontpreverify
-verbose

# Preserve Firebase classes
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-keep class com.google.firebase.database.FirebaseDatabase { *; }

# Preserve Models used by Firebase Realtime Database
-keepclassmembers class com.example.vidyavahini.models.** {
    public <init>();
    public <fields>;
    public <methods>;
}
-keep class com.example.vidyavahini.models.** { *; }

# AndroidX and Material Components
-keep class com.google.android.material.** { *; }
-keep class androidx.** { *; }

# Ignore warnings from third-party libraries we don't control
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**
-dontwarn androidx.**