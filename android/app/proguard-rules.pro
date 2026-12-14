# Keep Firestore / Firebase POJOs with empty constructors
-keepclassmembers class com.shelfy.app.data.model.** {
    public <init>();
    public *;
}
-keep class com.shelfy.app.data.model.** { *; }
