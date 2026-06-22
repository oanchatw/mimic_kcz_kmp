package com.kzc.mimic.pages.dialogs.download

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kzc.mimic.widgets.CDialogFrame
import com.kzc.mimic.widgets.CDialogSize
import com.kzc.mimic.widgets.DialogManager
import com.kzc.mimic.widgets.iframe.IframeView

/** 對應 Flutter `DownloadDialog`。 */
fun showDownloadDialog(url: String = "https://example.com/download") {
    DialogManager.show {
        CDialogFrame(title = "Download", size = CDialogSize.lg) {
            Box(modifier = Modifier.fillMaxWidth().height(440.dp)) {
                IframeView(url = url, modifier = Modifier.fillMaxWidth().height(440.dp))
            }
        }
    }
}
