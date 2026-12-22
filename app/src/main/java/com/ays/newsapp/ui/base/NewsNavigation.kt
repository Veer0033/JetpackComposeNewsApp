package com.ays.newsapp.ui.base

import android.widget.Toast
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.ays.newsapp.R
import com.ays.newsapp.common.util.NavigationUtil.navigateSingleTopTo
import com.ays.newsapp.common.util.NavigationUtil.navigateToCountryScreen
import com.ays.newsapp.common.util.NavigationUtil.navigateToLanguageScreen
import com.ays.newsapp.common.util.NavigationUtil.navigateToSourceScreen
import com.ays.newsapp.common.util.ValidationUtil.checkIfValidArgNews
import com.ays.newsapp.data.database.entity.Article
import com.ays.newsapp.ui.screens.ArticleScreen
import com.ays.newsapp.ui.screens.CountryScreen
import com.ays.newsapp.ui.screens.LanguageScreen
import com.ays.newsapp.ui.screens.NewsScreen
import com.ays.newsapp.ui.screens.NewsScreenPaging
import com.ays.newsapp.ui.screens.SavedScreen
import com.ays.newsapp.ui.screens.SearchScreen
import com.ays.newsapp.ui.screens.SourceScreen
import kotlin.reflect.typeOf

/**
 * @author Omkar Veer
 * Created date : 28/08/24
 */

/** True when this destination, or one of its parents, is the destination for [tab]. */
private fun NavDestination?.isCurrent(tab: TabDestination<*>): Boolean =
    this?.hierarchy?.any { it.hasRoute(tab.routeClass) } == true

/** True when this destination is exactly of type [T]. */
private inline fun <reified T : Any> NavDestination?.isAt(): Boolean =
    this?.hasRoute<T>() == true

/**
 * News nav host
 *
 */
@Composable
fun NewsNavHost() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentScreen =
        bottomBarScreens.find { currentDestination.isCurrent(it) } ?: bottomBarScreens.first()

    Scaffold(
        topBar = {
            NewsTopBar {
                val destination = navController.currentBackStackEntry?.destination
                if (destination.isAt<NewsArticle>()
                    || destination.isAt<FilterNews>()
                    || destination.isAt<TopNews>()
                ) {
                    navController.popBackStack()
                } else {
                    navigateSingleTopTo(TopNews(), navController)
                }
            }
        },
        bottomBar = {
            NewsBottomNavigation(
                currentScreen = currentScreen
            ) {
                navigateSingleTopTo(it.route, navController)
            }
        }
    ) {
        NewsNavHost(
            modifier = Modifier.padding(it),
            navController = navController
        )
    }

}

/**
 * News top bar
 *
 * @param onBackClicked
 * @receiver
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsTopBar(onBackClicked: () -> Unit) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.primary,
        ),
        title = {
            Text(stringResource(id = R.string.app_name))
        },
        navigationIcon = {
            IconButton(onClick = { onBackClicked() }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null
                )
            }
        }
    )
}

@Composable
private fun NewsNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController
) {
    NavHost(
        navController = navController,
        startDestination = TopNews(),
        modifier = modifier
    ) {
        composable<TopNews> { backStackEntry ->
            val filter = backStackEntry.toRoute<TopNews>()

            if (checkIfValidArgNews(filter.country) || checkIfValidArgNews(filter.language) ||
                checkIfValidArgNews(filter.source)
            ) {
                NewsScreen { article ->
                    navigateToArticleScreen(article, navController)
                }
            } else {
                NewsScreenPaging { article ->
                    navigateToArticleScreen(article, navController)
                }
            }
        }
        composable<FilterNews> {
            FilterNavHost(parentNavController = navController)
        }
        composable<SavedNews> {
            SavedScreen {
                navigateToArticleScreen(it, navController)
            }
        }
        composable<SearchNews> {
            SearchScreen(
                backPressed = {
                    navigateSingleTopTo(TopNews(), navController)
                }
            ) {
                navigateToArticleScreen(it, navController)
            }
        }
        composable<NewsArticle>(
            typeMap = mapOf(typeOf<Article>() to ArticleNavType)
        ) { backStackEntry ->
            ArticleScreen(
                article = backStackEntry.toRoute<NewsArticle>().article
            )
        }
    }
}


/**
 * News bottom navigation
 *
 * @param currentScreen
 * @param onIconSelected
 * @receiver
 */
@Composable
fun NewsBottomNavigation(
    currentScreen: TabDestination<*>,
    onIconSelected: (TabDestination<*>) -> Unit
) {
    NavigationBar {
        bottomBarScreens.forEach { screen ->
            NavigationBarItem(
                selected = screen == currentScreen,
                label = {
                    Text(text = stringResource(id = screen.labelRes))
                },
                icon = {
                    Icon(painter = painterResource(id = screen.iconRes), null)
                },
                onClick = {
                    onIconSelected.invoke(screen)
                }
            )
        }
    }
}

private fun navigateToArticleScreen(
    it: Article,
    navController: NavHostController
) {
    navController.navigate(NewsArticle(it)) {
        launchSingleTop = true
    }
}

/**
 * Filter nav host
 *
 * @param parentNavController
 */
@Composable
fun FilterNavHost(
    parentNavController: NavHostController
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentScreen =
        filterScreens.find { currentDestination.isCurrent(it) } ?: filterScreens.first()

    Scaffold(
        topBar = {
            FilterNavigation(
                currentScreen = currentScreen
            ) {
                navigateSingleTopTo(it.route, navController)
            }
        }
    ) {
        FilterNavHost(
            navController = navController,
            parentNavController = parentNavController,
            modifier = Modifier.padding(it)
        )
    }
}

@Composable
fun FilterNavHost(
    navController: NavHostController,
    parentNavController: NavHostController,
    modifier: Modifier = Modifier
) {
    val mContext = LocalContext.current
    val notAvailableMessage = stringResource(id = R.string.news_not_available)

    NavHost(
        navController = navController,
        startDestination = CountryFilter,
        modifier = modifier
    ) {
        composable<CountryFilter> {
            CountryScreen {
                navigateToCountryScreen(it.code, parentNavController)
            }
        }
        composable<LanguageFilter> {
            LanguageScreen {
                navigateToLanguageScreen(it.code, parentNavController)
            }
        }
        composable<SourceFilter> {
            SourceScreen {
                if (it.id != null) {
                    navigateToSourceScreen(it.id, parentNavController)
                } else {
                    Toast.makeText(
                        mContext,
                        notAvailableMessage,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}

@Composable
fun FilterNavigation(
    currentScreen: TabDestination<*>,
    onIconSelected: (TabDestination<*>) -> Unit
) {
    NavigationBar {
        filterScreens.forEach { screen ->
            NavigationBarItem(
                selected = screen == currentScreen,
                label = {
                    Text(text = stringResource(id = screen.labelRes))
                },
                icon = {
                    Icon(painter = painterResource(id = screen.iconRes), null)
                },
                onClick = {
                    onIconSelected.invoke(screen)
                }
            )
        }
    }
}
