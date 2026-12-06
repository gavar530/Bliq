# Bliq ProGuard / R8 Rules
# Ensures release builds with minification never strip Room entities, DAOs, or enums.

-keep class com.bliq.display.data.db.** { *; }
-keep class com.bliq.display.model.** { *; }
-keepclassmembers enum com.bliq.display.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Room & SQLite safety
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**
