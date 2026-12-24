# File: app/proguard-rules.pro
# Purpose: Holds R8/ProGuard keep rules for release builds.
# Called by: Android Gradle Plugin when isMinifyEnabled is true.
# What can break it: Stripping reflection-accessed Room or serialization classes later.
