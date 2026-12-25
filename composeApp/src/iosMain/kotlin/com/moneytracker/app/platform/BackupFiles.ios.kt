package com.moneytracker.app.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.launch
import platform.Foundation.NSError
import platform.Foundation.NSString
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Foundation.stringWithContentsOfURL
import platform.Foundation.writeToURL
import platform.UIKit.UIApplication
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UIKit.UIViewController
import platform.UniformTypeIdentifiers.UTTypeJSON
import platform.darwin.NSObject

/** Keeps the delegate alive while the picker is showing — UIKit only holds it weakly. */
private class PickerDelegate(
    private val onPicked: (NSURL) -> Unit,
) : NSObject(), UIDocumentPickerDelegateProtocol {
    override fun documentPicker(controller: UIDocumentPickerViewController, didPickDocumentsAtURLs: List<*>) {
        (didPickDocumentsAtURLs.firstOrNull() as? NSURL)?.let(onPicked)
    }

    override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) = Unit
}

private fun topViewController(): UIViewController? {
    var controller = UIApplication.sharedApplication.keyWindow?.rootViewController
    while (controller?.presentedViewController != null) {
        controller = controller.presentedViewController
    }
    return controller
}

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
@Composable
actual fun rememberBackupFileLauncher(
    onExportResult: (Result<Unit>) -> Unit,
    onImportPicked: (Result<String>) -> Unit,
): BackupFileLauncher {
    val scope = rememberCoroutineScope()
    val currentOnExportResult = rememberUpdatedState(onExportResult)
    val currentOnImportPicked = rememberUpdatedState(onImportPicked)

    return remember {
        object : BackupFileLauncher {
            private var activeDelegate: PickerDelegate? = null

            private fun present(picker: UIDocumentPickerViewController, onPicked: (NSURL) -> Unit) {
                val delegate = PickerDelegate { url ->
                    activeDelegate = null
                    onPicked(url)
                }
                activeDelegate = delegate
                picker.delegate = delegate
                topViewController()?.presentViewController(picker, animated = true, completion = null)
            }

            override fun export(fileName: String, content: suspend () -> String) {
                scope.launch {
                    val tempUrl = try {
                        val json = content()
                        val url = NSURL.fileURLWithPath(NSTemporaryDirectory() + fileName)
                        val written = (json as NSString).writeToURL(url, atomically = true, encoding = NSUTF8StringEncoding, error = null)
                        check(written) { "Couldn't prepare the backup file" }
                        url
                    } catch (e: Exception) {
                        currentOnExportResult.value(Result.failure(e))
                        return@launch
                    }
                    // "Save to Files" sheet: the user picks the folder, iOS copies the file there.
                    val picker = UIDocumentPickerViewController(forExportingURLs = listOf(tempUrl), asCopy = true)
                    present(picker) { currentOnExportResult.value(Result.success(Unit)) }
                }
            }

            override fun pickForImport() {
                val picker = UIDocumentPickerViewController(forOpeningContentTypes = listOf(UTTypeJSON), asCopy = true)
                present(picker) { url ->
                    val text = NSString.stringWithContentsOfURL(url, encoding = NSUTF8StringEncoding, error = null)
                    currentOnImportPicked.value(
                        if (text != null) Result.success(text) else Result.failure(IllegalStateException("Couldn't read the selected file")),
                    )
                }
            }
        }
    }
}
