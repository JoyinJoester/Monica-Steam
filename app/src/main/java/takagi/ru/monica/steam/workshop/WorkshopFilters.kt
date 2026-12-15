package takagi.ru.monica.steam.workshop

import takagi.ru.monica.steam.foundation.ui.SteamListFilterChip as FilterChip
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassModalBottomSheet as ModalBottomSheet

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import android.widget.Toast
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import takagi.ru.monica.R
import takagi.ru.monica.steam.foundation.translation.SteamTranslationProvider
import takagi.ru.monica.steam.foundation.translation.SteamTranslationService
import takagi.ru.monica.steam.foundation.translation.rememberSteamTranslationProvider
import takagi.ru.monica.steam.foundation.translation.rememberSteamTranslationTargetLanguage
import java.util.Locale

private const val WALLPAPER_ENGINE_APP_ID = 431960

private fun isHiddenWallpaperApplicationTag(value: String): Boolean =
    value.trim().equals("Application", ignoreCase = true)

private fun sanitizeWorkshopDraft(query: WorkshopQuery, appId: Int): WorkshopQuery {
    if (appId != WALLPAPER_ENGINE_APP_ID) return query
    val sanitizedTags = query.tags.filterNot(::isHiddenWallpaperApplicationTag).toSet()
    return if (sanitizedTags.size == query.tags.size) query else query.copy(tags = sanitizedTags)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun WorkshopFilters(
    query: WorkshopQuery,
    tags: List<WorkshopTag>,
    dismiss: () -> Unit,
    appId: Int = 0,
    apply: (WorkshopQuery) -> Unit
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val scope = rememberCoroutineScope()
    val activeLocale = remember(configuration) { configuration.locales[0] ?: Locale.getDefault() }
    val isZh = remember(activeLocale) { activeLocale.language.equals("zh", ignoreCase = true) }
    val provider = rememberSteamTranslationProvider()
    val targetLanguage = rememberSteamTranslationTargetLanguage()
    val translationEnabled = provider != SteamTranslationProvider.DISABLED
    val failedToast = stringResource(R.string.steam_translate_failed)
    var draft by remember(query, appId) { mutableStateOf(sanitizeWorkshopDraft(query, appId)) }

    val filteredTags = remember(tags, appId) {
        if (appId == WALLPAPER_ENGINE_APP_ID) {
            tags.filterNot { tag ->
                isHiddenWallpaperApplicationTag(tag.value) ||
                    isHiddenWallpaperApplicationTag(tag.label)
            }
        } else {
            tags
        }
    }
    var translatedLabels by remember(filteredTags, provider, targetLanguage) {
        mutableStateOf<Map<String, String>>(emptyMap())
    }
    var translating by remember(filteredTags, provider, targetLanguage) { mutableStateOf(false) }
    var translateJob by remember { mutableStateOf<Job?>(null) }
    LaunchedEffect(filteredTags, provider, targetLanguage) {
        translateJob?.cancel()
        translateJob = null
        translating = false
    }

    ModalBottomSheet(onDismissRequest = dismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.workshop_filters), style = MaterialTheme.typography.titleLarge)
                if (translationEnabled && filteredTags.isNotEmpty()) {
                    TextButton(
                        enabled = !translating,
                        onClick = {
                            if (translatedLabels.isNotEmpty()) {
                                translatedLabels = emptyMap()
                            } else {
                                translating = true
                                val texts = (filteredTags.map { it.label } + filteredTags.map { it.group })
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
            Text(stringResource(R.string.workshop_sort), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WorkshopSort.entries.filter { !draft.subscribedOnly || it != WorkshopSort.POPULAR }.forEach { sort ->
                    FilterChip(selected = draft.sort == sort, onClick = { draft = draft.copy(sort = sort) }, label = {
                        Text(stringResource(when (sort) {
                            WorkshopSort.POPULAR -> R.string.workshop_popular
                            WorkshopSort.MOST_SUBSCRIBED -> R.string.workshop_most_subscribed
                            WorkshopSort.NEWEST -> R.string.workshop_newest
                            WorkshopSort.UPDATED -> R.string.workshop_updated
                        }))
                    })
                }
            }
            if (draft.sort == WorkshopSort.POPULAR && !draft.subscribedOnly) {
                Text(stringResource(R.string.workshop_period), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1 to R.string.workshop_day, 7 to R.string.workshop_week, 30 to R.string.workshop_month, -1 to R.string.workshop_all_time).forEach { (days, label) ->
                        FilterChip(selected = draft.days == days, onClick = { draft = draft.copy(days = days) }, label = { Text(stringResource(label)) })
                    }
                }
            }
            Text(stringResource(R.string.workshop_tags), style = MaterialTheme.typography.titleSmall)
            if (filteredTags.isEmpty()) Text(stringResource(R.string.workshop_no_tags))
            filteredTags.groupBy { it.group }.forEach { (group, values) ->
                if (group.isNotBlank()) {
                    val groupLabel = translatedLabels[group]
                        ?: if (appId == WALLPAPER_ENGINE_APP_ID && isZh) localizeWallpaperEngineGroup(group) else group
                    Text(groupLabel, style = MaterialTheme.typography.labelLarge)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    values.forEach { tag ->
                        val displayLabel = translatedLabels[tag.label]
                            ?: if (appId == WALLPAPER_ENGINE_APP_ID && isZh) localizeWallpaperEngineTag(tag.value, tag.label) else tag.label
                        FilterChip(selected = tag.value in draft.tags, onClick = {
                            draft = draft.copy(tags = if (tag.value in draft.tags) draft.tags - tag.value else draft.tags + tag.value)
                        }, label = { Text(displayLabel) })
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = {
                draft = WorkshopQuery(
                    search = query.search,
                    subscribedOnly = query.subscribedOnly,
                    sort = if (query.subscribedOnly) WorkshopSort.UPDATED else WorkshopSort.POPULAR
                )
            }) { Text(stringResource(R.string.workshop_reset)) }
            Button(onClick = { apply(sanitizeWorkshopDraft(draft, appId)) }) {
                Text(stringResource(R.string.workshop_apply))
            }
        }
    }
}

private fun localizeWallpaperEngineGroup(group: String): String =
    WALLPAPER_ENGINE_GROUPS_ZH[group.trim().lowercase(Locale.US)] ?: group

private fun localizeWallpaperEngineTag(value: String, fallback: String): String =
    WALLPAPER_ENGINE_TAGS_ZH[value.trim().lowercase(Locale.US)]
        ?: WALLPAPER_ENGINE_TAGS_ZH[fallback.trim().lowercase(Locale.US)]
        ?: fallback

private val WALLPAPER_ENGINE_GROUPS_ZH = mapOf(
    "type" to "类型",
    "age rating" to "年龄分级",
    "resolution" to "分辨率",
    "genre" to "风格分类",
    "script type" to "脚本类型",
    "asset type" to "资源类型",
    "asset genre" to "资源分类",
    "misc" to "其他特性",
    "tags" to "标签"
)

private val WALLPAPER_ENGINE_TAGS_ZH = mapOf(
    "scene" to "场景",
    "video" to "视频",
    "web" to "网页",
    "preset" to "预设",
    "everyone" to "全年龄",
    "questionable" to "家长指导",
    "mature" to "成人级",
    "abstract" to "抽象",
    "animal" to "动物",
    "anime" to "动漫",
    "cartoon" to "卡通",
    "cgi" to "CG 渲染",
    "cyberpunk" to "赛博朋克",
    "fantasy" to "奇幻",
    "game" to "游戏",
    "girls" to "女性角色",
    "guys" to "男性角色",
    "landscape" to "风景",
    "medieval" to "中世纪",
    "memes" to "梗图",
    "mmd" to "MMD",
    "music" to "音乐",
    "nature" to "自然",
    "pixel art" to "像素艺术",
    "relaxing" to "放松舒缓",
    "retro" to "复古",
    "sci-fi" to "科幻",
    "sports" to "体育",
    "technology" to "科技",
    "television" to "影视",
    "vehicle" to "载具",
    "unspecified" to "未分类",
    "standard definition" to "标清",
    "dynamic resolution" to "动态分辨率",
    "other resolution" to "其他分辨率",
    "dual monitor" to "双屏",
    "triple monitor" to "三屏",
    "ultrawide" to "超宽屏",
    "portrait" to "竖屏",
    "audio responsive" to "音频响应",
    "customizable" to "可自定义",
    "approved" to "官方精选",
    "media integration" to "媒体联动",
    "particle" to "粒子",
    "model" to "模型",
    "shader" to "着色器",
    "effect" to "特效",
    "sound" to "音效",
    "image" to "图片",
    "texture" to "贴图"
)
