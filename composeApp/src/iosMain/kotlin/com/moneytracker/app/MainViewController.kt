package com.moneytracker.app

import androidx.compose.ui.window.ComposeUIViewController
import androidx.room.Room
import com.moneytracker.app.data.db.AppDatabase
import com.moneytracker.app.data.db.DATABASE_FILE_NAME
import com.moneytracker.app.data.db.buildAppDatabase
import com.moneytracker.app.platform.KeychainSecureStore
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask
import platform.UIKit.UIViewController

/** Entry point called from Swift (ContentView.swift). */
fun MainViewController(): UIViewController {
    AppContainer.initialize(
        databaseFactory = {
            Room.databaseBuilder<AppDatabase>(name = documentsPath() + "/" + DATABASE_FILE_NAME).buildAppDatabase()
        },
        secureStoreFactory = { KeychainSecureStore() },
    )
    return ComposeUIViewController { App() }
}

@OptIn(ExperimentalForeignApi::class)
private fun documentsPath(): String {
    val url = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )
    return requireNotNull(url?.path) { "Documents directory unavailable" }
}
