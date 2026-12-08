package takagi.ru.monica.steam.guides.ui

import takagi.ru.monica.steam.foundation.ui.SteamListFilterChip as FilterChip
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassScaffold as Scaffold
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassTopAppBar as TopAppBar
import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import takagi.ru.monica.R
import takagi.ru.monica.steam.foundation.translation.SteamTranslateToggleButton
import takagi.ru.monica.steam.foundation.translation.rememberSteamTranslateText
import takagi.ru.monica.steam.foundation.ui.SteamExpressivePullToRefresh
import takagi.ru.monica.steam.foundation.ui.SteamListSearchField
import takagi.ru.monica.steam.foundation.ui.loadSteamRemoteImage
import takagi.ru.monica.steam.guides.data.SteamGuidesService
import takagi.ru.monica.steam.guides.domain.SteamGuideDetail
import takagi.ru.monica.steam.guides.domain.SteamGuideSection
import takagi.ru.monica.steam.guides.domain.SteamGuideSummary
import takagi.ru.monica.steam.guides.domain.SteamGuidesSort
import takagi.ru.monica.steam.navigation.ui.LocalSteamDockContentClearance
import takagi.ru.monica.steam.store.ui.SteamGameSectionHeader
import takagi.ru.monica.steam.store.ui.gallery.SteamStoreScreenshotViewer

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

    Column(modifier = modifier.fillMaxSize()) {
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
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = dockClearance + 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "guides_search") {
                    SteamListSearchField(
                        value = searchInput,
                        onValueChange = { next ->
                            searchInput = next
                            if (next.isBlank() && appliedSearch.isNotBlank()) appliedSearch = ""
                        },
                        placeholder = stringResource(R.string.steam_guides_title),
                        showClear = searchInput.isNotBlank(),
                        trailingContent = {
                            IconButton(onClick = { appliedSearch = searchInput.trim() }) {
                                Icon(Icons.Default.Search, contentDescription = stringResource(R.string.search))
                            }
                        },
                        onSearch = { appliedSearch = searchInput.trim() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item(key = "guides_sort") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(SteamGuidesSort.entries, key = SteamGuidesSort::name) { option ->
                            FilterChip(
                                selected = sort == option,
                                onClick = { if (sort != option) sort = option },
                                label = {
                                    Text(
                                        stringResource(
                                            when (option) {
                                                SteamGuidesSort.TOP_RATED -> R.string.steam_guides_sort_top_rated
                                                SteamGuidesSort.POPULAR -> R.string.steam_guides_sort_popular
                                                SteamGuidesSort.RECENT -> R.string.steam_guides_sort_recent
                                            }
                                        )
                                    )
                                }
                            )
                        }
                        item(key = "guides_official") {
                            OutlinedButton(
                                onClick = { onOpenOfficial("https://steamcommunity.com/app/$appId/guides/") },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.steam_guides_open_official))
                            }
                        }
                    }
                }

                if (renderError != null && guideItems.isNotEmpty() && !renderHasMore) {
                    item(key = "guides_refresh_error") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                stringResource(R.string.steam_guides_load_failed),
                                color = MaterialTheme.colorScheme.error
                            )
                            Button(onClick = { reloadNonce++ }) {
                                Text(stringResource(R.string.steam_store_retry))
                            }
                        }
                    }
                }

                when {
                    renderLoading && guideItems.isEmpty() -> {
                        item(key = "guides_loading") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator()
                                    Text(
                                        text = stringResource(R.string.steam_guides_loading),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    renderError != null && guideItems.isEmpty() -> {
                        item(key = "guides_error") {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.steam_guides_load_failed),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(onClick = { reloadNonce++ }) {
                                            Text(stringResource(R.string.steam_store_retry))
                                        }
                                        OutlinedButton(
                                            onClick = { onOpenOfficial("https://steamcommunity.com/app/$appId/guides/") }
                                        ) {
                                            Text(stringResource(R.string.steam_guides_open_official))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    guideItems.isEmpty() -> {
                        item(key = "guides_empty") {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(34.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.steam_guides_empty),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    FilledTonalButton(
                                        onClick = { onOpenOfficial("https://steamcommunity.com/app/$appId/guides/") }
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.OpenInNew, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(stringResource(R.string.steam_guides_open_official))
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        items(guideItems, key = SteamGuideSummary::id) { guide ->
                            SteamGuideSummaryCard(
                                guide = guide,
                                onClick = { selectedGuide = guide }
                            )
                        }
                        if (renderHasMore) {
                            item(key = "guides_load_more") {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (renderError != null) {
                                        Text(
                                            stringResource(R.string.steam_guides_load_failed),
                                            color = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        )
                                    }
                                    FilledTonalButton(
                                        enabled = !loading && !loadingMore,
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
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        if (loadingMore) {
                                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                        } else {
                                            Text(stringResource(R.string.steam_guides_load_more))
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

@Composable
private fun SteamGuideSummaryCard(
    guide: SteamGuideSummary,
    onClick: () -> Unit
) {
    val thumb by rememberGuideImage(guide.thumbnailUrl)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                val bmp = thumb
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = guide.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = guide.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (guide.description.isNotBlank()) {
                    Text(
                        text = guide.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (guide.author.isNotBlank()) {
                        Text(
                            text = stringResource(R.string.steam_guides_author_by, guide.author),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                    if (guide.ratingText.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = guide.ratingText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SteamGuideReaderScreen(
    summary: SteamGuideSummary,
    service: SteamGuidesService,
    onBack: () -> Unit,
    onOpenOfficial: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dockClearance = LocalSteamDockContentClearance.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var detail by remember(summary.id) { mutableStateOf<SteamGuideDetail?>(null) }
    var loading by remember(summary.id) { mutableStateOf(true) }
    var failed by remember(summary.id) { mutableStateOf(false) }
    var reloadNonce by remember { mutableIntStateOf(0) }
    var viewerImages by remember { mutableStateOf<Pair<List<String>, Int>?>(null) }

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

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = detail?.title ?: summary.title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { reloadNonce++ }, enabled = !loading) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.refresh))
                    }
                    IconButton(onClick = onOpenOfficial) {
                        Icon(
                            Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = stringResource(R.string.steam_guides_open_official)
                        )
                    }
                }
            )
        }
    ) { padding ->
        val loaded = detail
        when {
            loading && loaded == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            failed && loaded == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.steam_guides_detail_failed),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(onClick = { reloadNonce++ }) {
                                    Text(stringResource(R.string.steam_store_retry))
                                }
                                OutlinedButton(onClick = onOpenOfficial) {
                                    Text(stringResource(R.string.steam_guides_open_official))
                                }
                            }
                        }
                    }
                }
            }

            loaded != null -> {
                val tocHeaderOffset = if (loaded.sections.size > 1) 2 else 1
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = dockClearance + 32.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "guide_hero") {
                        SteamGuideHeaderCard(detail = loaded)
                    }

                    if (loaded.sections.size > 1) {
                        item(key = "guide_toc") {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.FormatListBulleted,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.steam_guides_sections_title),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    loaded.sections.forEachIndexed { idx, sec ->
                                        if (sec.title.isNotBlank()) {
                                            Text(
                                                text = "${idx + 1}. ${sec.title}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable {
                                                        scope.launch {
                                                            listState.animateScrollToItem(tocHeaderOffset + idx)
                                                        }
                                                    }
                                                    .padding(vertical = 5.dp, horizontal = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    itemsIndexed(
                        items = loaded.sections,
                        key = { index, sec -> "${index}_${sec.id}" }
                    ) { _, section ->
                        SteamGuideSectionCard(
                            section = section,
                            onImageClick = { images, idx -> viewerImages = images to idx }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SteamGuideHeaderCard(detail: SteamGuideDetail) {
    val headerSource = remember(detail.title, detail.description) {
        listOf(detail.title, detail.description).filter(String::isNotBlank).joinToString("\n\n")
    }
    val translateState = rememberSteamTranslateText(headerSource)
    val thumb by rememberGuideImage(detail.thumbnailUrl)

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val bmp = thumb
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = detail.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (translateState.showingTranslated) {
                            translateState.displayedText.substringBefore("\n\n").ifBlank { detail.title }
                        } else detail.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (detail.author.isNotBlank()) {
                        Text(
                            text = stringResource(R.string.steam_guides_author_by, detail.author),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }
            if (detail.description.isNotBlank()) {
                SelectionContainer {
                    Text(
                        text = if (translateState.showingTranslated) {
                            translateState.displayedText.substringAfter("\n\n", detail.description)
                        } else detail.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                SteamTranslateToggleButton(state = translateState)
            }
        }
    }
}

@Composable
private fun SteamGuideSectionCard(
    section: SteamGuideSection,
    onImageClick: (List<String>, Int) -> Unit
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

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (shownTitle.isNotBlank()) {
                    Text(
                        text = shownTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }
                SteamTranslateToggleButton(state = translateState)
            }
            if (shownBody.isNotBlank()) {
                SelectionContainer {
                    Text(
                        text = shownBody,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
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
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .clickable { onImageClick(section.imageUrls, idx) }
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
