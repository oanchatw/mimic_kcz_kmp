package com.kzc.mimic.pages.dialogs.customer_service

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kzc.mimic.repository.Repo
import com.kzc.mimic.widgets.CDialogFrame
import com.kzc.mimic.widgets.CDialogSize
import com.kzc.mimic.widgets.DialogManager
import com.kzc.mimic.widgets.iframe.IframeView
import org.koin.mp.KoinPlatform.getKoin

/** 對應 Flutter `CustomerServiceDialog` — 直接嵌入後台設定的客服 iframe URL。 */
fun showCustomerServiceDialog() {
    DialogManager.show { CustomerServiceContent() }
}

@Composable
private fun CustomerServiceContent() {
    val repo = remember { getKoin().get<Repo>() }
    val config by repo.publicConfig.collectAsState()
    val url = config.csUrl ?: "https://example.com/cs"
    CDialogFrame(title = "Customer Service", size = CDialogSize.lg) {
        Box(
            modifier = Modifier.fillMaxWidth().height(440.dp),
        ) {
            IframeView(url = url, modifier = Modifier.fillMaxWidth().height(440.dp))
        }
    }
}
