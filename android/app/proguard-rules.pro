# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses, Signature, Exceptions
-keepclassmembers @kotlinx.serialization.Serializable class ** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.arley.hub.**$$serializer { *; }
-keepclasseswithmembers class com.arley.hub.** {
    kotlinx.serialization.KSerializer serializer(...);
}
