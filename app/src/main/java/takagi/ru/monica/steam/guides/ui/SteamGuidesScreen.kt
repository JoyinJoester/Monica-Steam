package takagi.ru.monica.steam.guides.ui

import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassScaffold as Scaffold
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassTopAppBar as TopAppBar
import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassModalBottomSheet as ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import takagi.ru.monica.R
import takagi.ru.monica.steam.foundation.translation.SteamTranslateToggleButton
import takagi.ru.monica.steam.foundation.translation.rememberSteamTranslateText
import takagi.ru.monica.steam.foundation.ui.SteamEmptyState
import takagi.ru.monica.steam.foundation.ui.SteamExpressiveActionRow
import takagi.ru.monica.steam.foundation.ui.SteamExpressiveContainedLoadingIndicator
import takagi.ru.monica.steam.foundation.ui.SteamExpressiveInlineBanner
import takagi.ru.monica.steam.foundation.ui.SteamExpressiveLoadingIndicator
import takagi.ru.monica.steam.foundation.ui.SteamExpressivePullToRefresh
import takagi.ru.monica.steam.foundation.ui.SteamExpressiveShapeBadge
import takagi.ru.monica.steam.foundation.ui.SteamListFilterRow
import takagi.ru.monica.steam.foundation.ui.SteamListSearchField
import takagi.ru.monica.steam.foundation.ui.SteamRefreshActionIcon
import takagi.ru.monica.steam.foundation.ui.loadSteamRemoteImage
import takagi.ru.monica.steam.guides.data.SteamGuidesService
import takagi.ru.monica.steam.guides.domain.SteamGuideDetail
import takagi.ru.monica.steam.guides.domain.SteamGuideSection
import takagi.ru.monica.steam.guides.domain.SteamGuideSummary
import takagi.ru.monica.steam.guides.domain.SteamGuidesSort
import takagi.ru.monica.steam.navigation.ui.LocalSteamDockContentClearance
import takagi.ru.monica.steam.store.ui.SteamGameSectionHeader
import takagi.ru.monica.steam.store.ui.gallery.SteamStoreScreenshotViewer

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SteamGuidesScreen(
    appId: Int,
    gameName: String,
    onBack: () -> Unit,
    onOpenOfficial: (String) -> Unit,
    modifier: Modifier = Modifier,
    gameHeader: SteamGameSectionHeader? = null,
    service: SteamGuidesService = remember { SteamGuidesService() }
) {
    val scope = rememberCoroutineScope()
    val dockClearance = LocalSteamDockContentClearance.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val fontScale = LocalDensity.current.fontScale
    val useTwoColumnCards = screenWidthDp >= 840 && fontScale < 1.3f

    var sort by rememberSaveable(appId) { mutableStateOf(SteamGuidesSort.TOP_RATED) }
    var searchInput by rememberSaveable(appId) { mutableStateOf("") }
    var appliedSearch by rememberSaveable(appId) { mutableStateOf("") }
    var items by remember(appId, sort, appliedSearch) { mutableStateOf<List<SteamGuideSummary>>(emptyList()) }
    var currentPage by remember(appId, sort, appliedSearch) { mutableIntStateOf(1) }
    var hasMore by remember(appId, sort, appliedSearch) { mutableStateOf(false) }
    var loading by remember(appId, sort, appliedSearch) { mutableStateOf(true) }
    var loadingMore by remember(appId, sort, appliedSearch) { mutableStateOf(false) }
    var errorMessage by remember(appId, sort, appliedSearch) { mutableStateOf<String?>(null) }
    var reloadNonce by remember { mutableIntStateOf(0) }
    var queryGeneration by remember { mutableIntStateOf(0) }
    var loadMoreJob by remember { mutableStateOf<Job?>(null) }
    var selectedGuide by remember(appId) { mutableStateOf<SteamGuideSummary?>(null) }
    var readerBackProgress by remember { mutableFloatStateOf(0f) }
    var readerBackEdge by remember { mutableIntStateOf(BackEventCompat.EDGE_LEFT) }

    LaunchedEffect(appId, sort, appliedSearch, reloadNonce) {
        val generation = ++queryGeneration
        loadMoreJob?.cancel()
        loadMoreJob = null
        loadingMore = false
        loading = true
        errorMessage = null
        currentPage = 1
        hasMore = false
        val result = service.fetchGuides(appId, sort, page = 1, searchText = appliedSearch)
        if (generation != queryGeneration) return@LaunchedEffect
        loading = false
        result.onSuccess { page ->
            items = page.items
            hasMore = page.hasMore
        }.onFailure { err ->
            errorMessage = err.message ?: "error"
        }
    }

    val openSummary = selectedGuide
    if (openSummary != null) {
        PredictiveBackHandler { progressFlow ->
            try {
                progressFlow.collect { backEvent ->
                    readerBackProgress = backEvent.progress
                    readerBackEdge = backEvent.swipeEdge
                }
                readerBackProgress = 0f
                selectedGuide = null
            } catch (cancelled: CancellationException) {
                readerBackProgress = 0f
                throw cancelled
            }
        }
        SteamGuideReaderScreen(
            summary = openSummary,
            service = service,
            onBack = { selectedGuide = null },
            onOpenOfficial = { onOpenOfficial(openSummary.url) },
            modifier = modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (readerBackProgress > 0f) {
                        val p = readerBackProgress.coerceIn(0f, 1f)
                        val scale = 1f - 0.06f * p
                        scaleX = scale
                        scaleY = scale
                        val dir = if (readerBackEdge == BackEventCompat.EDGE_RIGHT) -1f else 1f
                        translationX = dir * 20.dp.toPx() * p
                        shape = RoundedCornerShape((24f * p).dp)
                        clip = true
                    }
                }
        )
        return
    }

    // Capture the values before building lazy content so async results invalidate the
    // list provider together, including a loading row replaced by a single guide.
    val guideItems = items
    val renderLoading = loading
    val renderError = errorMessage
    val renderHasMore = hasMore
    val scheme = MaterialTheme.colorScheme
    val horizontalPadding = if (screenWidthDp >= 600) 24.dp else 16.dp
    // SteamListFilterRow carries its own 12.dp horizontal padding; align it flush with the content column.
    val filterOuterPadding = (horizontalPadding - 12.dp).coerceAtLeast(0.dp)
    val maxListWidth = if (useTwoColumnCards) 980.dp else 760.dp
    val officialGuidesUrl = "https://steamcommunity.com/app/$appId/guides/"

    Surface(
        modifier = modifier.fillMaxSize(),
        color = scheme.background,
        contentColor = scheme.onBackground
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (gameHeader != null) {
                gameHeader(onBack)
            }
            SteamExpressivePullToRefresh(
                refreshing = renderLoading && guideItems.isNotEmpty(),
                onRefresh = { reloadNonce++ },
                modifier = Modifier.weight(1f)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = 10.dp,
                        bottom = dockClearance + 28.dp
                    ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "guides_search") {
                        Row(
                            modifier = Modifier
                                .widthIn(max = maxListWidth + horizontalPadding * 2)
                                .fillMaxWidth()
                                .padding(horizontal = horizontalPadding),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SteamListSearchField(
                                value = searchInput,
                                onValueChange = { next ->
                                    searchInput = next
                                    if (next.isBlank() && appliedSearch.isNotBlank()) appliedSearch = ""
                                },
                                placeholder = stringResource(R.string.steam_guides_title),
                                showClear = searchInput.isNotBlank(),
                                trailingContent = {
                                    if (searchInput.isNotBlank()) {
                                        IconButton(onClick = { appliedSearch = searchInput.trim() }) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                                contentDescription = stringResource(R.string.search),
                                                tint = scheme.primary
                                            )
                                        }
                                    }
                                },
                                onSearch = { appliedSearch = searchInput.trim() },
                                modifier = Modifier.weight(1f)
                            )
                            FilledTonalIconButton(
                                onClick = { onOpenOfficial(officialGuidesUrl) },
                                shape = CircleShape,
                                modifier = Modifier.size(50.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = stringResource(R.string.steam_guides_open_official),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    item(key = "guides_sort") {
                        Box(
                            modifier = Modifier
                                .widthIn(max = maxListWidth + horizontalPadding * 2)
                                .fillMaxWidth()
                                .padding(horizontal = filterOuterPadding),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            SteamListFilterRow(
                                options = SteamGuidesSort.entries,
                                selected = sort,
                                onSelect = { option -> if (sort != option) sort = option },
                                label = { option ->
                                    stringResource(
                                        when (option) {
                                            SteamGuidesSort.TOP_RATED -> R.string.steam_guides_sort_top_rated
                                            SteamGuidesSort.POPULAR -> R.string.steam_guides_sort_popular
                                            SteamGuidesSort.RECENT -> R.string.steam_guides_sort_recent
                                        }
                                    )
                                },
                                fillWidth = false
                            )
                        }
                    }

                    if (renderError != null && guideItems.isNotEmpty() && !renderHasMore) {
                        item(key = "guides_refresh_error") {
                            SteamExpressiveInlineBanner(
                                icon = Icons.Rounded.ErrorOutline,
                                message = stringResource(R.string.steam_guides_load_failed),
                                isError = true,
                                modifier = Modifier
                                    .widthIn(max = maxListWidth + horizontalPadding * 2)
                                    .fillMaxWidth()
                                    .padding(horizontal = horizontalPadding),
                                actions = {
                                    SteamExpressiveActionRow {
                                        Button(
                                            onClick = { reloadNonce++ },
                                            shape = CircleShape,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = scheme.error,
                                                contentColor = scheme.onError
                                            )
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Refresh,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = stringResource(R.string.steam_store_retry),
                                                style = MaterialTheme.typography.labelLargeEmphasized
                                            )
                                        }
                                    }
                                }
                            )
                        }
                    }

                    when {
                        renderLoading && guideItems.isEmpty() -> {
                            item(key = "guides_loading") {
                                Box(
                                    modifier = Modifier
                                        .widthIn(max = maxListWidth + horizontalPadding * 2)
                                        .fillMaxWidth()
                                        .padding(horizontal = horizontalPadding, vertical = 56.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        SteamExpressiveContainedLoadingIndicator(size = 50.dp)
                                        Text(
                                            text = stringResource(R.string.steam_guides_loading),
                                            style = MaterialTheme.typography.titleSmallEmphasized,
                                            color = scheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        renderError != null && guideItems.isEmpty() -> {
                            item(key = "guides_error") {
                                SteamGuidesErrorCard(
                                    message = stringResource(R.string.steam_guides_load_failed),
                                    onRetry = { reloadNonce++ },
                                    onOpenOfficial = { onOpenOfficial(officialGuidesUrl) },
                                    modifier = Modifier
                                        .widthIn(max = maxListWidth + horizontalPadding * 2)
                                        .fillMaxWidth()
                                        .padding(horizontal = horizontalPadding)
                                )
                            }
                        }

                        guideItems.isEmpty() -> {
                            item(key = "guides_empty") {
                                SteamEmptyState(
                                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                                    title = stringResource(R.string.steam_guides_title),
                                    message = stringResource(R.string.steam_guides_empty),
                                    modifier = Modifier
                                        .widthIn(max = maxListWidth + horizontalPadding * 2)
                                        .fillMaxWidth()
                                        .padding(horizontal = horizontalPadding),
                                    action = {
                                        FilledTonalButton(
                                            onClick = { onOpenOfficial(officialGuidesUrl) },
                                            shape = CircleShape,
                                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = stringResource(R.string.steam_guides_open_official),
                                                style = MaterialTheme.typography.labelLargeEmphasized
                                            )
                                        }
                                    }
                                )
                            }
                        }

                        else -> {
                            if (useTwoColumnCards && guideItems.size >= 2) {
                                val rows = guideItems.chunked(2)
                                itemsIndexed(
                                    items = rows,
                                    key = { _, pair -> pair.joinToString("_") { it.id } }
                                ) { _, pair ->
                                    if (pair.size == 1) {
                                        SteamGuideSummaryCard(
                                            guide = pair[0],
                                            onClick = { selectedGuide = pair[0] },
                                            modifier = Modifier
                                                .widthIn(max = maxListWidth + horizontalPadding * 2)
                                                .fillMaxWidth()
                                                .padding(horizontal = horizontalPadding)
                                        )
                                    } else {
                                        Row(
                                            modifier = Modifier
                                                .widthIn(max = maxListWidth + horizontalPadding * 2)
                                                .fillMaxWidth()
                                                .padding(horizontal = horizontalPadding),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            pair.forEach { guide ->
                                                SteamGuideSummaryCard(
                                                    guide = guide,
                                                    onClick = { selectedGuide = guide },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 128.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                items(guideItems, key = SteamGuideSummary::id) { guide ->
                                    SteamGuideSummaryCard(
                                        guide = guide,
                                        onClick = { selectedGuide = guide },
                                        modifier = Modifier
                                            .widthIn(max = maxListWidth + horizontalPadding * 2)
                                            .fillMaxWidth()
                                            .padding(horizontal = horizontalPadding)
                                    )
                                }
                            }

                            if (renderHasMore) {
                                item(key = "guides_load_more") {
                                    Column(
                                        modifier = Modifier
                                            .widthIn(max = maxListWidth + horizontalPadding * 2)
                                            .fillMaxWidth()
                                            .padding(horizontal = horizontalPadding, vertical = 4.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        if (renderError != null) {
                                            SteamExpressiveInlineBanner(
                                                icon = Icons.Rounded.ErrorOutline,
                                                message = stringResource(R.string.steam_guides_load_failed),
                                                isError = true
                                            )
                                        }
                                        FilledTonalButton(
                                            enabled = !loading && !loadingMore,
                                            shape = CircleShape,
                                            onClick = {
                                                if (loading || loadingMore) return@FilledTonalButton
                                                val generation = queryGeneration
                                                val requestAppId = appId
                                                val requestSort = sort
                                                val requestSearch = appliedSearch
                                                val nextPage = currentPage + 1
                                                loadingMore = true
                                                errorMessage = null
                                                loadMoreJob?.cancel()
                                                loadMoreJob = scope.launch {
                                                    val result = service.fetchGuides(
                                                        appId = requestAppId,
                                                        sort = requestSort,
                                                        page = nextPage,
                                                        searchText = requestSearch
                                                    )
                                                    if (generation != queryGeneration) return@launch
                                                    result.onSuccess { page ->
                                                        val existingIds = items.mapTo(HashSet()) { it.id }
                                                        items = items + page.items.filter { it.id !in existingIds }
                                                        currentPage = nextPage
                                                        hasMore = page.hasMore && page.items.isNotEmpty()
                                                    }.onFailure { err ->
                                                        errorMessage = err.message ?: "error"
                                                    }
                                                    loadingMore = false
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                        ) {
                                            if (loadingMore) {
                                                SteamExpressiveLoadingIndicator(
                                                    size = 20.dp,
                                                    color = scheme.onSecondaryContainer
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Rounded.ExpandMore,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = stringResource(R.string.steam_guides_load_more),
                                                    style = MaterialTheme.typography.labelLargeEmphasized
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SteamGuidesErrorCard(
    message: String,
    onRetry: () -> Unit,
    onOpenOfficial: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = scheme.errorContainer,
        contentColor = scheme.onErrorContainer,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SteamExpressiveShapeBadge(
                    icon = Icons.Rounded.CloudOff,
                    polygon = MaterialShapes.SoftBurst,
                    containerColor = scheme.error,
                    contentColor = scheme.onError,
                    size = 44.dp,
                    iconSize = 21.dp
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = scheme.onErrorContainer,
                    modifier = Modifier.weight(1f)
                )
            }
            SteamExpressiveActionRow {
                Button(
                    onClick = onRetry,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = scheme.error,
                        contentColor = scheme.onError
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    modifier = Modifier.heightIn(min = 42.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.steam_store_retry),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        maxLines = 1
                    )
                }
                OutlinedButton(
                    onClick = onOpenOfficial,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, scheme.onErrorContainer.copy(alpha = 0.42f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = scheme.onErrorContainer),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier.heightIn(min = 42.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.steam_guides_open_official),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
private fun SteamGuideSummaryCard(
    guide: SteamGuideSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val fontScale = LocalDensity.current.fontScale
    val thumb by rememberGuideImage(guide.thumbnailUrl)
    val bmp = thumb

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = scheme.surfaceContainerLow,
        contentColor = scheme.onSurface,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 15.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Only render cover media when an actual thumbnail image is loaded; avoid fake placeholder boxes.
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = guide.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(if (fontScale >= 1.3f) 58.dp else 68.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = guide.title,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = scheme.onSurface
                )
                if (guide.author.isNotBlank() || guide.ratingText.isNotBlank()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        itemVerticalAlignment = Alignment.CenterVertically
                    ) {
                        if (guide.author.isNotBlank()) {
                            Text(
                                text = stringResource(R.string.steam_guides_author_by, guide.author),
                                style = MaterialTheme.typography.labelMedium,
                                color = scheme.onSurfaceVariant
                            )
                        }
                        if (guide.ratingText.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = scheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = guide.ratingText,
                                    style = MaterialTheme.typography.labelMediumEmphasized,
                                    color = scheme.primary
                                )
                            }
                        }
                    }
                }
                if (guide.description.isNotBlank()) {
                    Text(
                        text = guide.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SteamGuideReaderScreen(
    summary: SteamGuideSummary,
    service: SteamGuidesService,
    onBack: () -> Unit,
    onOpenOfficial: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dockClearance = LocalSteamDockContentClearance.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var detail by remember(summary.id) { mutableStateOf<SteamGuideDetail?>(null) }
    var loading by remember(summary.id) { mutableStateOf(true) }
    var failed by remember(summary.id) { mutableStateOf(false) }
    var reloadNonce by remember { mutableIntStateOf(0) }
    var viewerImages by remember { mutableStateOf<Pair<List<String>, Int>?>(null) }
    var showTocSheet by rememberSaveable(summary.id) { mutableStateOf(false) }

    LaunchedEffect(summary.id, reloadNonce) {
        loading = true
        failed = false
        service.fetchGuideDetail(summary.id)
            .onSuccess { detail = it }
            .onFailure { failed = true }
        loading = false
    }

    viewerImages?.let { (images, startIndex) ->
        SteamStoreScreenshotViewer(
            gameName = detail?.title ?: summary.title,
            screenshots = images,
            initialIndex = startIndex,
            onDismiss = { viewerImages = null }
        )
    }

    val loaded = detail
    val hasToc = (loaded?.sections?.size ?: 0) > 1
    if (showTocSheet && loaded != null && hasToc) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showTocSheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            SteamGuideTocSheetContent(
                sections = loaded.sections,
                onSelectSection = { idx ->
                    showTocSheet = false
                    scope.launch {
                        // Item 0 is the compact editorial header; sections start at index 1.
                        listState.animateScrollToItem(1 + idx)
                    }
                }
            )
        }
    }

    val scheme = MaterialTheme.colorScheme
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = loaded?.title ?: summary.title,
                        style = MaterialTheme.typography.titleLargeEmphasized,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                actions = {
                    if (hasToc) {
                        IconButton(onClick = { showTocSheet = true }) {
                            Icon(
                                imageVector = Icons.Rounded.FormatListBulleted,
                                contentDescription = stringResource(R.string.steam_guides_sections_title)
                            )
                        }
                    }
                    IconButton(onClick = { reloadNonce++ }, enabled = !loading) {
                        SteamRefreshActionIcon(
                            refreshing = loading,
                            icon = Icons.Rounded.Refresh,
                            label = stringResource(R.string.refresh)
                        )
                    }
                    IconButton(onClick = onOpenOfficial) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = stringResource(R.string.steam_guides_open_official)
                        )
                    }
                }
            )
        }
    ) { padding ->
        val horizontalPadding = if (screenWidthDp >= 600) 28.dp else 18.dp
        when {
            loading && loaded == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SteamExpressiveContainedLoadingIndicator(size = 50.dp)
                        Text(
                            text = stringResource(R.string.steam_guides_loading),
                            style = MaterialTheme.typography.titleSmallEmphasized,
                            color = scheme.onSurfaceVariant
                        )
                    }
                }
            }

            failed && loaded == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = horizontalPadding, vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    SteamGuidesErrorCard(
                        message = stringResource(R.string.steam_guides_detail_failed),
                        onRetry = { reloadNonce++ },
                        onOpenOfficial = onOpenOfficial,
                        modifier = Modifier.widthIn(max = 520.dp)
                    )
                }
            }

            loaded != null -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(
                        start = horizontalPadding,
                        end = horizontalPadding,
                        top = 6.dp,
                        bottom = dockClearance + 40.dp
                    ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    item(key = "guide_header") {
                        SteamGuideEditorialHeader(
                            detail = loaded,
                            sectionCount = loaded.sections.size,
                            onOpenToc = if (hasToc) {
                                { showTocSheet = true }
                            } else null,
                            modifier = Modifier.widthIn(max = 760.dp)
                        )
                    }

                    itemsIndexed(
                        items = loaded.sections,
                        key = { index, sec -> "${index}_${sec.id}" }
                    ) { index, section ->
                        SteamGuideSectionBlock(
                            section = section,
                            chapterIndex = if (loaded.sections.size > 1) index + 1 else null,
                            showDivider = index > 0,
                            onImageClick = { images, idx -> viewerImages = images to idx },
                            modifier = Modifier.widthIn(max = 760.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
private fun SteamGuideEditorialHeader(
    detail: SteamGuideDetail,
    sectionCount: Int,
    onOpenToc: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val headerSource = remember(detail.title, detail.description) {
        listOf(detail.title, detail.description).filter(String::isNotBlank).joinToString("\n\n")
    }
    val translateState = rememberSteamTranslateText(headerSource)
    val thumb by rememberGuideImage(detail.thumbnailUrl)
    val scheme = MaterialTheme.colorScheme
    var introExpanded by rememberSaveable(detail.id) { mutableStateOf(false) }

    val shownTitle = if (translateState.showingTranslated) {
        translateState.displayedText.substringBefore("\n\n").ifBlank { detail.title }
    } else detail.title
    val shownDescription = if (translateState.showingTranslated) {
        translateState.displayedText.substringAfter("\n\n", detail.description)
    } else detail.description

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            val bmp = thumb
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = detail.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }
            Text(
                text = shownTitle,
                style = MaterialTheme.typography.headlineSmallEmphasized,
                color = scheme.onBackground,
                modifier = Modifier.weight(1f)
            )
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            if (detail.author.isNotBlank()) {
                Text(
                    text = stringResource(R.string.steam_guides_author_by, detail.author),
                    style = MaterialTheme.typography.labelLarge,
                    color = scheme.onSurfaceVariant
                )
            }
            if (onOpenToc != null) {
                Surface(
                    onClick = onOpenToc,
                    shape = CircleShape,
                    color = scheme.secondaryContainer,
                    contentColor = scheme.onSecondaryContainer
                ) {
                    Row(
                        modifier = Modifier
                            .heightIn(min = 34.dp)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FormatListBulleted,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${stringResource(R.string.steam_guides_sections_title)} · $sectionCount",
                            style = MaterialTheme.typography.labelMediumEmphasized,
                            maxLines = 1
                        )
                    }
                }
            }
            SteamTranslateToggleButton(state = translateState)
        }

        if (shownDescription.isNotBlank()) {
            val isLongIntro = shownDescription.length > 180
            SelectionContainer {
                Text(
                    text = shownDescription,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 23.sp),
                    color = scheme.onSurfaceVariant,
                    maxLines = if (isLongIntro && !introExpanded) 3 else Int.MAX_VALUE,
                    overflow = if (isLongIntro && !introExpanded) TextOverflow.Ellipsis else TextOverflow.Clip,
                    modifier = if (isLongIntro) {
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { introExpanded = !introExpanded }
                    } else {
                        Modifier.fillMaxWidth()
                    }
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(top = 4.dp),
            color = scheme.outlineVariant.copy(alpha = 0.4f)
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SteamGuideTocSheetContent(
    sections: List<SteamGuideSection>,
    onSelectSection: (Int) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = stringResource(R.string.steam_guides_sections_title),
            style = MaterialTheme.typography.titleLargeEmphasized,
            color = scheme.onSurface,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        sections.forEachIndexed { idx, sec ->
            if (sec.title.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectSection(idx) }
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = (idx + 1).toString().padStart(2, '0'),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = scheme.primary
                    )
                    Text(
                        text = sec.title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = scheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
private fun SteamGuideSectionBlock(
    section: SteamGuideSection,
    chapterIndex: Int?,
    showDivider: Boolean,
    onImageClick: (List<String>, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val sectionSource = remember(section.title, section.body) {
        listOf(section.title, section.body).filter(String::isNotBlank).joinToString("\n\n")
    }
    val translateState = rememberSteamTranslateText(sectionSource)
    val shownTitle = if (translateState.showingTranslated && section.title.isNotBlank()) {
        translateState.displayedText.substringBefore("\n\n").ifBlank { section.title }
    } else section.title
    val shownBody = if (translateState.showingTranslated && section.body.isNotBlank()) {
        if (section.title.isNotBlank()) {
            translateState.displayedText.substringAfter("\n\n", section.body)
        } else {
            translateState.displayedText
        }
    } else section.body
    val scheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(bottom = 4.dp),
                color = scheme.outlineVariant.copy(alpha = 0.35f)
            )
        }

        if (shownTitle.isNotBlank() || sectionSource.isNotBlank()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    if (chapterIndex != null) {
                        Text(
                            text = chapterIndex.toString().padStart(2, '0'),
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            color = scheme.primary
                        )
                    }
                    if (shownTitle.isNotBlank()) {
                        Text(
                            text = shownTitle,
                            style = MaterialTheme.typography.titleLargeEmphasized,
                            color = scheme.onBackground
                        )
                    }
                }
                SteamTranslateToggleButton(state = translateState)
            }
        }

        if (shownBody.isNotBlank()) {
            SelectionContainer {
                Text(
                    text = shownBody,
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 27.sp),
                    color = scheme.onBackground
                )
            }
        }

        section.imageUrls.forEachIndexed { idx, imgUrl ->
            val bmp by rememberGuideImage(imgUrl)
            val loadedBmp = bmp
            if (loadedBmp != null) {
                Image(
                    bitmap = loadedBmp,
                    contentDescription = shownTitle.ifBlank { null },
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onImageClick(section.imageUrls, idx) }
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(scheme.surfaceContainerHigh)
                        .clickable { onImageClick(section.imageUrls, idx) },
                    contentAlignment = Alignment.Center
                ) {
                    SteamExpressiveLoadingIndicator(
                        size = 28.dp,
                        color = scheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun rememberGuideImage(url: String) = run {
    val context = LocalContext.current.applicationContext
    // Key the state object as well as its producer so a changed URL cannot show the previous image.
    androidx.compose.runtime.key(url) {
        produceState<ImageBitmap?>(initialValue = null, key1 = context, key2 = url) {
            value = loadSteamRemoteImage(context, url)
        }
    }
}
