package com.sivozdraw.mobileSoftwarePr1.navigation

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import com.google.accompanist.navigation.animation.AnimatedNavHost
import com.google.accompanist.navigation.animation.composable
import com.google.accompanist.navigation.animation.rememberAnimatedNavController
import com.sivozdraw.mobileSoftwarePr1.screens.*

sealed class Route(val path: String) {
    data object Page1 : Route("page1")
    data object Page2 : Route("page2")
    data object Page3 : Route("page3")
    data object Page4 : Route("page4")
    data object Page5 : Route("page5")
    data object Page6 : Route("page6")
}
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AppNavGraph() {
    val navController = rememberAnimatedNavController()

    val onNavigate: (Route) -> Unit = { route ->
        navController.navigate(route.path) {
            // щоб не плодити копії одного й того ж екрану
            launchSingleTop = true
        }
    }

    AnimatedNavHost(
        navController = navController,
        startDestination = Route.Page1.path,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) {

        composable(Route.Page1.path) { Pr1(onNavigate = onNavigate) }
        composable(Route.Page2.path) { Pr2(onNavigate = onNavigate) }
        composable(Route.Page3.path) { Pr3(onNavigate = onNavigate) }
        composable(Route.Page4.path) { Pr4(onNavigate = onNavigate) }
        composable(Route.Page5.path) { Pr5(onNavigate = onNavigate) }
        composable(Route.Page6.path) { Pr6(onNavigate = onNavigate) }
    }
}