# Gson odczytuje nazwy i typy pól przy mapowaniu odpowiedzi obu API.
-keepattributes Signature,RuntimeVisibleAnnotations,AnnotationDefault
-keep interface com.example.f1project.data.remote.ApiDto
-keep @interface com.example.f1project.data.remote.RequiredField
-keep class * implements com.example.f1project.data.remote.ApiDto { <fields>; }
