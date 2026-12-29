# R8 rules of the release build. The libraries bring their own.

# Gson fills these by field name: the JSON of the API and the saved session.
-keep class com.example.goodphone.data.model.** { <init>(...); <fields>; }
-keep class com.example.goodphone.data.api.ApiErrorParser$* { <init>(...); <fields>; }

# Readable line numbers in crash reports, together with the mapping.txt of the build.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
