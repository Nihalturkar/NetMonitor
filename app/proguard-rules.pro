# Room
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Hilt
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }

# Keep Hilt generated components
-keep class **_HiltModules* { *; }
-keep class **_HiltComponents* { *; }
-keep class **_Factory { *; }

# Room entities
-keep class com.netmonitor.data.local.entity.** { *; }

# Keep WorkManager workers
-keep class com.netmonitor.worker.** { *; }

# Kotlin Coroutines
-dontwarn kotlinx.coroutines.**
