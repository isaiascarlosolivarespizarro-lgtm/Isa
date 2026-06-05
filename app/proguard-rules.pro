# Add project specific ProGuard rules here.
-keepattributes Signature
-keepattributes *Annotation*

# Retrofit / Gson models
-keep class com.pasajero.app.data.remote.dto.** { *; }
-keep class com.pasajero.app.data.model.** { *; }

# Gson
-keep class com.google.gson.** { *; }
