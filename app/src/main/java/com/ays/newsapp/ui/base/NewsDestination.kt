package com.ays.newsapp.ui.base

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.ays.newsapp.R
import com.ays.newsapp.data.database.entity.Article
import kotlinx.serialization.Serializable
import kotlin.reflect.KClass

/**
 * Type-safe navigation destinations.
 *
 * Each destination is a @Serializable type, so arguments are checked at compile time
 * and there are no route strings or "{placeholder}" values to keep in sync.
 *
 * The property names of [TopNews] are also the SavedStateHandle keys that
 * [com.ays.newsapp.ui.viewmodels.NewsViewModel] reads.
 */

/** Top headlines. With no filter set the paged feed is shown. */
@Serializable
data class TopNews(
    val country: String? = null,
    val language: String? = null,
    val source: String? = null
)

@Serializable
object FilterNews

@Serializable
object SavedNews

@Serializable
object SearchNews

@Serializable
data class NewsArticle(val article: Article)

/** Destinations of the nested filter graph. */
@Serializable
object CountryFilter

@Serializable
object LanguageFilter

@Serializable
object SourceFilter

/**
 * A destination shown as a tab, with its label and icon.
 *
 * @property route the instance used to navigate
 * @property routeClass the type used to detect whether this tab is the current destination
 */
class TabDestination<T : Any>(
    val route: T,
    val routeClass: KClass<T>,
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int
)

val bottomBarScreens: List<TabDestination<*>> = listOf(
    TabDestination(TopNews(), TopNews::class, R.string.news, R.drawable.ic_news),
    TabDestination(FilterNews, FilterNews::class, R.string.filter, R.drawable.ic_filter),
    TabDestination(SavedNews, SavedNews::class, R.string.saved, R.drawable.ic_save),
    TabDestination(SearchNews, SearchNews::class, R.string.search, R.drawable.ic_search)
)

val filterScreens: List<TabDestination<*>> = listOf(
    TabDestination(CountryFilter, CountryFilter::class, R.string.country, R.drawable.ic_country),
    TabDestination(LanguageFilter, LanguageFilter::class, R.string.language, R.drawable.ic_language),
    TabDestination(SourceFilter, SourceFilter::class, R.string.source, R.drawable.ic_source)
)
