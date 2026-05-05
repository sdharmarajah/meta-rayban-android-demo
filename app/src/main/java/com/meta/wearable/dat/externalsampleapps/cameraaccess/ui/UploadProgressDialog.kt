package com.meta.wearable.dat.externalsampleapps.cameraaccess.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun UploadProgressDialog(
    isUploading: Boolean,
    progressText: String?,
    errorText: String?,
    onDismissError: () -> Unit,
    onDismissed: () -> Unit
) {
    if (!isUploading && errorText == null) return

    AlertDialog(
        onDismissRequest = {
            if (errorText != null) {
                onDismissError()
            }
            onDismissed()
        },
        title = {
            Text(
                text = when {
                    errorText != null -> "Upload Failed"
                    else -> "Uploading Image"
                }
            )
        },
        text = {
            Column {
                if (errorText != null) {
                    Text(text = errorText)
                } else {
                    Text(text = progressText ?: "Please wait...")
                }
            }
        },
        confirmButton = {
            if (errorText != null) {
                TextButton(onClick = {
                    onDismissError()
                    onDismissed()
                }) {
                    Text("OK")
                }
            }
        }
    )
}