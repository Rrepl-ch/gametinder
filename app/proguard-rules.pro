# GameTinder ProGuard / R8 rules
-keepattributes *Annotation*, Signature
-keepclassmembers class * {
    @kotlinx.serialization.Serializable *;
}
-keep,includedescriptorclasses class com.gametinder.app.data.remote.**$$serializer { *; }
-keepclassmembers class com.gametinder.app.data.remote.** {
    *** Companion;
}
-keep,includedescriptorclasses class com.gametinder.app.domain.model.**$$serializer { *; }
-keep,includedescriptorclasses class com.gametinder.app.core.updater.**$$serializer { *; }
