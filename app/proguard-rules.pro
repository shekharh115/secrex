# Keep Secrex Android components
-keep class com.example.secrexapplication.MainActivity { *; }
-keep class com.example.secrexapplication.SecrexKeepAliveService { *; }
-keep class com.example.secrexapplication.SecrexMessagingService { *; }

# Keep OkHttp, Firebase, Biometrics & QR classes
-dontwarn okhttp3.**
-dontwarn okio.**
-keep class com.google.firebase.messaging.** { *; }
-keep class androidx.biometric.** { *; }
-keep class com.google.zxing.** { *; }