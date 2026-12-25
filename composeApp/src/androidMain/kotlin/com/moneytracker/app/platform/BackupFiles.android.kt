package com.moneytracker.app.platform

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
actual fun rememberBackupFileLauncher(
    onExportResult: (Result<Unit>) -> Unit,
    onImportPicked: (Result<String>) -> Unit,
): BackupFileLauncher {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentOnExportResult = rememberUpdatedState(onExportResult)
    val currentOnImportPicked = rememberUpdatedState(onImportPicked)
    val pendingContent = remember { arrayOfNulls<suspend () -> String>(1) }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        val content = pendingContent[0]
        pendingContent[0] = null
        if (uri == null || content == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = runCatching {
                val json = content()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                        ?: error("Couldn't open the selected location")
                }
                Unit
            }
            currentOnExportResult.value(result)
        }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: error("Couldn't read the selected file")
                }
            }
            currentOnImportPicked.value(result)
        }
    }

    return remember(exportLauncher, importLauncher) {
        object : BackupFileLauncher {
            override fun export(fileName: String, content: suspend () -> String) {
                pendingContent[0] = content
                exportLauncher.launch(fileName)
            }

            override fun pickForImport() {
                importLauncher.launch(arrayOf("application/json"))
            }
        }
    }
}
