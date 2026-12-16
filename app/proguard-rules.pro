# ProGuard 规则
-keepattributes *Annotation*, Signature
-keep class com.eligo.android.data.model.** { *; }
-dontwarn org.jetbrains.annotations.**
