package takagi.ru.monica.steam.inventory.ui

import takagi.ru.monica.steam.foundation.ui.SteamListFilterChip as FilterChip

import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassFloatingActionButton as FloatingActionButton
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed as lazyItemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import android.widget.Toast
import kotlinx.coroutines.Job
import takagi.ru.monica.steam.foundation.translation.SteamTranslationProvider
import takagi.ru.monica.steam.foundation.translation.SteamTranslationService
import takagi.ru.monica.steam.foundation.translation.rememberSteamTranslationProvider
import takagi.ru.monica.steam.foundation.translation.rememberSteamTranslationTargetLanguage
import takagi.ru.monica.R
import takagi.ru.monica.steam.data.SteamAccount
import takagi.ru.monica.steam.data.hasAuthenticatedSession
import takagi.ru.monica.steam.market.SteamInventoryGame
import takagi.ru.monica.steam.market.SteamInventoryItemStack
import takagi.ru.monica.steam.market.steamInventoryGameLazyKey
import takagi.ru.monica.steam.market.steamInventoryStackLazyKey
import takagi.ru.monica.steam.market.steamMarketListingLazyKey
import takagi.ru.monica.steam.market.SteamMarketFees
import takagi.ru.monica.steam.market.SteamMarketHistoryPoint
import takagi.ru.monica.steam.market.SteamMarketListing
import takagi.ru.monica.steam.market.SteamWalletInfo
import takagi.ru.monica.steam.navigation.ui.LocalSteamDockContentClearance
import takagi.ru.monica.steam.navigation.ui.steamDockActionClearance
import takagi.ru.monica.steam.token.presentation.SteamInventoryMarketUiState
import takagi.ru.monica.steam.token.presentation.SteamMarketActionType
import takagi.ru.monica.steam.foundation.ui.SteamConfirmationAccountCard
import takagi.ru.monica.steam.foundation.ui.SteamConfirmationAccountPickerSheet
import takagi.ru.monica.steam.foundation.ui.SteamEmptyState as EmptyState
import takagi.ru.monica.steam.foundation.ui.loadSteamRemoteImage as loadSteamConfirmationImage
import takagi.ru.monica.ui.common.pull.PullToSearchStateHandle
import takagi.ru.monica.ui.common.selection.SelectionActionBar
import takagi.ru.monica.ui.components.MonicaModalBottomSheet

