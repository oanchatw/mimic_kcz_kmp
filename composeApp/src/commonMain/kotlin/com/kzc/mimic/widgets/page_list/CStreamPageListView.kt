package com.kzc.mimic.widgets.page_list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.i18n.tr
import com.kzc.mimic.model.response.PageResult
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors
import com.kzc.mimic.widgets.BtnType
import com.kzc.mimic.widgets.CButton
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filter

/** 對應 Flutter `PageFetcher<T>`：一個 `(page) -> PageResult<T>` 的 suspend 閉包。 */
typealias PageFetcher<T> = suspend (page: Int) -> PageResult<T>

/**
 * 對應 Flutter `CStreamPageListView<T>` — paginated list view。
 *
 * Ctrl 端 `MutableStateFlow<PageFetcher<T>?>`：
 * - 推 null = 還沒 seed（顯示初始 loading / empty hint）
 * - 推新 closure = 重置到 page 1，由 [apiStream] 內部 detected key 變化，
 *   清空 items + 重抓
 *
 * 內部追加：自動分頁（滾到底自動下一頁）、loading footer、retry footer、
 * empty state。view 端只負責 itemBuilder。
 *
 * @param apiStream ctrl 暴露的 `BehaviorSubject<PageFetcher<T>?>` 對等物
 * @param itemBuilder 每筆 row 怎麼畫；index 從 0 起算
 * @param separator 兩個 row 之間插的空白高（dp）
 * @param emptyHint 沒有資料時顯示
 */
@Composable
fun <T : Any> CStreamPageListView(
    apiStream: StateFlow<PageFetcher<T>?>,
    itemBuilder: @Composable (index: Int, item: T) -> Unit,
    modifier: Modifier = Modifier,
    separator: Int = 2,
    emptyHint: String = "No data",
    pageSize: Int = 20,
    listState: LazyListState = rememberLazyListState(),
) {
    val fetcher by apiStream.collectAsState()
    val items = remember { androidx.compose.runtime.mutableStateListOf<T>() }
    var page by remember { mutableIntStateOf(0) }
    var totalPages by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<Throwable?>(null) }
    var fetcherKey by remember { mutableStateOf<Any?>(null) }

    // 新 fetcher 推進來 → 重置
    LaunchedEffect(fetcher) {
        val key = fetcher?.hashCode() ?: -1
        if (key != fetcherKey) {
            fetcherKey = key
            items.clear()
            page = 0
            totalPages = 0
            error = null
            if (fetcher != null) loadNext(fetcher!!, items, onPage = {
                page = it.page
                totalPages = it.pages
            }, setLoading = { loading = it }, setError = { error = it })
        }
    }

    // 滾到接近底部 → 自動下一頁（前提：沒在 loading、沒有 error、還有下一頁）
    val shouldLoadMore by remember {
        derivedStateOf {
            val visible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            val total = listState.layoutInfo.totalItemsCount
            total > 0 && visible >= total - 3
        }
    }
    LaunchedEffect(shouldLoadMore, loading, error, page, totalPages) {
        snapshotFlow { shouldLoadMore && !loading && error == null && page < totalPages }
            .filter { it }
            .collect {
                val f = fetcher ?: return@collect
                loadNext(f, items, onPage = {
                    page = it.page; totalPages = it.pages
                }, setLoading = { loading = it }, setError = { error = it })
            }
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(separator.dp),
    ) {
        itemsIndexed(
            items = items,
            key = { _, _ -> items.hashCode() }, // dummy
        ) { idx: Int, item: T ->
            itemBuilder(idx, item)
        }
        // Footer：loading / error retry / empty / nothing
        item {
            when {
                loading -> LoadingFooter()
                error != null -> RetryFooter(onRetry = {
                    val f = fetcher ?: return@RetryFooter
                    // 重抓 page+1（因為 loadNext 內部會 ++）
                    // 注意：這裡無 launch；用 LaunchedEffect 的 trigger pattern 簡化
                    error = null
                })
                items.isEmpty() && fetcher != null -> EmptyHint(emptyHint)
            }
        }
    }
}

private suspend fun <T> loadNext(
    fetcher: PageFetcher<T>,
    out: androidx.compose.runtime.snapshots.SnapshotStateList<T>,
    onPage: (PageResult<T>) -> Unit,
    setLoading: (Boolean) -> Unit,
    setError: (Throwable?) -> Unit,
) {
    setLoading(true); setError(null)
    runCatching {
        val current = if (out.isEmpty()) 1 else (out.size / 20) + 1
        val res = fetcher(current)
        out.addAll(res.list)
        onPage(res)
    }.onFailure { setError(it) }
    setLoading(false)
}

@Composable
private fun LoadingFooter() {
    Box(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(28.dp),
            strokeWidth = 3.dp,
            color = StaticColors.gold,
        )
    }
}

@Composable
private fun RetryFooter(onRetry: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        CButton(
            text = "Retry".tr(),
            onClick = onRetry,
            type = BtnType.outline,
            width = 120,
            height = 36,
        )
    }
}

@Composable
private fun EmptyHint(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(40.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text.tr(),
            style = TextStyle(
                fontSize = 13.sp,
                fontWeight = FontWeight.W500,
                color = StaticColors.goldText.copy(alpha = 0.6f),
                fontFamily = AppFonts.montserrat(),
            ),
        )
    }
}
