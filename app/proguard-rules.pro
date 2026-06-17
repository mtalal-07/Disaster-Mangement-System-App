# Add project specific ProGuard rules here.
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes EnclosingMethod
-keepattributes InnerClasses

# Retrofit
-keepattributes Signature
-keepattributes Exceptions
-keep class com.dms.app.models.** { *; }
-keep class com.google.gson.** { *; }
