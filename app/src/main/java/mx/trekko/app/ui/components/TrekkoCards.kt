package mx.trekko.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.util.Locale
import mx.trekko.app.common.Formatters
import mx.trekko.app.data.model.Poi
import mx.trekko.app.data.model.Route
import mx.trekko.app.ui.i18n.AppLanguage
import mx.trekko.app.ui.i18n.LocalAppLanguage
import mx.trekko.app.ui.theme.TrekkoDimens

@Composable
fun TrekkoSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            TextButton(
                onClick = onAction,
                modifier = Modifier.defaultMinSize(minHeight = TrekkoDimens.MinTouchTarget)
            ) {
                Text(text = actionLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun TrekkoBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(TrekkoDimens.ChipCornerRadius),
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun TrekkoPoiCard(
    poi: Poi,
    categoryLabel: String,
    municipalityLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSaved: Boolean = false,
    onToggleSave: (() -> Unit)? = null
) {
    val isEn = LocalAppLanguage.current.language == AppLanguage.EN

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(TrekkoDimens.CardCornerRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TrekkoBadge(
                        text = translateCardCategory(categoryLabel, isEn),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    if (poi.calificacion > 0.0) {
                        RatingTag(rating = poi.calificacion, isEn = isEn)
                    }
                }
                if (onToggleSave != null) {
                    IconButton(
                        onClick = onToggleSave,
                        modifier = Modifier.size(TrekkoDimens.MinTouchTarget)
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (isEn) {
                                if (isSaved) "Remove ${poi.nombre} from saved" else "Save ${poi.nombre}"
                            } else {
                                if (isSaved) "Quitar ${poi.nombre} de guardados" else "Guardar ${poi.nombre}"
                            },
                            tint = if (isSaved) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }

            Text(
                text = poi.nombre,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Place,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = municipalityLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (poi.descripcion.isNotBlank()) {
                Text(
                    text = poi.descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            val priceText = formatPoiCost(poi.costo, poi.unidadCosto, isEn)
            val metaText = if (poi.duracionEstimadaMin > 0) {
                "$priceText · ${Formatters.duration(poi.duracionEstimadaMin)}"
            } else {
                priceText
            }
            Text(
                text = metaText,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun TrekkoRouteCard(
    route: Route,
    municipalityLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSaved: Boolean = false,
    onToggleSave: (() -> Unit)? = null
) {
    val isEn = LocalAppLanguage.current.language == AppLanguage.EN
    val isOriginal = route.tipo == "trekko_original"
    val daysText = if (isEn) {
        if (route.dias == 1) "day" else "days"
    } else {
        if (route.dias == 1) "día" else "días"
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(TrekkoDimens.CardCornerRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TrekkoBadge(
                        text = if (isOriginal) {
                            "Trekko Original"
                        } else {
                            if (isEn) "Community" else "Comunitaria"
                        },
                        containerColor = if (isOriginal) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.tertiaryContainer
                        },
                        contentColor = if (isOriginal) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        }
                    )
                    if (route.calificacion > 0.0) {
                        RatingTag(rating = route.calificacion, isEn = isEn)
                    }
                }
                if (onToggleSave != null) {
                    IconButton(
                        onClick = onToggleSave,
                        modifier = Modifier.size(TrekkoDimens.MinTouchTarget)
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (isEn) {
                                if (isSaved) "Remove ${route.titulo} from saved" else "Save ${route.titulo}"
                            } else {
                                if (isSaved) "Quitar ${route.titulo} de guardados" else "Guardar ${route.titulo}"
                            },
                            tint = if (isSaved) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }

            Text(
                text = route.titulo,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "$municipalityLabel · ${route.dias} $daysText · ${Formatters.duration(route.duracionMin)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (route.descripcion.isNotBlank()) {
                Text(
                    text = route.descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEn) {
                        "Est. cost ${Formatters.money(route.costoTotal)}"
                    } else {
                        "Costo est. ${Formatters.money(route.costoTotal)}"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                if (route.autorHandle.isNotBlank()) {
                    Text(
                        text = route.autorHandle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun RatingTag(rating: Double, isEn: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = if (isEn) "Rating" else "Calificación",
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(2.dp))
        Text(
            text = String.format(Locale.US, "%.1f", rating),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun translateCardCategory(label: String, isEn: Boolean): String {
    if (!isEn) return label
    return when (label.trim().lowercase()) {
        "aventura" -> "Adventure"
        "naturaleza" -> "Nature"
        "cultura" -> "Culture"
        "gastronomía", "gastronomia" -> "Gastronomy"
        "hospedaje" -> "Lodging"
        "historia" -> "History"
        "religioso", "turismo religioso" -> "Religious"
        "familia", "familiar" -> "Family"
        "artesanías", "artesanias" -> "Crafts"
        "miradores" -> "Viewpoints"
        "museos" -> "Museums"
        "viñedos", "vinedos", "enoturismo" -> "Wineries"
        "entretenimiento" -> "Entertainment"
        "ecoturismo" -> "Ecotourism"
        else -> label
    }
}

fun formatPoiCost(costo: Double, unidadCosto: String, isEn: Boolean = false): String {
    if (costo <= 0.0 || unidadCosto.equals("Gratis", ignoreCase = true)) {
        return if (isEn) "Free" else "Gratis"
    }
    val formatted = Formatters.money(costo)
    if (unidadCosto.isBlank()) return formatted
    val translatedUnit = if (isEn) {
        when (unidadCosto.trim().lowercase()) {
            "por persona", "/ persona", "persona" -> "per person"
            "por noche", "/ noche", "noche" -> "per night"
            "por hora", "/ hora" -> "per hour"
            "por vehículo", "por vehiculo" -> "per vehicle"
            "promedio", "aprox.", "aprox" -> "avg."
            "entrada", "por entrada" -> "entry"
            "por recorrido", "recorrido" -> "per tour"
            else -> unidadCosto
        }
    } else {
        unidadCosto
    }
    return "$formatted $translatedUnit"
}
