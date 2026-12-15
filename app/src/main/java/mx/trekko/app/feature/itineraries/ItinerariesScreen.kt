package mx.trekko.app.feature.itineraries

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.trekko.app.common.Formatters
import mx.trekko.app.data.fake.DemoData
import mx.trekko.app.data.model.Itinerary
import mx.trekko.app.ui.i18n.AppLanguage
import mx.trekko.app.ui.i18n.LocalAppLanguage
import java.util.Locale

@Composable
fun ItinerariesScreen(
    onGenerate: () -> Unit,
    onOpen: (String) -> Unit,
    viewModel: ItinerariesViewModel = hiltViewModel()
) {
    val itineraries by viewModel.savedItineraries.collectAsStateWithLifecycle()
    val isEn = LocalAppLanguage.current.language == AppLanguage.EN
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .padding(horizontal = 20.dp)
            .padding(top = 20.dp)
    ) {
        Text(
            text = if (isEn) "My itineraries" else "Mis itinerarios",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (isEn) {
                "Aguascalientes & its Magic Towns"
            } else {
                "Aguascalientes y sus pueblos mágicos"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onGenerate,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = colorScheme.primaryContainer,
                contentColor = colorScheme.onPrimaryContainer
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp,
                focusedElevation = 0.dp,
                hoveredElevation = 0.dp,
                disabledElevation = 0.dp
            ),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
            modifier = Modifier.height(44.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isEn) "Create new" else "Crear nuevo",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(16.dp))

        if (itineraries.isEmpty()) {
            EmptyItinerariesState(
                isEn = isEn,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(itineraries, key = { it.id }) { itinerary ->
                    ItineraryCard(
                        itinerary = itinerary,
                        isEn = isEn,
                        onClick = { onOpen(itinerary.id) },
                        onDelete = { viewModel.deleteItinerary(itinerary.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyItinerariesState(
    isEn: Boolean,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier.padding(bottom = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = colorScheme.onPrimaryContainer,
                modifier = Modifier.size(34.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (isEn) {
                "No saved itineraries yet"
            } else {
                "Aún no tienes itinerarios guardados"
            },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isEn) {
                "Create your first route with a budget and check it even without signal."
            } else {
                "Crea tu primera ruta con presupuesto y consúltala incluso sin señal."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ItineraryCard(
    itinerary: Itinerary,
    isEn: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val primaryCategory = categoryLabel(itinerary, isEn)
    val extraInterests = (itinerary.intereses.size - 1).coerceAtLeast(0)
    val locationText = formatLocation(itinerary.municipioId)

    val priceText = if (itinerary.costoTotal <= 0.0) {
        if (isEn) "Free" else "Gratis"
    } else {
        Formatters.money(itinerary.costoTotal)
    }

    val metaParts = buildList {
        val stops = itinerary.paradas.size
        add(
            if (isEn) {
                if (stops == 1) "1 stop" else "$stops stops"
            } else {
                if (stops == 1) "1 destino" else "$stops destinos"
            }
        )
        if (itinerary.dias > 0) {
            add(
                if (isEn) {
                    if (itinerary.dias == 1) "1 day" else "${itinerary.dias} days"
                } else {
                    if (itinerary.dias == 1) "1 día" else "${itinerary.dias} días"
                }
            )
        }
        if (itinerary.duracionTotalMin > 0) {
            add(Formatters.duration(itinerary.duracionTotalMin))
        }
    }
    val metaText = metaParts.joinToString(" · ")

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = colorScheme.primaryContainer,
                        contentColor = colorScheme.onPrimaryContainer,
                        shape = CircleShape
                    ) {
                        Text(
                            text = primaryCategory,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    if (extraInterests > 0) {
                        Surface(
                            color = colorScheme.surfaceVariant,
                            contentColor = colorScheme.onSurfaceVariant,
                            shape = CircleShape
                        ) {
                            Text(
                                text = "+$extraInterests",
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = if (isEn) {
                            "Delete itinerary"
                        } else {
                            "Eliminar itinerario"
                        },
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                text = itinerary.titulo,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Place,
                    contentDescription = null,
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = locationText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (itinerary.descripcion.isNotBlank()) {
                Text(
                    text = itinerary.descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = priceText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.primary,
                    maxLines = 1
                )
                if (metaText.isNotBlank()) {
                    Text(
                        text = metaText,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

private fun categoryLabel(itinerary: Itinerary, isEn: Boolean): String {
    val id = itinerary.intereses.firstOrNull()?.takeIf { it.isNotBlank() }
    if (id == null) {
        return if (itinerary.origen == "ruta") {
            if (isEn) "Route" else "Ruta"
        } else {
            if (isEn) "Generated" else "Generado"
        }
    }
    val fromCatalog = DemoData.categories.firstOrNull { it.id == id }?.nombre
    val label = fromCatalog ?: id
        .replace('_', ' ')
        .replace('-', ' ')
        .trim()
        .replaceFirstChar { char ->
            if (char.isLowerCase()) char.titlecase(Locale.getDefault()) else char.toString()
        }
    if (!isEn) return label
    return when (id.trim().lowercase()) {
        "naturaleza" -> "Nature"
        "aventura" -> "Adventure"
        "cultura" -> "Culture"
        "gastronomia", "gastronomía" -> "Gastronomy"
        "hospedaje" -> "Lodging"
        "historia" -> "History"
        "religioso" -> "Religious"
        "familia", "familiar" -> "Family"
        "artesanias", "artesanías" -> "Crafts"
        "miradores" -> "Viewpoints"
        "museos" -> "Museums"
        "vinedos", "viñedos", "enoturismo" -> "Wineries"
        "ecoturismo" -> "Ecotourism"
        else -> label
    }
}

private fun formatLocation(municipioId: String): String {
    val name = DemoData.municipalities
        .firstOrNull { it.id == municipioId }
        ?.nombre
        ?.takeIf { it.isNotBlank() }
        ?: municipioId.takeIf { it.isNotBlank() }
        ?: "Aguascalientes"
    return if (name.contains("Aguascalientes", ignoreCase = true)) {
        name
    } else {
        "$name, Aguascalientes"
    }
}
