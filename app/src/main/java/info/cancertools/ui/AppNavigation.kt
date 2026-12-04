package info.cancertools.ui

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import info.cancertools.R
import info.cancertools.data.model.CtcaeVersion
import info.cancertools.ui.screens.AboutScreen
import info.cancertools.ui.screens.BookmarksScreen
import info.cancertools.ui.screens.CalculatorScreen
import info.cancertools.ui.screens.CancerDetailScreen
import info.cancertools.ui.screens.CancersListScreen
import info.cancertools.ui.screens.CtcaeCategoriesScreen
import info.cancertools.ui.screens.CtcaeDetailScreen
import info.cancertools.ui.screens.CtcaeEventsScreen
import info.cancertools.ui.screens.SettingsScreen
import info.cancertools.ui.screens.ZoneCancersScreen

private enum class TopLevelDest(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    CANCERS("cancers", "AJCC", Icons.Default.MedicalServices),
    CALCULATOR("calculator", "Calculator", Icons.Default.Calculate),
    CTCAE("ctcae", "CTCAE", Icons.Default.Science),
    BOOKMARKS("bookmarks", "Bookmarks", Icons.Default.Bookmark)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CancerStagingAppRoot(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val zones by viewModel.zones.collectAsStateWithLifecycle()
    val isLoadingCancers by viewModel.isLoadingCancers.collectAsStateWithLifecycle()
    val ctcaeCategories by viewModel.ctcaeCategories.collectAsStateWithLifecycle()
    val isLoadingCtcae by viewModel.isLoadingCtcae.collectAsStateWithLifecycle()
    val ctcaeVersion by viewModel.ctcaeVersion.collectAsStateWithLifecycle()
    val bookmarkedCancers by viewModel.bookmarkedCancers.collectAsStateWithLifecycle()
    val bookmarkedStages by viewModel.bookmarkedStages.collectAsStateWithLifecycle()
    val bookmarkedCtcae by viewModel.bookmarkedCtcae.collectAsStateWithLifecycle()

    val isTopLevel = TopLevelDest.entries.any { it.route == currentRoute }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        val navigateTopLevel: (TopLevelDest) -> Unit = { dest ->
            navController.navigate(dest.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        Scaffold(
            topBar = {
                if (isTopLevel) {
                    val (title, subtitle) = when (currentRoute) {
                        TopLevelDest.CANCERS.route -> "AJCC Staging" to "Cancer Staging Tools • Anatomical Atlas"
                        TopLevelDest.CALCULATOR.route -> "TNM Calculator" to "Cancer Staging Tools • Stage Engine"
                        TopLevelDest.CTCAE.route -> "CTCAE" to "Cancer Staging Tools • ${ctcaeVersion.displayName}"
                        TopLevelDest.BOOKMARKS.route -> "Bookmarks" to "Cancer Staging Tools • Saved Offline"
                        else -> "Cancer Staging Tools" to "Clinical Reference"
                    }
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            titleContentColor = Color.White,
                            actionIconContentColor = Color.White
                        ),
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = R.drawable.splash_ribbon_logo),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = subtitle,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFB5EBFF)
                                    )
                                }
                            }
                        },
                        actions = {
                            IconButton(onClick = { navController.navigate("settings") }) {
                                Icon(Icons.Default.Settings, contentDescription = "Settings")
                            }
                            IconButton(onClick = { navController.navigate("about") }) {
                                Icon(Icons.Default.Info, contentDescription = "About")
                            }
                        }
                    )
                }
            },
            bottomBar = {
                if (isTopLevel && !useNavRail) {
                    NavigationBar {
                        TopLevelDest.entries.forEach { dest ->
                            NavigationBarItem(
                                selected = currentRoute == dest.route,
                                onClick = { navigateTopLevel(dest) },
                                icon = { Icon(dest.icon, contentDescription = dest.label) },
                                label = { Text(dest.label) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTopLevel && useNavRail) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        Spacer(modifier = Modifier.weight(1f))
                        TopLevelDest.entries.forEach { dest ->
                            NavigationRailItem(
                                selected = currentRoute == dest.route,
                                onClick = { navigateTopLevel(dest) },
                                icon = { Icon(dest.icon, contentDescription = dest.label) },
                                label = { Text(dest.label) }
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = TopLevelDest.CANCERS.route,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) {
            composable(TopLevelDest.CANCERS.route) {
                CancersListScreen(
                    zones = zones,
                    isLoading = isLoadingCancers,
                    onZoneClick = { zone ->
                        navController.navigate("zone_cancers/${Uri.encode(zone.id)}")
                    },
                    onCancerClick = { cancer ->
                        navController.navigate("cancer_detail/${Uri.encode(cancer.name)}")
                    }
                )
            }

            composable(
                route = "zone_cancers/{zoneId}",
                arguments = listOf(navArgument("zoneId") { type = NavType.StringType })
            ) { entry ->
                val zoneId = Uri.decode(entry.arguments?.getString("zoneId").orEmpty())
                val zone = zones.firstOrNull { it.id == zoneId }
                if (zone != null) {
                    ZoneCancersScreen(
                        zone = zone,
                        onCancerClick = { cancer ->
                            navController.navigate("cancer_detail/${Uri.encode(cancer.name)}")
                        },
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            composable(
                route = "cancer_detail/{cancerName}",
                arguments = listOf(navArgument("cancerName") { type = NavType.StringType })
            ) { entry ->
                val cancerName = Uri.decode(entry.arguments?.getString("cancerName").orEmpty())
                val cancer = zones.flatMap { it.cancers }.firstOrNull { it.name == cancerName }
                if (cancer != null) {
                    val isBookmarked = bookmarkedCancers.any { it.cancerName == cancer.name }
                    CancerDetailScreen(
                        cancer = cancer,
                        isBookmarked = isBookmarked,
                        onToggleBookmark = { viewModel.toggleCancerBookmark(cancer, isBookmarked) },
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            composable(TopLevelDest.CALCULATOR.route) {
                CalculatorScreen(
                    zones = zones,
                    isLoading = isLoadingCancers,
                    bookmarkedStages = bookmarkedStages,
                    onToggleStageBookmark = { cancerName, result, isBookmarked ->
                        viewModel.toggleStageBookmark(cancerName, result, isBookmarked)
                    }
                )
            }

            composable(TopLevelDest.CTCAE.route) {
                CtcaeCategoriesScreen(
                    categories = ctcaeCategories,
                    currentVersion = ctcaeVersion,
                    isLoading = isLoadingCtcae,
                    onSelectVersion = { viewModel.setCtcaeVersion(it) },
                    onCategoryClick = { cat ->
                        navController.navigate("ctcae_events/${Uri.encode(cat.name)}")
                    },
                    onEventClick = { event ->
                        navController.navigate(
                            "ctcae_detail/${Uri.encode(event.socName)}/${Uri.encode(event.name)}"
                        )
                    }
                )
            }

            composable(
                route = "ctcae_events/{socName}",
                arguments = listOf(navArgument("socName") { type = NavType.StringType })
            ) { entry ->
                val socName = Uri.decode(entry.arguments?.getString("socName").orEmpty())
                val category = ctcaeCategories.firstOrNull { it.name == socName }
                if (category != null) {
                    CtcaeEventsScreen(
                        category = category,
                        onEventClick = { event ->
                            navController.navigate(
                                "ctcae_detail/${Uri.encode(event.socName)}/${Uri.encode(event.name)}"
                            )
                        },
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            composable(
                route = "ctcae_detail/{socName}/{eventName}",
                arguments = listOf(
                    navArgument("socName") { type = NavType.StringType },
                    navArgument("eventName") { type = NavType.StringType }
                )
            ) { entry ->
                val socName = Uri.decode(entry.arguments?.getString("socName").orEmpty())
                val eventName = Uri.decode(entry.arguments?.getString("eventName").orEmpty())
                val event = ctcaeCategories
                    .firstOrNull { it.name == socName }
                    ?.events
                    ?.firstOrNull { it.name == eventName }
                if (event != null) {
                    val isBookmarked = bookmarkedCtcae.any {
                        it.eventName == event.name && it.version == ctcaeVersion.rawName
                    }
                    CtcaeDetailScreen(
                        event = event,
                        version = ctcaeVersion,
                        isBookmarked = isBookmarked,
                        onToggleBookmark = {
                            viewModel.toggleCtcaeBookmark(event, ctcaeVersion, isBookmarked)
                        },
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            composable(TopLevelDest.BOOKMARKS.route) {
                BookmarksScreen(
                    bookmarkedCancers = bookmarkedCancers,
                    bookmarkedStages = bookmarkedStages,
                    bookmarkedCtcae = bookmarkedCtcae,
                    onOpenCancer = { name ->
                        navController.navigate("cancer_detail/${Uri.encode(name)}")
                    },
                    onRemoveCancer = { viewModel.removeCancerBookmark(it) },
                    onRemoveStage = { viewModel.removeStageBookmark(it) },
                    onOpenCtcae = { item ->
                        val targetVersion = CtcaeVersion.fromRawName(item.version)
                        if (targetVersion != ctcaeVersion) {
                            viewModel.setCtcaeVersion(targetVersion)
                        }
                        navController.navigate(
                            "ctcae_detail/${Uri.encode(item.socName)}/${Uri.encode(item.eventName)}"
                        )
                    },
                    onRemoveCtcae = { name, ver -> viewModel.removeCtcaeBookmark(name, ver) }
                )
            }

            composable("settings") {
                SettingsScreen(
                    currentCtcaeVersion = ctcaeVersion,
                    onSelectCtcaeVersion = { viewModel.setCtcaeVersion(it) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable("about") {
                AboutScreen(onBack = { navController.popBackStack() })
            }
        }
        }
    }
}
}
