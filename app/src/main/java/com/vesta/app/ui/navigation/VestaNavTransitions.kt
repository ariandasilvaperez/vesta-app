package com.vesta.app.ui.navigation

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDeepLink
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable

const val NAV_FADE_MS = 550

fun AnimatedContentTransitionScope<NavBackStackEntry>.vestaFadeOut(): ExitTransition =
    fadeOut(
        animationSpec = tween(
            durationMillis = NAV_FADE_MS,
            easing = FastOutSlowInEasing
        ),
        targetAlpha = 0f
    )

/**
 * Fades screen content in on mount. NavHost [exitTransition] handles fade-out when leaving.
 */
@Composable
fun VestaScreenFadeIn(
    entry: NavBackStackEntry,
    content: @Composable () -> Unit
) {
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(entry.id) {
        alpha.snapTo(0f)
        alpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = NAV_FADE_MS,
                easing = FastOutSlowInEasing
            )
        )
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { this.alpha = alpha.value }
    ) {
        content()
    }
}

/**
 * [composable] with the same fade transition on every destination.
 */
fun NavGraphBuilder.vestaComposable(
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
    deepLinks: List<NavDeepLink> = emptyList(),
    content: @Composable AnimatedContentScope.(NavBackStackEntry) -> Unit
) {
    composable(
        route = route,
        arguments = arguments,
        deepLinks = deepLinks,
        enterTransition = { EnterTransition.None },
        exitTransition = { vestaFadeOut() },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { vestaFadeOut() },
        content = { entry ->
            VestaScreenFadeIn(entry = entry) {
                content(entry)
            }
        }
    )
}

/** Returns to dashboard with the same back animation as a single pop. */
fun NavHostController.popBackToDashboard(): Boolean =
    popBackStack(NavRoutes.Dashboard, inclusive = false)
