# ============================================================================
# R8 / ProGuard Configuration for Brrrum AI (OBDApp)
# Optimization, Code Shrinking, Resource Shrinking & Obfuscation
# ============================================================================

# ----------------------------------------------------------------------------
# General Optimization & Obfuscation Options
# ----------------------------------------------------------------------------
-optimizationpasses 5
-allowaccessmodification
-dontusemixedcaseclassnames
-dontskipnonpubliclibraryclasses
-verbose

# Preserve line numbers and source files for Crashlytics stack trace de-obfuscation
-keepattributes SourceFile,LineNumberTable,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations,RuntimeVisibleTypeAnnotations,AnnotationDefault,EnclosingMethod,InnerClasses,Signature,Exceptions
-renamesourcefileattribute SourceFile

# ----------------------------------------------------------------------------
# Kotlin & Coroutines
# ----------------------------------------------------------------------------
-keepclassmembers class * {
    @kotlin.jvm.Volatile <fields>;
}
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory { *; }
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler { *; }
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}
-dontwarn kotlinx.coroutines.**

# ----------------------------------------------------------------------------
# Kotlinx Serialization
# ----------------------------------------------------------------------------
-keepattributes *Annotation*,ElementValuePairs
-keep class **$$serializer { *; }
-keepclassmembers class * {
    *** Companion;
}
-keepnames class kotlinx.serialization.internal.** { *; }
-dontwarn kotlinx.serialization.**

# ----------------------------------------------------------------------------
# App Data Models, Entities & OBD Data Classes
# ----------------------------------------------------------------------------
-keep class com.matvappstudio.brrrum.domain.model.** { *; }
-keep class com.matvappstudio.brrrum.data.remote.** { *; }
-keep class com.matvappstudio.brrrum.data.local.** { *; }
-keep class com.matvappstudio.brrrum.obd.models.** { *; }
-keep class com.matvappstudio.brrrum.presentation.features.presale.orchestrator.** { *; }

# ----------------------------------------------------------------------------
# Room Database
# ----------------------------------------------------------------------------
-keep class * extends androidx.room.RoomDatabase
-keep class * extends androidx.room.Entity
-keepclassmembers class * {
    @androidx.room.* <fields>;
    @androidx.room.* <methods>;
}
-dontwarn androidx.room.paging.**

# ----------------------------------------------------------------------------
# Ktor Client & SLF4J
# ----------------------------------------------------------------------------
-keep class io.ktor.** { *; }
-dontwarn io.ktor.**
-dontwarn org.slf4j.**

# ----------------------------------------------------------------------------
# Jetpack Compose
# ----------------------------------------------------------------------------
-keep class androidx.compose.ui.platform.AndroidComposeView { *; }
-keepclassmembers class androidx.compose.foundation.lazy.layout.** { *; }
-dontwarn androidx.compose.**

# ----------------------------------------------------------------------------
# Firebase (Auth, Analytics, Firestore, Crashlytics, Functions, Remote Config)
# ----------------------------------------------------------------------------
-dontwarn com.google.firebase.**

# ----------------------------------------------------------------------------
# Google Play Services, AdMob & Play Billing
# ----------------------------------------------------------------------------
-dontwarn com.google.android.gms.**
-dontwarn com.android.billingclient.api.**

# ----------------------------------------------------------------------------
# Koin Dependency Injection
# ----------------------------------------------------------------------------
-keep class io.insert.koin.** { *; }
-keepclassmembers class * {
    @io.insert.koin.* *;
}

# ----------------------------------------------------------------------------
# Napier Logging
# ----------------------------------------------------------------------------
-keep class io.github.aakira.napier.** { *; }

# ----------------------------------------------------------------------------
# WebView & Chart JS Support
# ----------------------------------------------------------------------------
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
