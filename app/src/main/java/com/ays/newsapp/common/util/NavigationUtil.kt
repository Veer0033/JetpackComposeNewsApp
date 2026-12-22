package com.ays.newsapp.common.util

import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import com.ays.newsapp.ui.base.TopNews

/**
 * @author Omkar Veer
 * Created date : 28/08/24
 */
object NavigationUtil {

    /**
     * Navigate to a top-level [route] (any @Serializable destination) without stacking copies.
     */
    fun <T : Any> navigateSingleTopTo(
        route: T,
        navController: NavHostController
    ) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id)
            launchSingleTop = true
        }
    }

    fun navigateToCountryScreen(
        countryId: String,
        navController: NavHostController
    ) {
        navController.navigate(TopNews(country = countryId)) {
            launchSingleTop = true
        }
    }

    fun navigateToLanguageScreen(
        languageId: String,
        navController: NavHostController
    ) {
        navController.navigate(TopNews(language = languageId)) {
            launchSingleTop = true
        }
    }

    fun navigateToSourceScreen(
        sourceId: String,
        navController: NavHostController
    ) {
        navController.navigate(TopNews(source = sourceId)) {
            launchSingleTop = true
        }
    }
}