@Composable
internal fun SteamInventoryContent(
    account: SteamAccount?,
    accounts: List<SteamAccount>,
    state: SteamInventoryMarketUiState,
    visibleStacks: List<SteamInventoryItemStack>,
    hasSearchQuery: Boolean,
    pullToSearch: PullToSearchStateHandle,
    selectedStackKeys: Set<String>,
    onSelectAccount: (Long) -> Unit,
    onSelectGame: (SteamInventoryGame) -> Unit,
    onLoadMore: () -> Unit,
    onToggleSelection: (SteamInventoryItemStack) -> Unit,
    onClearSelection: () -> Unit,
    onSelectAllFiltered: (List<SteamInventoryItemStack>) -> Unit = {},
    onOpenBatchSell: () -> Unit,
    onOpenSell: (SteamInventoryItemStack) -> Unit
) {
    val dockContentClearance = LocalSteamDockContentClearance.current
    var showAccountPicker by remember { mutableStateOf(false) }
    var quickFilter by remember(account?.id, state.selectedGame?.appId, state.selectedGame?.contextId) {
        mutableStateOf(SteamInventoryQuickFilter.ALL)
    }
    var selectedTags by remember(account?.id, state.selectedGame?.appId, state.selectedGame?.contextId) {
        mutableStateOf<Map<String, Set<String>>>(emptyMap())
    }
    var showAdvancedFilterSheet by remember { mutableStateOf(false) }
    val gridState = androidx.compose.foundation.lazy.grid.rememberLazyGridState()

    val availableTagGroups = remember(state.inventoryStacks) {
        state.inventoryStacks
            .asSequence()
            .flatMap { it.item.tags.asSequence() }
            .distinctBy { "${it.category.ifBlank { it.localizedCategoryName }}|${it.internalName}" }
            .groupBy { it.category.ifBlank { it.localizedCategoryName } }
    }
    val activeTagCount = remember(selectedTags) { selectedTags.values.sumOf { it.size } }
    val displayedStacks = remember(visibleStacks, quickFilter, selectedTags) {
        visibleStacks.filter { stack ->
            val quickPass = when (quickFilter) {
                SteamInventoryQuickFilter.ALL -> true
                SteamInventoryQuickFilter.MARKETABLE -> stack.item.marketable
                SteamInventoryQuickFilter.TRADABLE -> stack.item.tradable
            }
            if (!quickPass) return@filter false
            if (selectedTags.isEmpty()) return@filter true
            selectedTags.all { (categoryKey, wantedInternalNames) ->
                if (wantedInternalNames.isEmpty()) true
                else stack.item.tags.any { tag ->
                    val canonicalCategory = tag.category.ifBlank { tag.localizedCategoryName }
                    canonicalCategory == categoryKey && tag.internalName in wantedInternalNames
                }
            }
        }
    }
    val selectableFilteredStacks = remember(displayedStacks) {
        displayedStacks.filter { it.item.marketable }
    }

    if (showAdvancedFilterSheet) {
        SteamInventoryAdvancedFilterSheet(
            tagGroups = availableTagGroups,
            selectedTags = selectedTags,
            onDismiss = { showAdvancedFilterSheet = false },
            onApply = { updated ->
                selectedTags = updated
                showAdvancedFilterSheet = false
            }
        )
    }

    if (showAccountPicker) {
        SteamConfirmationAccountPickerSheet(
            accounts = accounts,
            selectedAccountId = account?.id,
            onSelectAccount = {
                showAccountPicker = false
                onSelectAccount(it.id)
            },
            onDismissRequest = { showAccountPicker = false }
        )
    }

    LaunchedEffect(
        gridState,
        displayedStacks.size,
        state.inventoryHasMore,
        state.inventoryLoadingMore,
        state.inventoryLoading,
        state.inventoryError
    ) {
        snapshotFlow { gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1 }
            .distinctUntilChanged()
            .collect { lastVisible ->
                if (
                    displayedStacks.isNotEmpty() &&
                    state.inventoryHasMore &&
                    !state.inventoryLoadingMore &&
                    !state.inventoryLoading &&
                    state.inventoryError == null &&
                    lastVisible >= displayedStacks.lastIndex - 6
                ) {
                    onLoadMore()
                }
            }
    }

    LaunchedEffect(
        state.inventoryStacks.size,
        displayedStacks.size,
        state.inventoryHasMore,
        state.inventoryLoadingMore,
        state.inventoryLoading,
        state.inventoryError
    ) {
        if (
            displayedStacks.isEmpty() &&
            state.inventoryStacks.isNotEmpty() &&
            state.inventoryHasMore &&
            !state.inventoryLoadingMore &&
            !state.inventoryLoading &&
            state.inventoryError == null
        ) {
            onLoadMore()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(0, pullToSearch.currentOffset.toInt()) }
        ) {
        SteamConfirmationAccountCard(
            account = account,
            onClick = { showAccountPicker = true },
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp)
        )

        val games = state.overview?.games.orEmpty()
        if (games.isNotEmpty()) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                lazyItemsIndexed(
                    games,
                    key = { index, game -> steamInventoryGameLazyKey(index, game) }
                ) { _, game ->
                    FilterChip(
                        selected = game.appId == state.selectedGame?.appId &&
                            game.contextId == state.selectedGame.contextId,
                        onClick = { onSelectGame(game) },
                        label = {
                            Text(
                                text = game.name,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        trailingIcon = {
                            Badge { Text(game.itemCount.toString()) }
                        }
                    )
                }
            }
        }

        if (account != null && account.hasAuthenticatedSession && state.inventoryStacks.isNotEmpty()) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "inv_filter_all") {
                    FilterChip(
                        selected = quickFilter == SteamInventoryQuickFilter.ALL,
                        onClick = { quickFilter = SteamInventoryQuickFilter.ALL },
                        label = { Text(stringResource(R.string.steam_inventory_filter_all)) }
                    )
                }
                item(key = "inv_filter_marketable") {
                    FilterChip(
                        selected = quickFilter == SteamInventoryQuickFilter.MARKETABLE,
                        onClick = { quickFilter = SteamInventoryQuickFilter.MARKETABLE },
                        label = { Text(stringResource(R.string.steam_inventory_filter_marketable)) }
                    )
                }
                item(key = "inv_filter_tradable") {
                    FilterChip(
                        selected = quickFilter == SteamInventoryQuickFilter.TRADABLE,
                        onClick = { quickFilter = SteamInventoryQuickFilter.TRADABLE },
                        label = { Text(stringResource(R.string.steam_inventory_filter_tradable)) }
                    )
                }
                if (availableTagGroups.isNotEmpty()) {
                    item(key = "inv_filter_advanced") {
                        FilterChip(
                            selected = activeTagCount > 0,
                            onClick = { showAdvancedFilterSheet = true },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    if (activeTagCount > 0) {
                                        "${stringResource(R.string.steam_inventory_advanced_filters)} ($activeTagCount)"
                                    } else {
                                        stringResource(R.string.steam_inventory_advanced_filters)
                                    }
                                )
                            }
                        )
                    }
                }
                if (selectableFilteredStacks.isNotEmpty()) {
                    item(key = "inv_filter_select_all") {
                        val allFilteredSelected = selectableFilteredStacks.all { it.item.stackKey in selectedStackKeys }
                        FilterChip(
                            selected = allFilteredSelected,
                            onClick = {
                                if (allFilteredSelected) onClearSelection()
                                else onSelectAllFiltered(selectableFilteredStacks)
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.SelectAll,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    if (allFilteredSelected) {
                                        stringResource(R.string.steam_inventory_clear_selection)
                                    } else {
                                        stringResource(
                                            R.string.steam_inventory_select_all_filtered,
                                            selectableFilteredStacks.size
                                        )
                                    }
                                )
                            }
                        )
                    }
                }
            }
        }

        when {
            account == null || !account.hasAuthenticatedSession -> {
                SteamMarketEmptyGestureState(
                    text = stringResource(R.string.steam_market_session_required),
                    pullToSearch = pullToSearch
                )
            }
            state.inventoryLoading && state.inventoryStacks.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            state.inventoryError != null && state.inventoryStacks.isEmpty() -> {
                SteamMarketEmptyGestureState(
                    text = state.inventoryError,
                    pullToSearch = pullToSearch
                )
            }
            displayedStacks.isEmpty() && state.inventoryLoadingMore -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = stringResource(R.string.loading),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            displayedStacks.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    SteamMarketEmptyGestureState(
                        text = stringResource(
                            if (hasSearchQuery || quickFilter != SteamInventoryQuickFilter.ALL || activeTagCount > 0) {
                                R.string.no_results
                            } else {
                                R.string.steam_inventory_empty
                            }
                        ),
                        pullToSearch = pullToSearch
                    )
                    if (state.inventoryHasMore && !state.inventoryLoadingMore) {
                        Button(
                            onClick = onLoadMore,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = dockContentClearance + 24.dp)
                        ) {
                            Text(stringResource(R.string.steam_guides_load_more))
                        }
                    }
                }
            }
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 148.dp),
                    state = gridState,
                    modifier = Modifier
                        .fillMaxSize()
                        .nestedScroll(pullToSearch.nestedScrollConnection),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        top = 4.dp,
                        end = 16.dp,
                        bottom = dockContentClearance +
                            if (selectedStackKeys.isEmpty()) 96.dp else 156.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    gridItemsIndexed(
                        displayedStacks,
                        key = { index, stack -> steamInventoryStackLazyKey(index, stack) }
                    ) { _, stack ->
                        SteamInventoryItemCard(
                            stack = stack,
                            selected = stack.item.stackKey in selectedStackKeys,
                            selectionMode = selectedStackKeys.isNotEmpty(),
                            onClick = {
                                if (selectedStackKeys.isEmpty()) onOpenSell(stack)
                                else onToggleSelection(stack)
                            },
                            onLongClick = { onToggleSelection(stack) }
                        )
                    }
                    if (state.inventoryLoadingMore) {
                        item(key = "inventory_loading_more") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(72.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                }
            }
        }
        }

        if (selectedStackKeys.isNotEmpty()) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .steamDockActionClearance()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 3.dp,
                shadowElevation = 4.dp
            ) {
                val allFilteredSelected = selectableFilteredStacks.isNotEmpty() &&
                    selectableFilteredStacks.all { it.item.stackKey in selectedStackKeys }
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(onClick = onClearSelection) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.cancel)
                        )
                    }
                    Text(
                        text = stringResource(
                            R.string.steam_inventory_selected_count,
                            selectedStackKeys.size
                        ),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (selectableFilteredStacks.isNotEmpty()) {
                        TextButton(
                            onClick = {
                                if (allFilteredSelected) onClearSelection()
                                else onSelectAllFiltered(selectableFilteredStacks)
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (allFilteredSelected) {
                                    stringResource(R.string.steam_inventory_clear_selection)
                                } else {
                                    stringResource(
                                        R.string.steam_inventory_select_all_filtered,
                                        selectableFilteredStacks.size
                                    )
                                },
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Button(onClick = onOpenBatchSell) {
                        Text(stringResource(R.string.steam_inventory_batch_sell), maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
internal fun SteamMarketListingsContent(
    account: SteamAccount?,
    accounts: List<SteamAccount>,
    state: SteamInventoryMarketUiState,
    visibleListings: List<SteamMarketListing>,
    hasSearchQuery: Boolean,
    pullToSearch: PullToSearchStateHandle,
    selectedListingIds: Set<String>,
    onSelectAccount: (Long) -> Unit,
    onLoadMore: () -> Unit,
    onToggleSelection: (SteamMarketListing) -> Unit,
    onClearSelection: () -> Unit,
    onSelectAll: () -> Unit,
    onRequestCancelListings: (List<SteamMarketListing>) -> Unit
) {
    val dockContentClearance = LocalSteamDockContentClearance.current
    var showAccountPicker by remember { mutableStateOf(false) }
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()

    if (showAccountPicker) {
        SteamConfirmationAccountPickerSheet(
            accounts = accounts,
            selectedAccountId = account?.id,
            onSelectAccount = {
                showAccountPicker = false
                onSelectAccount(it.id)
            },
            onDismissRequest = { showAccountPicker = false }
        )
    }

    LaunchedEffect(listState, state.listingsHasMore, state.listingsLoadingMore) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1 }
            .distinctUntilChanged()
            .collect { lastVisible ->
                if (
                    state.listingsHasMore &&
                    !state.listingsLoadingMore &&
                    lastVisible >= visibleListings.lastIndex - 4
                ) {
                    onLoadMore()
                }
            }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(0, pullToSearch.currentOffset.toInt()) }
        ) {
        SteamConfirmationAccountCard(
            account = account,
            onClick = { showAccountPicker = true },
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp)
        )

        when {
            account == null || !account.hasAuthenticatedSession -> {
                SteamMarketEmptyGestureState(
                    text = stringResource(R.string.steam_market_session_required),
                    pullToSearch = pullToSearch
                )
            }
            state.listingsLoading && state.listings.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            state.listingsError != null && state.listings.isEmpty() -> {
                SteamMarketEmptyGestureState(
                    text = state.listingsError,
                    pullToSearch = pullToSearch
                )
            }
            visibleListings.isEmpty() -> {
                SteamMarketEmptyGestureState(
                    text = stringResource(
                        if (hasSearchQuery) R.string.no_results else R.string.steam_market_no_listings
                    ),
                    pullToSearch = pullToSearch
                )
            }
            else -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .nestedScroll(pullToSearch.nestedScrollConnection),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        top = 12.dp,
                        end = 16.dp,
                        bottom = dockContentClearance +
                            if (selectedListingIds.isEmpty()) 96.dp else 156.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    lazyItemsIndexed(
                        visibleListings,
                        key = { index, listing -> steamMarketListingLazyKey(index, listing) }
                    ) { _, listing ->
                        SteamMarketListingCard(
                            listing = listing,
                            wallet = state.overview?.wallet ?: SteamWalletInfo.Fallback,
                            actionLoading = state.actionLoading,
                            selected = listing.listingId in selectedListingIds,
                            selectionMode = selectedListingIds.isNotEmpty(),
                            onToggleSelection = { onToggleSelection(listing) },
                            onLongClick = { onToggleSelection(listing) },
                            onCancel = { onRequestCancelListings(listOf(listing)) }
                        )
                    }
                    if (state.listingsLoadingMore) {
                        item(key = "market_listings_loading_more") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                }
            }
        }
        }

        if (selectedListingIds.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .steamDockActionClearance()
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 24.dp, bottom = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SelectionActionBar(
                    selectedCount = selectedListingIds.size,
                    onExit = onClearSelection,
                    onSelectAll = onSelectAll,
                    onDelete = null
                )

                Spacer(modifier = Modifier.weight(1f))

                FloatingActionButton(
                    modifier = Modifier.semantics {
                        if (state.actionLoading) disabled()
                    },
                    onClick = {
                        if (!state.actionLoading) {
                            onRequestCancelListings(
                                state.listings.filter { it.listingId in selectedListingIds }
                            )
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                ) {
                    if (state.actionLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.RemoveCircleOutline,
                            contentDescription = stringResource(
                                R.string.steam_market_batch_cancel
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
internal fun SteamSellItemSheet(
    stack: SteamInventoryItemStack,
    wallet: SteamWalletInfo,
    marketState: SteamInventoryMarketUiState,
    canAutoConfirm: Boolean,
    onDismissRequest: () -> Unit,
    onLoadQuote: () -> Unit,
    onSell: (priceReceive: Int, quantity: Int, autoConfirm: Boolean) -> Unit,
    onConsumeActionResult: () -> Unit
) {
    val fees = remember(wallet) { SteamMarketFees(wallet) }
    var receiveText by remember(stack.item.stackKey) { mutableStateOf("") }
    var buyerText by remember(stack.item.stackKey) { mutableStateOf("") }
    var quantity by remember(stack.item.stackKey) { mutableStateOf(1) }
    var autoConfirm by remember(stack.item.stackKey) { mutableStateOf(false) }
    var syncingPriceFields by remember { mutableStateOf(false) }
    var localError by remember(stack.item.stackKey) { mutableStateOf<String?>(null) }
    val listFailedText = stringResource(R.string.steam_market_list_failed)

    LaunchedEffect(stack.item.stackKey) {
        onLoadQuote()
    }

    LaunchedEffect(marketState.lastActionResult) {
        val result = marketState.lastActionResult ?: return@LaunchedEffect
        if (result.action != SteamMarketActionType.SELL) return@LaunchedEffect
        if (result.success) {
            onDismissRequest()
        } else {
            localError = result.message ?: listFailedText
            onConsumeActionResult()
        }
    }

    fun toMinorUnits(value: String): Int {
        return ((value.trim().replace(',', '.').toDoubleOrNull() ?: 0.0) * 100.0)
            .roundToInt()
    }

    MonicaModalBottomSheet(
        onDismissRequest = {
            if (!marketState.actionLoading) onDismissRequest()
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 720.dp)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SteamMarketRemoteImage(
                    imageUrl = stack.item.iconUrl,
                    contentDescription = stack.item.name,
                    modifier = Modifier.size(56.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stack.item.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stack.item.type,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    enabled = !marketState.actionLoading,
                    onClick = onDismissRequest
                ) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cancel))
                }
            }

            if (marketState.quoteLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            } else {
                val price = marketState.quotePrice
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SteamMarketInfoBlock(
                        label = stringResource(R.string.steam_market_lowest),
                        value = price?.lowestPrice ?: stringResource(R.string.steam_market_price_unavailable),
                        modifier = Modifier.weight(1f)
                    )
                    SteamMarketInfoBlock(
                        label = stringResource(R.string.steam_market_median),
                        value = price?.medianPrice ?: stringResource(R.string.steam_market_price_unavailable),
                        modifier = Modifier.weight(1f)
                    )
                }
                if (marketState.quoteHistory.size >= 2) {
                    SteamMarketPriceTrend(
                        points = marketState.quoteHistory,
                        wallet = wallet,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(108.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = receiveText,
                    onValueChange = { value ->
                        receiveText = value
                        if (!syncingPriceFields) {
                            syncingPriceFields = true
                            val receive = toMinorUnits(value)
                            buyerText = if (receive > 0) {
                                minorUnitsText(
                                    fees.buyerPays(receive, stack.item.publisherFeePercent)
                                )
                            } else {
                                ""
                            }
                            syncingPriceFields = false
                        }
                    },
                    modifier = Modifier.weight(1f),
                    label = { Text(stringResource(R.string.steam_market_you_receive)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(18.dp)
                )
                OutlinedTextField(
                    value = buyerText,
                    onValueChange = { value ->
                        buyerText = value
                        if (!syncingPriceFields) {
                            syncingPriceFields = true
                            val buyerPays = toMinorUnits(value)
                            receiveText = if (buyerPays > 0) {
                                minorUnitsText(
                                    fees.receiveFromTotal(
                                        buyerPays,
                                        stack.item.publisherFeePercent
                                    )
                                )
                            } else {
                                ""
                            }
                            syncingPriceFields = false
                        }
                    },
                    modifier = Modifier.weight(1f),
                    label = { Text(stringResource(R.string.steam_market_buyer_pays)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(18.dp)
                )
            }

            Text(
                text = stringResource(R.string.steam_market_fee_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (stack.count > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.steam_market_quantity))
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        enabled = quantity > 1 && !marketState.actionLoading,
                        onClick = { quantity-- }
                    ) {
                        Icon(Icons.Default.RemoveCircleOutline, contentDescription = null)
                    }
                    Text(
                        text = "$quantity / ${stack.count}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    IconButton(
                        enabled = quantity < stack.count && !marketState.actionLoading,
                        onClick = { quantity++ }
                    ) {
                        Icon(Icons.Default.AddCircleOutline, contentDescription = null)
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(
                        enabled = quantity < stack.count && !marketState.actionLoading,
                        onClick = { quantity = stack.count }
                    ) {
                        Text(stringResource(R.string.steam_market_max))
                    }
                }
            }

            if (canAutoConfirm) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !marketState.actionLoading) {
                            autoConfirm = !autoConfirm
                        },
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.steam_market_auto_confirm),
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = stringResource(R.string.steam_market_auto_confirm_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = autoConfirm,
                            enabled = !marketState.actionLoading,
                            onCheckedChange = { autoConfirm = it }
                        )
                    }
                }
            }

            localError?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = !marketState.actionLoading && toMinorUnits(receiveText) > 0,
                onClick = {
                    localError = null
                    onSell(
                        toMinorUnits(receiveText),
                        quantity,
                        autoConfirm && canAutoConfirm
                    )
                }
            ) {
                if (marketState.actionLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(stringResource(R.string.steam_market_list_for_sale))
                }
            }
        }
    }
}

@Composable
private fun SteamInventoryItemCard(
    stack: SteamInventoryItemStack,
    selected: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .combinedClickable(
                enabled = stack.item.marketable,
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = shape,
        border = if (selected) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            null
        },
        colors = CardDefaults.cardColors(
            containerColor = if (stack.item.marketable) {
                MaterialTheme.colorScheme.surfaceContainerLow
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.58f)
            }
        )
    ) {
        Box {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SteamMarketRemoteImage(
                    imageUrl = stack.item.iconUrl,
                    contentDescription = stack.item.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp)
                )
                Text(
                    text = stack.item.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (stack.item.marketable) {
                        stack.item.type
                    } else {
                        stringResource(R.string.steam_inventory_not_marketable)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (stack.count > 1) {
                Badge(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Text("×${stack.count}")
                }
            }
            if (selectionMode && stack.item.marketable) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .size(28.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    },
                    border = if (selected) null else {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    }
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.padding(5.dp),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SteamMarketListingCard(
    listing: SteamMarketListing,
    wallet: SteamWalletInfo,
    actionLoading: Boolean,
    selected: Boolean,
    selectionMode: Boolean,
    onToggleSelection: () -> Unit,
    onLongClick: () -> Unit,
    onCancel: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .combinedClickable(
                enabled = !actionLoading,
                onClick = {
                    if (selectionMode) onToggleSelection()
                },
                onLongClick = onLongClick
            )
            .semantics { this.selected = selected },
        shape = shape,
        border = if (selected) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            null
        },
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (selectionMode) {
                Surface(
                    modifier = Modifier.size(28.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    },
                    border = if (selected) null else {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    }
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.padding(5.dp),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
            SteamMarketRemoteImage(
                imageUrl = listing.iconUrl,
                contentDescription = listing.name,
                modifier = Modifier.size(64.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = listing.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(
                        R.string.steam_market_listing_price,
                        walletCurrencyPrefix(wallet.currency) + minorUnitsText(listing.buyerPrice),
                        walletCurrencyPrefix(wallet.currency) + minorUnitsText(listing.sellerReceives)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!selectionMode) {
                TextButton(enabled = !actionLoading, onClick = onCancel) {
                    Text(
                        text = stringResource(R.string.steam_market_cancel_listing),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun SteamMarketInfoBlock(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun SteamMarketPriceTrend(
    points: List<SteamMarketHistoryPoint>,
    wallet: SteamWalletInfo,
    modifier: Modifier = Modifier
) {
    val values = points.map { it.price }
    val low = values.minOrNull() ?: return
    val high = values.maxOrNull() ?: return
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val selectedLineColor = MaterialTheme.colorScheme.onSurfaceVariant
    val pointCenterColor = MaterialTheme.colorScheme.surfaceContainerLow
    var selectedIndex by remember(points) { mutableStateOf<Int?>(null) }

    fun indexForX(x: Float, width: Float): Int {
        if (width <= 0f || points.size < 2) return 0
        return ((x.coerceIn(0f, width) / width) * points.lastIndex)
            .roundToInt()
            .coerceIn(0, points.lastIndex)
    }

    Column(modifier = modifier) {
        Row(modifier = Modifier.fillMaxWidth()) {
            val selected = selectedIndex?.let(points::getOrNull)
            if (selected != null) {
                Text(
                    text = selected.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Text(
                    text = stringResource(R.string.steam_market_high_value, high),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = selected?.let {
                    walletCurrencyPrefix(wallet.currency) +
                        String.format(Locale.getDefault(), "%.2f", it.price)
                } ?: stringResource(R.string.steam_market_low_value, low),
                style = MaterialTheme.typography.labelSmall,
                color = if (selected == null) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.primary
                },
                fontWeight = if (selected == null) FontWeight.Normal else FontWeight.SemiBold
            )
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .pointerInput(points) {
                    detectTapGestures { offset ->
                        selectedIndex = indexForX(offset.x, size.width.toFloat())
                    }
                }
                .pointerInput(points) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            selectedIndex = indexForX(offset.x, size.width.toFloat())
                        },
                        onHorizontalDrag = { change, _ ->
                            selectedIndex = indexForX(change.position.x, size.width.toFloat())
                            change.consume()
                        }
                    )
                }
        ) {
            if (values.size < 2) return@Canvas
            val range = (high - low).takeIf { it > 0.000001 } ?: 1.0
            val path = Path()
            values.forEachIndexed { index, value ->
                val x = size.width * index / values.lastIndex
                val y = size.height - ((value - low) / range * size.height).toFloat()
                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawLine(
                color = gridColor,
                start = Offset(0f, size.height),
                end = Offset(size.width, size.height),
                strokeWidth = 1.dp.toPx()
            )
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
            selectedIndex?.let { index ->
                val value = values[index]
                val x = size.width * index / values.lastIndex
                val y = size.height - ((value - low) / range * size.height).toFloat()
                drawLine(
                    color = selectedLineColor,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1.dp.toPx()
                )
                drawCircle(color = lineColor, radius = 5.dp.toPx(), center = Offset(x, y))
                drawCircle(
                    color = pointCenterColor,
                    radius = 2.dp.toPx(),
                    center = Offset(x, y)
                )
            }
        }
    }
}

@Composable
internal fun SteamMarketRemoteImage(
    imageUrl: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var image by remember(imageUrl) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(imageUrl) {
        image = loadSteamConfirmationImage(context, imageUrl)
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest
    ) {
        val snapshot = image
        if (snapshot != null) {
            Image(
                bitmap = snapshot,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Inventory2,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SteamMarketEmptyGestureState(
    text: String,
    pullToSearch: PullToSearchStateHandle
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dragAmount -> pullToSearch.onVerticalDrag(dragAmount) },
                    onDragEnd = pullToSearch.onDragEnd,
                    onDragCancel = pullToSearch.onDragCancel
                )
            },
        contentAlignment = Alignment.Center
    ) {
        EmptyState(text)
    }
}

internal fun minorUnitsText(value: Int): String {
    return String.format(Locale.US, "%.2f", value / 100.0)
}

internal fun walletCurrencyPrefix(currency: Int): String {
    return when (currency) {
        1 -> "$"
        2 -> "£"
        3 -> "€"
        23 -> "¥"
        8 -> "₽"
        else -> ""
    }
}


private enum class SteamInventoryQuickFilter {
    ALL,
    MARKETABLE,
    TRADABLE
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun SteamInventoryAdvancedFilterSheet(
    tagGroups: Map<String, List<takagi.ru.monica.steam.market.SteamInventoryTag>>,
    selectedTags: Map<String, Set<String>>,
    onDismiss: () -> Unit,
    onApply: (Map<String, Set<String>>) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val provider = rememberSteamTranslationProvider()
    val targetLanguage = rememberSteamTranslationTargetLanguage()
    val translationEnabled = provider != SteamTranslationProvider.DISABLED
    val failedToast = stringResource(R.string.steam_translate_failed)
    var draft by remember(selectedTags) { mutableStateOf(selectedTags) }
    var translatedLabels by remember(tagGroups, provider, targetLanguage) {
        mutableStateOf<Map<String, String>>(emptyMap())
    }
    var translating by remember(tagGroups, provider, targetLanguage) { mutableStateOf(false) }
    var translateJob by remember { mutableStateOf<Job?>(null) }
    LaunchedEffect(tagGroups, provider, targetLanguage) {
        translateJob?.cancel()
        translateJob = null
        translating = false
    }

    MonicaModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.steam_inventory_advanced_filters),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                if (translationEnabled && tagGroups.isNotEmpty()) {
                    TextButton(
                        enabled = !translating,
                        onClick = {
                            if (translatedLabels.isNotEmpty()) {
                                translatedLabels = emptyMap()
                            } else {
                                translating = true
                                val categoryLabels = tagGroups.map { (key, tags) ->
                                    tags.firstNotNullOfOrNull { it.localizedCategoryName.takeIf(String::isNotBlank) } ?: key
                                }
                                val tagLabels = tagGroups.values.flatten().map {
                                    it.localizedTagName.ifBlank { it.internalName }
                                }
                                val texts = (categoryLabels + tagLabels)
                                    .filter(String::isNotBlank)
                                    .distinct()
                                val capturedTarget = targetLanguage
                                translateJob?.cancel()
                                translateJob = scope.launch {
                                    val result = SteamTranslationService.translateBatch(
                                        context = context,
                                        items = texts,
                                        targetLanguage = capturedTarget
                                    )
                                    translating = false
                                    result.onSuccess { translatedLabels = it }
                                        .onFailure {
                                            Toast.makeText(context, failedToast, Toast.LENGTH_SHORT).show()
                                        }
                                }
                            }
                        }
                    ) {
                        if (translating) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Translate, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(4.dp))
                        Text(
                            stringResource(
                                if (translatedLabels.isNotEmpty()) R.string.steam_translate_show_original
                                else R.string.steam_translate_tags
                            )
                        )
                    }
                }
            }
            if (tagGroups.isEmpty()) {
                Text(
                    text = stringResource(R.string.steam_inventory_no_tags),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                tagGroups.forEach { (categoryKey, tags) ->
                    val categoryLabel = tags.firstNotNullOfOrNull {
                        it.localizedCategoryName.takeIf(String::isNotBlank)
                    } ?: categoryKey
                    Text(
                        text = translatedLabels[categoryLabel] ?: categoryLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val currentSet = draft[categoryKey].orEmpty()
                        tags.forEach { tag ->
                            val selected = tag.internalName in currentSet
                            val tagLabel = tag.localizedTagName.ifBlank { tag.internalName }
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    val nextSet = if (selected) currentSet - tag.internalName else currentSet + tag.internalName
                                    draft = if (nextSet.isEmpty()) draft - categoryKey else draft + (categoryKey to nextSet)
                                },
                                label = {
                                    Text(translatedLabels[tagLabel] ?: tagLabel)
                                }
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = { draft = emptyMap() }) {
                    Text(stringResource(R.string.steam_inventory_filter_reset))
                }
                Button(onClick = { onApply(draft) }) {
                    Text(stringResource(R.string.steam_inventory_filter_apply))
                }
            }
        }
    }
}
