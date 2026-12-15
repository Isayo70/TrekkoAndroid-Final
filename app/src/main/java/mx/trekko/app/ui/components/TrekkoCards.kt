package mx.trekko.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.util.Locale
import mx.trekko.app.common.Formatters
import mx.trekko.app.data.model.Poi
import mx.trekko.app.data.model.Route
import mx.trekko.app.ui.i18n.AppLanguage
import mx.trekko.app.ui.i18n.LocalAppLanguage
import mx.trekko.app.ui.theme.TrekkoDimens

private val CardHeight = 260.dp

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
    val locationText = formatCardLocation(municipalityLabel)
    val categoryText = translateCardCategory(categoryLabel, isEn)
    val saveDescription = if (isEn) {
        if (isSaved) "Remove ${poi.nombre} from saved" else "Save ${poi.nombre}"
    } else {
        if (isSaved) "Quitar ${poi.nombre} de guardados" else "Guardar ${poi.nombre}"
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(CardHeight)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(TrekkoDimens.CardCornerRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CardTopRow(
                rating = poi.calificacion.takeIf { it > 0.0 },
                chipText = categoryText.takeIf { it.isNotBlank() },
                chipContainerColor = MaterialTheme.colorScheme.surface,
                chipContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                isSaved = isSaved,
                saveDescription = saveDescription,
                onToggleSave = onToggleSave,
                isEn = isEn
            )

            Text(
                text = poi.nombre,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            CardLocationRow(locationText = locationText)

            if (poi.descripcion.isNotBlank()) {
                Text(
                    text = poi.descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            val isFree = poi.costo <= 0.0 || poi.unidadCosto.equals("Gratis", ignoreCase = true)
            val fullCostText = formatPoiCost(poi.costo, poi.unidadCosto, isEn)
            val priceText = if (isFree) fullCostText else Formatters.money(poi.costo)
            val unitText = if (isFree) {
                ""
            } else {
                formatPoiUnit(fullCostText.removePrefix(priceText).trim(), isEn)
            }
            val durationText = if (poi.duracionEstimadaMin > 0) {
                Formatters.duration(poi.duracionEstimadaMin)
            } else {
                ""
            }
            val metaText = joinPoiMeta(unitText, durationText)

            CardFooter(
                priceText = priceText,
                metaText = metaText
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
    val typeLabel = if (isOriginal) {
        "Trekko Original"
    } else {
        if (isEn) "Community" else "Comunitaria"
    }
    val chipContainerColor = if (isOriginal) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.tertiaryContainer
    }
    val chipContentColor = if (isOriginal) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onTertiaryContainer
    }
    val locationText = formatCardLocation(municipalityLabel)
    val daysText = if (isEn) {
        if (route.dias == 1) "day" else "days"
    } else {
        if (route.dias == 1) "día" else "días"
    }
    val saveDescription = if (isEn) {
        if (isSaved) "Remove ${route.titulo} from saved" else "Save ${route.titulo}"
    } else {
        if (isSaved) "Quitar ${route.titulo} de guardados" else "Guardar ${route.titulo}"
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(CardHeight)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(TrekkoDimens.CardCornerRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CardTopRow(
                rating = route.calificacion.takeIf { it > 0.0 },
                chipText = typeLabel,
                chipContainerColor = chipContainerColor,
                chipContentColor = chipContentColor,
                isSaved = isSaved,
                saveDescription = saveDescription,
                onToggleSave = onToggleSave,
                isEn = isEn
            )

            Text(
                text = route.titulo,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            CardLocationRow(locationText = locationText)

            if (route.descripcion.isNotBlank()) {
                Text(
                    text = route.descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            val priceText = if (route.costoTotal <= 0.0) {
                if (isEn) "Free" else "Gratis"
            } else {
                Formatters.money(route.costoTotal)
            }
            val metaParts = buildList {
                if (route.dias > 0) add("${route.dias} $daysText")
                if (route.duracionMin > 0) add(Formatters.duration(route.duracionMin))
            }
            val metaText = metaParts.joinToString(" · ")

            CardFooter(
                priceText = priceText,
                metaText = metaText,
                trailingText = route.autorHandle.trim().takeIf { it.isNotBlank() }
            )
        }
    }
}

@Composable
private fun CardTopRow(
    rating: Double?,
    chipText: String?,
    chipContainerColor: Color,
    chipContentColor: Color,
    isSaved: Boolean,
    saveDescription: String,
    onToggleSave: (() -> Unit)?,
    isEn: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (rating != null) {
                RatingTag(rating = rating, isEn = isEn)
            }
            if (!chipText.isNullOrBlank()) {
                CardChip(
                    text = chipText,
                    containerColor = chipContainerColor,
                    contentColor = chipContentColor,
                    modifier = Modifier.weight(1f, fill = false)
                )
            }
        }
        if (onToggleSave != null) {
            Spacer(modifier = Modifier.width(8.dp))
            FavoriteCircleButton(
                isSaved = isSaved,
                contentDescription = saveDescription,
                onClick = onToggleSave
            )
        }
    }
}

@Composable
private fun CardChip(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FavoriteCircleButton(
    isSaved: Boolean,
    contentDescription: String,
    onClick: () -> Unit
) {
    FilledIconButton(
        onClick = onClick,
        modifier = Modifier.size(TrekkoDimens.MinTouchTarget),
        shape = CircleShape,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = if (isSaved) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.primaryContainer
            },
            contentColor = if (isSaved) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onPrimaryContainer
            }
        )
    ) {
        Icon(
            imageVector = if (isSaved) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            contentDescription = contentDescription,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun CardLocationRow(
    locationText: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Place,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = locationText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun CardFooter(
    priceText: String,
    metaText: String,
    modifier: Modifier = Modifier,
    trailingText: String? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = priceText,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
        if (metaText.isNotBlank()) {
            Text(
                text = metaText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        } else if (!trailingText.isNullOrBlank()) {
            Spacer(modifier = Modifier.weight(1f))
        }
        if (!trailingText.isNullOrBlank()) {
            Text(
                text = trailingText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RatingTag(rating: Double, isEn: Boolean) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = if (isEn) "Rating" else "Calificación",
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = String.format(Locale.US, "%.1f", rating),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

private fun formatCardLocation(municipalityLabel: String): String {
    val label = municipalityLabel.trim()
    if (label.isEmpty()) return "Aguascalientes"
    return if (label.contains("Aguascalientes", ignoreCase = true)) {
        label
    } else {
        "$label, Aguascalientes"
    }
}

private fun formatPoiUnit(rawUnit: String, isEn: Boolean): String {
    val trimmed = rawUnit.trim()
    if (trimmed.isEmpty()) return ""
    if (trimmed.startsWith("/")) {
        val rest = trimmed.removePrefix("/").trim()
        if (rest.isEmpty()) return ""
        return if (isEn) "Per $rest" else "Por $rest"
    }
    return trimmed.replaceFirstChar { char ->
        if (char.isLowerCase()) char.titlecase(Locale.getDefault()) else char.toString()
    }
}

private fun joinPoiMeta(unitText: String, durationText: String): String {
    return when {
        unitText.isBlank() -> durationText
        durationText.isBlank() -> unitText
        unitText.equals("Promedio", ignoreCase = true) ||
            unitText.equals("Avg.", ignoreCase = true) -> "$unitText $durationText"
        else -> "$unitText · $durationText"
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
