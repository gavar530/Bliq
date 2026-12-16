# Bliq ProGuard / R8 Rules
# Ensures release builds with minification never strip Room entities, DAOs, enums, crypto, or AI classes.

-keep class com.bliq.display.data.db.** { *; }
-keep class com.bliq.display.model.** { *; }
-keep class com.bliq.display.security.** { *; }
-keep class com.bliq.display.ai.** { *; }
-keepclassmembers enum com.bliq.display.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Room & SQLite safety
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**
