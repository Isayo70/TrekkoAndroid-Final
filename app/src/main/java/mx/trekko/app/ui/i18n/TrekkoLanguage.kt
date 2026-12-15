package mx.trekko.app.ui.i18n

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import mx.trekko.app.R
import java.util.Locale

enum class AppLanguage(val code: String) {
    ES("es"),
    EN("en");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ES
    }
}

private const val PREFS_NAME = "trekko_prefs"
private const val KEY_LANGUAGE = "app_language"

data class AppLanguageController(
    val language: AppLanguage,
    val setLanguage: (AppLanguage) -> Unit
)

val LocalAppLanguage = compositionLocalOf<AppLanguageController> {
    error("LocalAppLanguage no fue inicializado. Envuelve tu app con ProvideTrekkoLanguage.")
}

val LocalTrekkoResources = staticCompositionLocalOf<Resources> {
    error("LocalTrekkoResources no fue inicializado.")
}

@Composable
fun ProvideTrekkoLanguage(
    content: @Composable () -> Unit
) {
    val baseContext = LocalContext.current
    val baseConfiguration = LocalConfiguration.current
    val prefs = remember(baseContext) {
        baseContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    var currentLanguage by remember {
        mutableStateOf(AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, "es")))
    }

    val localizedResources = remember(currentLanguage, baseContext, baseConfiguration) {
        val locale = Locale.forLanguageTag(currentLanguage.code)
        val config = Configuration(baseConfiguration).apply {
            setLocale(locale)
        }
        baseContext.createConfigurationContext(config).resources
    }

    val controller = remember(currentLanguage) {
        AppLanguageController(
            language = currentLanguage,
            setLanguage = { newLang ->
                currentLanguage = newLang
                prefs.edit().putString(KEY_LANGUAGE, newLang.code).apply()
            }
        )
    }

    CompositionLocalProvider(
        LocalAppLanguage provides controller,
        LocalTrekkoResources provides localizedResources
    ) {
        content()
    }
}

@Composable
fun t(@StringRes id: Int, vararg formatArgs: Any): String {
    val resources = LocalTrekkoResources.current
    return if (formatArgs.isEmpty()) {
        resources.getString(id)
    } else {
        resources.getString(id, *formatArgs)
    }
}

@Composable
fun LanguageSelectorCard(modifier: Modifier = Modifier) {
    val controller = LocalAppLanguage.current
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = t(R.string.lang_title),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = t(R.string.lang_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = controller.language == AppLanguage.ES,
                    onClick = { controller.setLanguage(AppLanguage.ES) },
                    label = { Text(t(R.string.lang_es)) }
                )
                FilterChip(
                    selected = controller.language == AppLanguage.EN,
                    onClick = { controller.setLanguage(AppLanguage.EN) },
                    label = { Text(t(R.string.lang_en)) }
                )
            }
        }
    }
}

@Composable
fun LanguageToggleChip(modifier: Modifier = Modifier) {
    val controller = LocalAppLanguage.current
    val nextLang = if (controller.language == AppLanguage.ES) AppLanguage.EN else AppLanguage.ES
    FilterChip(
        modifier = modifier,
        selected = true,
        onClick = { controller.setLanguage(nextLang) },
        label = { Text(if (controller.language == AppLanguage.ES) "ES / EN" else "EN / ES") }
    )
}