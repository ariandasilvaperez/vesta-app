package com.vesta.app.ui.util

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.vesta.app.data.model.AppLanguage
import java.text.SimpleDateFormat
import java.util.Locale

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.EN }

@Composable
fun appLocale(): Locale = Locale.forLanguageTag(LocalAppLanguage.current.tag)

fun formatDueDateDisplay(dueDateIso: String, locale: Locale): String = try {
    SimpleDateFormat("MMM d, yyyy", locale).format(
        SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dueDateIso)!!
    )
} catch (_: Exception) {
    dueDateIso
}

/**
 * Overrides Compose locale so [stringResource] picks the chosen language without activity recreate.
 */
@Composable
fun ProvideAppLocale(
    language: AppLanguage,
    content: @Composable () -> Unit
) {
    val baseContext = LocalContext.current
    val locale = remember(language) { Locale.forLanguageTag(language.tag) }
    val localizedContext = remember(baseContext, locale) {
        val config = Configuration(baseContext.resources.configuration)
        config.setLocale(locale)
        baseContext.createConfigurationContext(config)
    }
    val configuration = localizedContext.resources.configuration
    CompositionLocalProvider(
        LocalAppLanguage provides language,
        LocalContext provides localizedContext,
        LocalConfiguration provides configuration,
    ) {
        content()
    }
}
