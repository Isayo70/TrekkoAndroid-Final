package mx.trekko.app.feature.itineraries

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import java.util.Locale
import mx.trekko.app.R
import mx.trekko.app.common.Formatters
import mx.trekko.app.common.UiState
import mx.trekko.app.data.model.ItineraryStop
import mx.trekko.app.data.model.Route
import mx.trekko.app.ui.i18n.AppLanguage
import mx.trekko.app.ui.i18n.LocalAppLanguage
import mx.trekko.app.ui.i18n.t

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteDetailScreen(
    routeId: String,
    onBack: () -> Unit,
    onStopClick: (String) -> Unit,
    onGenerateItinerary: () -> Unit,
    viewModel: RouteDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isEn = LocalAppLanguage.current.language == AppLanguage.EN
    val colorScheme = MaterialTheme.colorScheme

    LaunchedEffect(routeId) {
        viewModel.loadRoute(routeId)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEn) "Route" else "Ruta",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isEn) "Back" else "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.background,
                    titleContentColor = colorScheme.onBackground,
                    navigationIconContentColor = colorScheme.onBackground,
                    actionIconContentColor = colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        when (val current = state) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = colorScheme.primary)
                }
            }

            is UiState.Success -> {
                RouteDetailContentList(
                    content = current.data,
                    isEn = isEn,
                    contentPadding = innerPadding,
                    onStopClick = onStopClick,
                    onGenerateItinerary = onGenerateItinerary
                )
            }

            is UiState.Error, is UiState.Empty -> {
                val message = (current as? UiState.Error)?.message
                val canRetry = (current as? UiState.Error)?.retry ?: false
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isEn) "Route unavailable" else "Ruta no disponible",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (isEn) {
                            "We couldn't load this route."
                        } else {
                            message ?: "No encontramos esta ruta."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    if (canRetry) {
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = viewModel::retry,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorScheme.primary,
                                contentColor = colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(t(R.string.action_retry))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RouteDetailContentList(
    content: RouteDetailContent,
    isEn: Boolean,
    contentPadding: PaddingValues,
    onStopClick: (String) -> Unit,
    onGenerateItinerary: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val route = content.route
    val stopsByDay = remember(route.paradas) {
        route.paradas
            .groupBy { it.dia }
            .toSortedMap()
            .mapValues { (_, stops) ->
                stops.sortedWith(
                    compareBy<ItineraryStop> { it.orden }.thenBy { it.poiNombre }
                )
            }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            RouteHeader(
                content = content,
                isEn = isEn
            )
        }

        item(key = "stats") {
            RouteStatsCard(route = route, isEn = isEn)
        }

        item(key = "stops-title") {
            Text(
                text = if (isEn) "Route stops" else "Paradas de la ruta",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (stopsByDay.isEmpty()) {
            item(key = "stops-empty") {
                Surface(
                    color = colorScheme.surfaceVariant,
                    contentColor = colorScheme.onSurfaceVariant,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Place,
                            contentDescription = null,
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = if (isEn) {
                                "This route doesn't have detailed stops yet."
                            } else {
                                "Esta ruta aún no tiene paradas detalladas."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            stopsByDay.forEach { (day, stops) ->
                item(key = "day-$day") {
                    Text(
                        text = if (isEn) "Day $day" else "Día $day",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                itemsIndexed(
                    items = stops,
                    key = { index, stop -> "stop-$day-${stop.poiId}-${stop.orden}-$index" }
                ) { index, stop ->
                    RouteStopCard(
                        stop = stop,
                        displayOrder = if (stop.orden > 0) stop.orden else index + 1,
                        isEn = isEn,
                        onClick = { onStopClick(stop.poiId) }
                    )
                }
            }
        }

        item(key = "actions") {
            Button(
                onClick = onGenerateItinerary,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.primary,
                    contentColor = colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(24.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .height(54.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isEn) "Use this route" else "Usar esta ruta",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RouteHeader(
    content: RouteDetailContent,
    isEn: Boolean
) {
    val colorScheme = MaterialTheme.colorScheme
    val route = content.route
    val categoryLabel = content.categoryName.trim().ifBlank {
        if (isEn) "Uncategorized" else "Sin categoría"
    }
    val typeLabel = when (route.tipo.trim().lowercase()) {
        "comunitaria", "community" -> if (isEn) "Community" else "Comunitaria"
        else -> "Trekko Original"
    }
    val municipalityName = content.municipalityName.trim()
    val locationText = if (municipalityName.isBlank()) {
        "Aguascalientes"
    } else {
        "$municipalityName, Aguascalientes"
    }
    val authorText = when {
        route.autorNombre.isBlank() -> if (isEn) {
            "Author not available"
        } else {
            "Autor no disponible"
        }
        route.autorHandle.isNotBlank() -> "${route.autorNombre} · ${route.autorHandle}"
        else -> route.autorNombre
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        RouteCover(
            portadaUrl = route.portadaUrl,
            isEn = isEn
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RouteChip(
                text = categoryLabel,
                containerColor = colorScheme.primaryContainer,
                contentColor = colorScheme.onPrimaryContainer
            )
            RouteChip(
                text = typeLabel,
                containerColor = colorScheme.secondaryContainer,
                contentColor = colorScheme.onSecondaryContainer
            )
            if (route.calificacion > 0.0) {
                RouteChip(
                    text = String.format(Locale.US, "%.1f", route.calificacion),
                    containerColor = colorScheme.surfaceVariant,
                    contentColor = colorScheme.onSurfaceVariant,
                    icon = Icons.Default.Star,
                    iconTint = colorScheme.primary,
                    iconDescription = if (isEn) "Rating" else "Calificación"
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = route.titulo.ifBlank {
                    if (isEn) "Untitled route" else "Ruta sin título"
                },
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onBackground
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = locationText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = route.descripcion.ifBlank {
                    if (isEn) "No description" else "Sin descripción"
                },
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = if (route.descripcion.isBlank()) FontStyle.Italic else FontStyle.Normal,
                color = colorScheme.onSurfaceVariant
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = authorText,
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun RouteCover(
    portadaUrl: String,
    isEn: Boolean
) {
    val colorScheme = MaterialTheme.colorScheme
    var imageFailed by remember(portadaUrl) { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(172.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (portadaUrl.isNotBlank() && !imageFailed) {
            AsyncImage(
                model = portadaUrl,
                contentDescription = if (isEn) "Route cover image" else "Imagen de portada de la ruta",
                contentScale = ContentScale.Crop,
                onError = { imageFailed = true },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Place,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(44.dp)
                )
                Text(
                    text = if (isEn) "Illustrative image" else "Imagen ilustrativa",
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun RouteChip(
    text: String,
    containerColor: Color,
    contentColor: Color,
    icon: ImageVector? = null,
    iconTint: Color = contentColor,
    iconDescription: String? = null
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = containerColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = iconDescription,
                    tint = iconTint,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RouteStatsCard(
    route: Route,
    isEn: Boolean
) {
    val colorScheme = MaterialTheme.colorScheme
    val days = route.dias.coerceAtLeast(1)
    val daysLabel = if (days == 1) {
        if (isEn) "1 day" else "1 día"
    } else {
        if (isEn) "$days days" else "$days días"
    }
    val stopsCount = route.paradas.size
    val stopsLabel = if (stopsCount == 1) {
        if (isEn) "1 stop" else "1 parada"
    } else {
        if (isEn) "$stopsCount stops" else "$stopsCount paradas"
    }
    val durationLabel = when {
        route.duracionMin > 0 -> {
            val max = route.duracionMaxMin
            if (max != null && max > route.duracionMin) {
                "${Formatters.duration(route.duracionMin)} – ${Formatters.duration(max)}"
            } else {
                Formatters.duration(route.duracionMin)
            }
        }
        route.duracionMaxMin != null && route.duracionMaxMin > 0 ->
            Formatters.duration(route.duracionMaxMin)
        else -> if (isEn) "Not provided" else "No informado"
    }
    val costLabel = if (route.costoTotal <= 0.0) {
        if (isEn) "Free" else "Gratis"
    } else {
        Formatters.money(route.costoTotal)
    }

    Surface(
        color = colorScheme.surfaceVariant,
        contentColor = colorScheme.onSurfaceVariant,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RouteStatColumn(
                icon = {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                },
                value = daysLabel,
                label = stopsLabel,
                modifier = Modifier.weight(1f)
            )
            VerticalDivider(
                modifier = Modifier.height(44.dp),
                color = colorScheme.outline
            )
            RouteStatColumn(
                icon = {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                },
                value = durationLabel,
                label = if (isEn) "Duration" else "Duración",
                modifier = Modifier.weight(1f)
            )
            VerticalDivider(
                modifier = Modifier.height(44.dp),
                color = colorScheme.outline
            )
            RouteStatColumn(
                icon = {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                },
                value = costLabel,
                label = if (isEn) "Total cost" else "Costo total",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun RouteStatColumn(
    icon: @Composable () -> Unit,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        icon()
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RouteStopCard(
    stop: ItineraryStop,
    displayOrder: Int,
    isEn: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val subtitle = stop.poiDescripcion.ifBlank {
        stop.horaInicio.ifBlank { if (isEn) "Stop" else "Parada" }
    }
    val metaParts = buildList {
        if (stop.horaInicio.isNotBlank()) add(stop.horaInicio)
        if (stop.duracionMin > 0) add(Formatters.duration(stop.duracionMin))
        add(
            if (stop.costo <= 0.0) {
                if (isEn) "Free" else "Gratis"
            } else {
                Formatters.money(stop.costo)
            }
        )
    }

    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surface,
            contentColor = colorScheme.onSurface
        ),
        border = BorderStroke(1.dp, colorScheme.outline),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = colorScheme.primaryContainer,
                contentColor = colorScheme.onPrimaryContainer,
                shape = CircleShape,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = displayOrder.toString(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = stop.poiNombre.ifBlank { if (isEn) "Stop" else "Parada" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = metaParts.joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
