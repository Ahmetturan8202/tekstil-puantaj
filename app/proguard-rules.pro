# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

# Preserve stack trace line numbers for crash diagnostics
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*

# App Keep Annotations & Data Models
-keep @androidx.annotation.Keep class * { *; }
-keep class com.example.data.model.** { *; }

# Apache POI & OOXML (Excel .xlsx generation)
-keep class org.apache.poi.** { *; }
-dontwarn org.apache.**
-dontwarn org.openxmlformats.**
-dontwarn com.microsoft.**
-dontwarn javax.xml.**
-dontwarn org.etsi.**
-dontwarn org.w3.**
-dontwarn aQute.**
-dontwarn org.osgi.**
-dontwarn net.sf.saxon.**
-dontwarn java.awt.**
-dontwarn javax.imageio.**
-dontwarn com.sun.**
-dontwarn org.bouncycastle.**
-dontwarn com.zaxxer.**

# Room Database
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }
-dontwarn androidx.room.paging.**

# Moshi & Retrofit / OkHttp
-keepclasseswithmembers class * {
    @com.squareup.moshi.* <fields>;
    @com.squareup.moshi.* <methods>;
}
-keep @com.squareup.moshi.JsonClass class * { *; }
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**

# Firebase / Firestore / Auth / Messaging / AppCheck
-keepattributes Exceptions
-keep class com.google.firebase.** { *; }
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
}
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# Google Play Billing
-keep class com.android.billingclient.** { *; }
-dontwarn com.android.billingclient.**

# WorkManager
-keep class * extends androidx.work.CoroutineWorker {
    public <init>(...);
}
-keep class * extends androidx.work.Worker {
    public <init>(...);
}
