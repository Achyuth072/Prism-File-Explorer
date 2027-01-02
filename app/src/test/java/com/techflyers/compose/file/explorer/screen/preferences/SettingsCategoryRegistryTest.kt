package com.techflyers.compose.file.explorer.screen.preferences

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsCategoryRegistryTest {

    @Test
    fun categories_containExpectedIdsWithoutOrphanedFileSecurity() {
        val ids = SettingsCategoryRegistry.categories.map { it.id }
        assertEquals(
            listOf(
                "appearance",
                "file_list",
                "file_operation",
                "behavior",
                "viewers_media",
                "plugins_engines",
                "shizuku",
                "recent_files",
                "text_editor",
                "terminal",
                "app_info",
                "about"
            ),
            ids
        )
        assertFalse(ids.contains("file_security"))
        assertEquals(ids, SettingsCategoryRegistry.indexGroups.flatten())
    }

    @Test
    fun categories_haveNonBlankSummariesAndUniqueIcons() {
        val categories = SettingsCategoryRegistry.categories
        assertTrue(categories.all { it.title.isNotBlank() && it.summary.isNotBlank() })

        val icons = categories.map { it.icon }
        assertEquals(categories.size, icons.distinct().size)

        val backupRestore = SettingsCategoryRegistry.findById("app_info")
        val behavior = SettingsCategoryRegistry.findById("behavior")
        assertNotNull(backupRestore)
        assertNotNull(behavior)
        assertNotEquals(behavior?.icon, backupRestore?.icon)
    }

    @Test
    fun resolveCategoryId_fallsBackToDefaultForUnknownOrOrphanedIds() {
        assertEquals("terminal", SettingsCategoryRegistry.resolveCategoryId("terminal"))
        assertEquals("appearance", SettingsCategoryRegistry.resolveCategoryId(""))
        assertEquals("appearance", SettingsCategoryRegistry.resolveCategoryId("file_security"))
        assertNull(SettingsCategoryRegistry.findById("file_security"))
    }

    @Test
    fun search_matchesAcrossCategoriesAndGroupsResults() {
        val results = SettingsCategoryRegistry.search("theme")
        val ids = results.map { it.category.id }
        assertTrue(ids.contains("appearance"))
        assertTrue(ids.contains("text_editor"))
        assertTrue(results.all { it.titleMatched || it.matchedItems.isNotEmpty() || it.summaryMatched })
    }

    @Test
    fun search_matchesItemLabelsCaseInsensitively() {
        val results = SettingsCategoryRegistry.search("LIBVLC")
        assertEquals(listOf("plugins_engines"), results.map { it.category.id })
        assertFalse(results.first().titleMatched)
        assertTrue(results.first().matchedItems.any { it.contains("LibVLC", ignoreCase = true) })
    }

    @Test
    fun search_routesExtractedCategoriesAndRemainingBehaviorCorrectly() {
        val viewerResults = SettingsCategoryRegistry.search("Media Decoder Mode")
        assertEquals(listOf("viewers_media"), viewerResults.map { it.category.id })

        val pluginResults = SettingsCategoryRegistry.search("Companion Plugins")
        assertEquals(listOf("plugins_engines"), pluginResults.map { it.category.id })

        val ocrResults = SettingsCategoryRegistry.search("OCR")
        assertEquals(listOf("behavior"), ocrResults.map { it.category.id })

        val appearanceSubheader = SettingsCategoryRegistry.search("Dates & Formatting")
        assertEquals(listOf("appearance"), appearanceSubheader.map { it.category.id })
    }

    @Test
    fun buildCategories_scopesRuntimeEngineSearchItemsByDistributionCapability() {
        val githubCategories = SettingsCategoryRegistry.buildCategories(allowRuntimeEngineDownload = true)
        val storeCategories = SettingsCategoryRegistry.buildCategories(allowRuntimeEngineDownload = false)

        assertEquals(
            listOf("plugins_engines"),
            SettingsCategoryRegistry.search("On-Demand Engines", source = githubCategories).map { it.category.id }
        )
        assertTrue(SettingsCategoryRegistry.search("Engines & Fallbacks", source = githubCategories).isEmpty())
        assertEquals(
            listOf("plugins_engines"),
            SettingsCategoryRegistry.search("Reset LibreOffice Engine", source = githubCategories).map { it.category.id }
        )

        assertEquals(
            listOf("plugins_engines"),
            SettingsCategoryRegistry.search("Engines & Fallbacks", source = storeCategories).map { it.category.id }
        )
        assertTrue(SettingsCategoryRegistry.search("On-Demand Engines", source = storeCategories).isEmpty())
        assertTrue(SettingsCategoryRegistry.search("Reset LibreOffice Engine", source = storeCategories).isEmpty())
    }

    @Test
    fun buildCategories_scopesUpdatesSearchItemToGithubDistribution() {
        val githubCategories = SettingsCategoryRegistry.buildCategories(
            allowRuntimeEngineDownload = true,
            isGithubDistribution = true,
        )
        val storeCategories = SettingsCategoryRegistry.buildCategories(
            allowRuntimeEngineDownload = false,
            isGithubDistribution = false,
        )

        assertEquals(
            listOf("about"),
            SettingsCategoryRegistry.search("Check for Updates", source = githubCategories).map { it.category.id }
        )
        assertTrue(SettingsCategoryRegistry.search("Check for Updates", source = storeCategories).isEmpty())
        assertFalse(storeCategories.first { it.id == "about" }.summary.contains("Updates", ignoreCase = true))
    }

    @Test
    fun search_findsCustomizeToolbarLabelsAndUsesGlossarySearchTerms() {
        assertEquals(
            listOf("appearance"),
            SettingsCategoryRegistry.search("Customize top toolbar").map { it.category.id }
        )
        assertEquals(
            listOf("appearance"),
            SettingsCategoryRegistry.search("Customize bottom toolbar").map { it.category.id }
        )
        assertEquals(
            listOf("behavior"),
            SettingsCategoryRegistry.search("Semantic Search").map { it.category.id }
        )
        assertTrue(SettingsCategoryRegistry.search("AI search").isEmpty())
    }

    @Test
    fun search_returnsEmptyListWhenNothingMatches() {
        val results = SettingsCategoryRegistry.search("zzzz_no_matching_setting_999")
        assertTrue(results.isEmpty())
    }

    @Test
    fun search_blankQueryReturnsAllCategoriesAsTitleMatched() {
        val results = SettingsCategoryRegistry.search("   ")
        assertEquals(SettingsCategoryRegistry.categories.size, results.size)
        assertTrue(results.all { it.titleMatched })
    }
}
