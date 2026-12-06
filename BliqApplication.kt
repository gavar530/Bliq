package com.bliq.display

import android.app.Application
import com.bliq.display.data.BliqRepository
import com.bliq.display.data.db.BliqDatabase
import com.bliq.display.data.prefs.BliqPreferences

class BliqApplication : Application() {

    val database: BliqDatabase by lazy {
        BliqDatabase.getInstance(this)
    }

    val preferences: BliqPreferences by lazy {
        BliqPreferences(this)
    }

    val repository: BliqRepository by lazy {
        BliqRepository(
            historyDao = database.historyDao(),
            preferences = preferences
        )
    }
}
