package com.moneytracker.app

import android.app.Application
import androidx.room.Room
import com.moneytracker.app.data.db.AppDatabase
import com.moneytracker.app.data.db.DATABASE_FILE_NAME
import com.moneytracker.app.data.db.buildAppDatabase
import com.moneytracker.app.platform.AndroidSecureStore

class MoneyTrackerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContainer.initialize(
            databaseFactory = {
                Room.databaseBuilder<AppDatabase>(
                    context = this,
                    name = getDatabasePath(DATABASE_FILE_NAME).absolutePath,
                ).buildAppDatabase()
            },
            secureStoreFactory = { AndroidSecureStore(this) },
        )
    }
}
