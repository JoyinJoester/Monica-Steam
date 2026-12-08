package takagi.ru.monica.steam.guides

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import takagi.ru.monica.steam.guides.data.SteamGuidesParser

class SteamGuidesParserTest {

    @Test(expected = IllegalStateException::class)
    fun unrelatedHtmlDoesNotLookLikeAnEmptyGuidesList() {
        SteamGuidesParser.parseList("<html><body>Temporarily unavailable</body></html>", 1)
    }

    @Test
    fun realBrowseStructureKeepsOneCardAndRecognisesEndOfPagination() {
        val html = """
            <div class="guides_browse_box">
              <div class="workshopItemCollectionContainer">
                <a class="workshopItemCollection" href="/sharedfiles/filedetails/?id=123">
                  <div class="workshopItem"><img class="workshopItemPreviewImage" src="https://example.invalid/guide.png"></div>
                  <div class="workshopItemDetails"><div class="workshopItemTitle">Synthetic guide</div>
                    <div class="workshopItemAuthorLine">by <span class="workshopItemAuthorName">Author</span></div>
                  </div>
                </a>
              </div>
              <div class="workshopBrowsePagingControls"><a class="pagebtn" href="?p=1">&lt;</a><span class="pagebtn disabled">&gt;</span></div>
            </div>
        """.trimIndent()
        val page = SteamGuidesParser.parseList(html, 2)
        assertEquals(1, page.items.size)
        assertEquals("Author", page.items.single().author)
        assertEquals(false, page.hasMore)
        assertTrue(SteamGuidesParser.parseList("<div class='guides_browse_box'></div>", 1).items.isEmpty())
    }

    @Test
    fun parseList_extractsGuideCardsAndNextPageFlag() {
        val html = """
            <html>
              <body>
                <a class="workshopItemCollection" href="https://steamcommunity.com/sharedfiles/filedetails/?id=123456">
                  <img class="workshopItemPreviewImage" src="https://cdn.example.com/g1.jpg" />
                  <div class="workshopItemTitle">100% Achievement Guide</div>
                  <div class="workshopItemShortDesc">Step-by-step walkthrough.</div>
                  <div class="workshopItemAuthorName">AuthorOne</div>
                  <div class="numRatings">42 ratings</div>
                </a>
                <div class="workshopBrowsePagingControls">
                  <a class="pagebtn" href="?p=2">&gt;</a>
                </div>
              </body>
            </html>
        """.trimIndent()

        val page = SteamGuidesParser.parseList(html, 1)
        assertEquals(1, page.items.size)
        assertEquals("123456", page.items[0].id)
        assertEquals("100% Achievement Guide", page.items[0].title)
        assertEquals("AuthorOne", page.items[0].author)
        assertTrue(page.hasMore)
    }

    @Test
    fun parseDetail_extractsSectionsAndImages() {
        val html = """
            <html>
              <body>
                <div class="workshopItemTitle">Starter Guide</div>
                <div class="guideTopDescription">Intro summary text.</div>
                <div class="subSection detailBox" id="sec_1">
                  <div class="subSectionTitle">Chapter 1</div>
                  <div class="subSectionDesc">
                    First paragraph.<br>Second line.
                    <img src="https://cdn.example.com/map.png" />
                  </div>
                </div>
              </body>
            </html>
        """.trimIndent()

        val detail = SteamGuidesParser.parseDetail(html, "123456")
        assertNotNull(detail)
        assertEquals("Starter Guide", detail!!.title)
        assertEquals("Intro summary text.", detail.description)
        assertEquals(1, detail.sections.size)
        assertEquals("Chapter 1", detail.sections[0].title)
        assertTrue(detail.sections[0].body.contains("First paragraph."))
        assertEquals(listOf("https://cdn.example.com/map.png"), detail.sections[0].imageUrls)
    }
}
