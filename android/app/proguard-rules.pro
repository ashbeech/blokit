# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.

# Keep Grass app classes
-keep class com.thisisbullish.grass.** { *; }

# Keep accessibility service
-keep class * extends android.accessibilityservice.AccessibilityService

# Keep device admin receiver
-keep class * extends android.app.admin.DeviceAdminReceiver


