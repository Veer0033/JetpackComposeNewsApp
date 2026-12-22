# R8 runs on release builds (isMinifyEnabled = true).

# Gson fills these classes by reflection from the NewsAPI JSON, so field names must survive.
-keepclassmembers class com.ays.newsapp.data.model.** { <fields>; }
-keep class com.ays.newsapp.data.model.** { <init>(...); }
-keepattributes Signature, *Annotation*

# Room entities and kotlinx.serialization models are covered by the libraries' own consumer rules.
