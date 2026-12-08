package takagi.ru.monica.steam.guides.data

import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import takagi.ru.monica.steam.guides.domain.SteamGuideDetail
import takagi.ru.monica.steam.guides.domain.SteamGuideSection
import takagi.ru.monica.steam.guides.domain.SteamGuideSummary
import takagi.ru.monica.steam.guides.domain.SteamGuidesPage

internal object SteamGuidesParser {
    private val GUIDE_ID_REGEX = Regex("[?&]id=(\\d+)")

    fun parseList(html: String, page: Int): SteamGuidesPage {
        require(html.isNotBlank()) { "Empty guides response" }
        val doc = Jsoup.parse(html)
        val nodes = doc.select("a.workshopItemCollection, .workshopItemCollection, .workshopItem")
        val seen = HashSet<String>()
        val items = mutableListOf<SteamGuideSummary>()
        for (node in nodes) {
            val href = node.attr("href").ifBlank {
                node.selectFirst("a[href*=filedetails]")?.attr("href").orEmpty()
            }
            val id = GUIDE_ID_REGEX.find(href)?.groupValues?.getOrNull(1)
                ?: node.attr("data-publishedfileid").takeIf { it.all(Char::isDigit) && it.isNotEmpty() }
                ?: continue
            if (!seen.add(id)) continue

            val title = node.selectFirst(".workshopItemTitle, .workshopItemCollectionTitle")
                ?.text()?.trim().orEmpty()
            if (title.isBlank()) continue
            val desc = node.selectFirst(".workshopItemShortDesc, .workshopItemDescription")
                ?.text()?.trim().orEmpty()
            val author = node.selectFirst(".workshopItemAuthorName a, .workshopItemAuthorName")
                ?.text()?.trim().orEmpty()
            val thumb = node.selectFirst("img.workshopItemPreviewImage, img")
                ?.attr("src")?.trim().orEmpty()
            val rating = node.selectFirst(".numRatings")
                ?.text()?.trim().orEmpty()

            items += SteamGuideSummary(
                id = id,
                title = title,
                description = desc,
                author = author,
                thumbnailUrl = thumb,
                ratingText = rating,
                url = "https://steamcommunity.com/sharedfiles/filedetails/?id=$id"
            )
        }
        check(items.isNotEmpty() || doc.selectFirst(".guides_browse_box, .guides_home_list_ctn") != null) {
            "Could not parse guides list"
        }
        val hasMore = doc.select(".workshopBrowsePagingControls a.pagebtn")
            .any { btn -> btn.text().contains(">") && !btn.hasClass("disabled") }
        return SteamGuidesPage(items = items, page = page, hasMore = hasMore)
    }

    fun parseDetail(html: String, guideId: String): SteamGuideDetail? {
        if (html.isBlank()) return null
        val doc = Jsoup.parse(html)
        val title = doc.selectFirst(".workshopItemTitle")?.text()?.trim().orEmpty()
        if (title.isBlank()) return null
        val author = doc.selectFirst(".creatorsBlock .friendBlockContent")
            ?.ownText()?.trim()
            ?.takeIf(String::isNotBlank)
            ?: doc.selectFirst(".workshopItemAuthorName a, .creatorsBlock a")?.text()?.trim().orEmpty()
        val description = doc.selectFirst(".guideTopDescription")?.let(::extractReadableText).orEmpty()
        val thumb = doc.selectFirst(".guidePreviewImage img, #previewImage, #previewImageMain")
            ?.attr("src")?.trim().orEmpty()

        val sectionNodes = doc.select(".subSection.detailBox, .subSection")
        val sections = sectionNodes.mapIndexedNotNull { index, el ->
            val secTitle = el.selectFirst(".subSectionTitle")?.text()?.trim().orEmpty()
            val descEl = el.selectFirst(".subSectionDesc")
            val body = descEl?.let(::extractReadableText).orEmpty()
            val images = descEl?.select("img[src]")
                ?.map { it.attr("src").trim() }
                ?.filter { it.startsWith("http://") || it.startsWith("https://") }
                ?.distinct()
                .orEmpty()
            if (secTitle.isBlank() && body.isBlank() && images.isEmpty()) null
            else SteamGuideSection(
                id = el.id().ifBlank { "section_$index" },
                title = secTitle,
                body = body,
                imageUrls = images
            )
        }

        val finalSections = if (sections.isNotEmpty()) {
            sections
        } else {
            val fallbackBody = doc.selectFirst("#highlightContent, .workshopItemDescription")
                ?.let(::extractReadableText).orEmpty()
            if (fallbackBody.isNotBlank()) {
                listOf(SteamGuideSection(id = "main", title = "", body = fallbackBody))
            } else emptyList()
        }

        return SteamGuideDetail(
            id = guideId,
            title = title,
            author = author,
            description = description,
            thumbnailUrl = thumb,
            sections = finalSections,
            url = "https://steamcommunity.com/sharedfiles/filedetails/?id=$guideId"
        )
    }

    private fun extractReadableText(element: Element): String {
        val clone = element.clone()
        clone.select("br").append("\\n")
        clone.select("p, div, li, h1, h2, h3, tr").prepend("\\n")
        return clone.text()
            .replace("\\n", "\n")
            .lines()
            .map(String::trim)
            .fold(StringBuilder()) { sb, line ->
                if (line.isBlank()) {
                    if (sb.isNotEmpty() && !sb.endsWith("\n\n")) sb.append('\n')
                } else {
                    if (sb.isNotEmpty() && !sb.endsWith("\n")) sb.append('\n')
                    sb.append(line).append('\n')
                }
                sb
            }
            .toString()
            .trim()
    }
}
