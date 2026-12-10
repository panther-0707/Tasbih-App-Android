# Add project specific ProGuard rules here.
-keepattributes Signature
-keepattributes *Annotation*

# Gson (data is serialised with reflection, so R8 must not rename/strip these)
-keep class com.tasbih.counter.data.** { *; }
-keepclassmembers class com.tasbih.counter.data.** { *; }
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
