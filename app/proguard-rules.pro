# ProGuard rules for My Coffee Application

-keep class com.example.mycoffeeapplication.data.model.** { *; }
-keep class com.example.mycoffeeapplication.viewmodel.** { *; }

-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
-dontwarn com.google.api.client.**
-dontwarn org.joda.time.**
-keep class com.google.crypto.tink.** { *; }
-keep class androidx.security.crypto.** { *; }
