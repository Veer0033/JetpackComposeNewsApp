package com.ays.newsapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ays.newsapp.data.database.entity.Article
import com.ays.newsapp.data.database.entity.Source
import com.ays.newsapp.ui.NewsActivity
import com.ays.newsapp.ui.base.ArticleNavType
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Launches the real [NewsActivity] with its real navigation graph.
 *
 * The component tests in NewsScreenTest never start the activity, so a navigation graph that
 * crashes at launch (for example a start destination with required arguments) passes
 * them all. These tests close that gap.
 */
@RunWith(AndroidJUnit4::class)
class AppLaunchTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<NewsActivity>()

    private fun text(id: Int) = composeTestRule.activity.resources.getString(id)

    @Test
    fun launch_showsAllBottomNavigationTabs() {
        listOf(R.string.news, R.string.filter, R.string.saved, R.string.search).forEach {
            composeTestRule.onNodeWithText(text(it)).assertIsDisplayed()
        }
    }

    @Test
    fun filterTab_showsCountryLanguageAndSource() {
        composeTestRule.onNodeWithText(text(R.string.filter)).performClick()

        listOf(R.string.country, R.string.language, R.string.source).forEach {
            composeTestRule.onNodeWithText(text(it)).assertIsDisplayed()
        }
    }

    @Test
    fun savedAndSearchTabs_open() {
        composeTestRule.onNodeWithText(text(R.string.saved)).performClick()
        composeTestRule.onNodeWithText(text(R.string.saved)).assertIsDisplayed()

        // "Search" is also the search field's placeholder, so the label matches twice here.
        composeTestRule.onNodeWithText(text(R.string.search)).performClick()
        composeTestRule.onAllNodesWithText(text(R.string.search)).onFirst().assertIsDisplayed()
    }

    @Test
    fun articleNavType_roundTripsTitlesWithSpecialCharacters() {
        val article = Article(
            source = Source(id = "bbc-news", name = "BBC News"),
            author = null,
            title = "Q&A: \"Is 100% /safe?\" #1 + more = ünï©ödé",
            description = "a b/c?d=e&f",
            url = "https://example.com/a?b=c&d=e#frag",
            urlToImage = null,
            publishedAt = "2026-12-22T10:00:00Z",
            content = null
        )

        val restored = ArticleNavType.parseValue(ArticleNavType.serializeAsValue(article))

        assertEquals(article, restored)
    }
}
