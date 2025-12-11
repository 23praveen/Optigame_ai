# Baseline rules to keep essential generated classes.
-keep class com.example.bootstrap.** { *; }
-keep class dagger.hilt.internal.generated.** { *; }
-keep class androidx.work.impl.Workers$* { *; }
-keep class androidx.hilt.work.HiltWorkerFactory { *; }
-dontwarn org.jetbrains.annotations.**
-dontwarn javax.annotation.**
-dontwarn sun.misc.**
