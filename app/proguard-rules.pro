# Project-specific ProGuard rules.

# kotlinx.serialization: keep generated serializers and annotations used at runtime.
-keepattributes Signature, InnerClasses, EnclosingMethod
-keep class com.freehtml.app.data.model.RecentFile { *; }
-keep class com.freehtml.app.data.model.DocumentType { *; }
-keepclassmembers enum com.freehtml.app.data.model.DocumentType {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Compilar en el teléfono: R8 reduce y ofusca, pero sin las pasadas de
# optimización, que son lo que más tarda en Code on the Go.
-dontoptimize
