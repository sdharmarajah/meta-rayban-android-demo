package com.meta.wearable.dat.externalsampleapps.cameraaccess.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.meta.wearable.dat.externalsampleapps.cameraaccess.R

@Composable
fun UploadProgressDialog(
    isUploading: Boolean,
    progressText: String?,
    errorText: String?,
    onDismissError: () -> Unit,
    onDismissed: () -> Unit
) {
    if (!isUploading && errorText == null) return

    val isError = errorText != null

    AlertDialog(
        onDismissRequest = {
            // Only allow dismissal when an error is being shown.
            // While actively uploading, taps outside / back press should be ignored.
            if (isError) {
                onDismissError()
                onDismissed()
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = isError,
            dismissOnClickOutside = isError,
        ),
        title = {
            Text(
                text = stringResource(
                    if (isError) R.string.upload_dialog_title_failed
                    else R.string.upload_dialog_title_uploading
                )
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (isError) {
                    Text(text = errorText ?: "")
                } else {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Text(
                        text = progressText
                            ?: stringResource(R.string.upload_dialog_default_progress)
                    )
                }
            }
        },
        confirmButton = {
            if (isError) {
                TextButton(onClick = {
                    onDismissError()
                    onDismissed()
                }) {
                    Text(stringResource(R.string.upload_dialog_ok))
                }
            }
        }
    )
}
