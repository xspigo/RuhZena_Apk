# ProGuard / R8 rules for RuhZena release builds

# Preserve Kotlin metadata, annotations, and serialization signatures
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations

# Keep RuhZena Android components, models, cloud DTOs, Room entities, and workers
-keep class com.example.MainActivity { *; }
-keep class com.example.ruhzena.RuhZenaApplication { *; }
-keep class com.example.ruhzena.media.RuhZenaPlaybackService { *; }
-keep class com.example.ruhzena.notifications.** { *; }
-keep class com.example.ruhzena.widgets.** { *; }
-keep class com.example.ruhzena.data.local.** { *; }
-keep class com.example.ruhzena.data.cloud.** { *; }
-keep class com.example.ruhzena.data.sync.** { *; }
-keep class com.example.ruhzena.data.islamic.** { *; }
-keep class com.example.ruhzena.ai.agent.** { *; }

# Keep Kotlinx Serialization generated serializers & @Serializable classes
-keep,includedescriptorclasses class com.example.ruhzena.**$$serializer { *; }
-keepclassmembers class com.example.ruhzena.** {
    *** Companion;
}
-keepclasseswithmembers class com.example.ruhzena.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}
-if @kotlinx.serialization.Serializable class **
-keep class <1>$$serializer { *; }

# Keep ONNX Runtime JNI classes & native method signatures intact
-keep class ai.onnxruntime.** { *; }
-dontwarn ai.onnxruntime.**

# Keep Firebase Firestore / Auth / AI / App Check & Credential Manager
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-dontwarn javax.annotation.**
-dontwarn org.codehaus.mojo.animal_sniffer.**
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn io.ktor.**
-dontwarn io.grpc.**
-dontwarn com.google.protobuf.**
