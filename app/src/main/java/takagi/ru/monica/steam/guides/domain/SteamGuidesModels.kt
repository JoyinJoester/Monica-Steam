package takagi.ru.monica.steam.guides.domain

enum class SteamGuidesSort(val queryParam: String) {
    TOP_RATED("toprated"),
    POPULAR("trend"),
    RECENT("mostrecent")
}

data class SteamGuideSummary(
    val id: String,
    val title: String,
    val description: String,
    val author: String,
    val thumbnailUrl: String,
    val ratingText: String,
    val url: String
)

data class SteamGuideSection(
    val id: String,
    val title: String,
    val body: String,
    val imageUrls: List<String> = emptyList()
)

data class SteamGuideDetail(
    val id: String,
    val title: String,
    val author: String,
    val description: String,
    val thumbnailUrl: String,
    val sections: List<SteamGuideSection>,
    val url: String
)

data class SteamGuidesPage(
    val items: List<SteamGuideSummary>,
    val page: Int,
    val hasMore: Boolean
)
