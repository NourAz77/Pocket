package com.moneytracker.app.platform

import androidx.compose.runtime.Composable

/** Lets the user save a backup file somewhere of their choosing, or pick one to restore. */
interface BackupFileLauncher {
    /** Asks where to save [fileName], then writes the text [content] produces. */
    fun export(fileName: String, content: suspend () -> String)

    /** Asks the user to pick a backup file; its text is delivered to `onImportPicked`. */
    fun pickForImport()
}

/**
 * Must be called unconditionally at the top of a screen's composition: on Android it registers
 * Activity Result launchers, which have to exist before the Activity reaches STARTED.
 */
@Composable
expect fun rememberBackupFileLauncher(
    onExportResult: (Result<Unit>) -> Unit,
    onImportPicked: (Result<String>) -> Unit,
): BackupFileLauncher
