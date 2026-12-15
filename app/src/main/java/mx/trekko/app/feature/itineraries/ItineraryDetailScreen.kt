package mx.trekko.app.feature.itineraries

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.database.database
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import mx.trekko.app.common.Formatters
import mx.trekko.app.data.fake.DemoData
import mx.trekko.app.data.model.Itinerary
import mx.trekko.app.data.model.ItineraryStop
import mx.trekko.app.ui.i18n.AppLanguage
import mx.trekko.app.ui.i18n.LocalAppLanguage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItineraryDetailScreen(
    itineraryId: String,
    onBack: () -> Unit,
    viewModel: ItinerariesViewModel = hiltViewModel(),
    onViewMap: (() -> Unit)? = null,
    onStopClick: (String) -> Unit = {},
    onEdit: (() -> Unit)? = null
) {
    val state by viewModel.detailState.collectAsStateWithLifecycle()
    val isEn = LocalAppLanguage.current.language == AppLanguage.EN
    val colorScheme = MaterialTheme.colorScheme

    LaunchedEffect(itineraryId) {
        viewModel.loadItinerary(itineraryId)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEn) "Itinerary" else "Itinerario",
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
                actions = {
                    onEdit?.let { editAction ->
                        IconButton(onClick = editAction) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = if (isEn) "Edit itinerary" else "Editar itinerario"
                            )
                        }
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
        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = colorScheme.primary)
                }
            }

            state.itinerary == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isEn) {
                            "Itinerary not found."
                        } else {
                            "No se encontró el itinerario."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            else -> {
                val itinerary = state.itinerary!!
                ItineraryDetailContent(
                    itinerary = itinerary,
                    savedMessage = state.savedMessage,
                    isEn = isEn,
                    contentPadding = innerPadding,
                    onSaveOffline = {
                        viewModel.saveOffline(itinerary)
                        saveItineraryToRealtime(itinerary)
                    },
                    onViewMap = onViewMap,
                    onStopClick = onStopClick
                )
            }
        }
    }
}

@Composable
private fun ItineraryDetailContent(
    itinerary: Itinerary,
    savedMessage: String?,
    isEn: Boolean,
    contentPadding: PaddingValues,
    onSaveOffline: () -> Unit,
    onViewMap: (() -> Unit)?,
    onStopClick: (String) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val stopsByDay = remember(itinerary.paradas) {
        itinerary.paradas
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
            ItineraryHeader(
                itinerary = itinerary,
                isEn = isEn
            )
        }

        item(key = "stats") {
            ItineraryStatsCard(itinerary = itinerary, isEn = isEn)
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
                Text(
                    text = if (isEn) {
                        "This itinerary has no stops yet."
                    } else {
                        "Este itinerario aún no tiene paradas."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant
                )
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
                    StopItemCard(
                        stop = stop,
                        displayOrder = if (stop.orden > 0) stop.orden else index + 1,
                        isEn = isEn,
                        onClick = { onStopClick(stop.poiId) }
                    )
                }
            }
        }

        item(key = "actions") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                savedMessage?.let { msg ->
                    val displayMsg = if (isEn && msg.contains("guardado", ignoreCase = true)) {
                        "Itinerary saved offline on your device"
                    } else {
                        msg
                    }
                    Text(
                        text = displayMsg,
                        color = colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                onViewMap?.let { viewMapAction ->
                    Button(
                        onClick = viewMapAction,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorScheme.primary,
                            contentColor = colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(24.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Place,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isEn) "View route on map" else "Ver ruta en el mapa",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                OutlinedButton(
                    onClick = onSaveOffline,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, colorScheme.outline),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isEn) {
                            "Save offline"
                        } else {
                            "Guardar sin conexión"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ItineraryHeader(
    itinerary: Itinerary,
    isEn: Boolean
) {
    val colorScheme = MaterialTheme.colorScheme
    val coverUrl = remember(itinerary.paradas) {
        itinerary.paradas.firstOrNull { it.poiFoto.isNotBlank() }?.poiFoto
    }
    val municipalityName = remember(itinerary.municipioId) {
        DemoData.municipalities
            .firstOrNull { it.id == itinerary.municipioId }
            ?.nombre
            ?: itinerary.municipioId
    }
    val locationText = if (municipalityName.isBlank()) {
        "Aguascalientes"
    } else {
        "$municipalityName, Aguascalientes"
    }

    val categoryLabel = remember(itinerary.intereses, itinerary.origen, isEn) {
        val interest = itinerary.intereses.firstOrNull { it.isNotBlank() }?.trim()
        when {
            interest != null -> interest.replaceFirstChar { it.uppercase() }
            itinerary.origen.equals("ruta", ignoreCase = true) ->
                if (isEn) "Route" else "Ruta"
            itinerary.origen.isNotBlank() ->
                if (isEn) "Generated" else "Generado"
            else -> if (isEn) "Uncategorized" else "Sin categoría"
        }
    }

    val statusLabel = remember(itinerary.offlinePackStatus, isEn) {
        when (itinerary.offlinePackStatus.trim().lowercase()) {
            "descargado" -> if (isEn) "Downloaded" else "Descargado"
            "pendiente" -> if (isEn) "Pending" else "Pendiente"
            "no_descargado" -> if (isEn) "Not downloaded" else "Sin descargar"
            else -> if (isEn) "Not downloaded" else "Sin descargar"
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ItineraryCover(
            coverUrl = coverUrl,
            isEn = isEn
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = colorScheme.primaryContainer,
                contentColor = colorScheme.onPrimaryContainer,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = categoryLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                color = colorScheme.surfaceVariant,
                contentColor = colorScheme.onSurfaceVariant,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = itinerary.titulo.ifBlank {
                    if (isEn) "Untitled itinerary" else "Itinerario sin título"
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

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = itinerary.descripcion.ifBlank {
                    if (isEn) "No description" else "Sin descripción"
                },
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = if (itinerary.descripcion.isBlank()) FontStyle.Italic else FontStyle.Normal,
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
                    text = if (isEn) "Author not available" else "Autor no disponible",
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ItineraryCover(
    coverUrl: String?,
    isEn: Boolean
) {
    val colorScheme = MaterialTheme.colorScheme
    var imageFailed by remember(coverUrl) { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(172.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (coverUrl != null && !imageFailed) {
            AsyncImage(
                model = coverUrl,
                contentDescription = if (isEn) {
                    "Itinerary cover image"
                } else {
                    "Imagen de portada del itinerario"
                },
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
private fun ItineraryStatsCard(
    itinerary: Itinerary,
    isEn: Boolean
) {
    val colorScheme = MaterialTheme.colorScheme
    val days = itinerary.dias.coerceAtLeast(1)
    val daysLabel = if (days == 1) {
        if (isEn) "1 day" else "1 día"
    } else {
        if (isEn) "$days days" else "$days días"
    }
    val stopsCount = itinerary.paradas.size
    val stopsLabel = if (stopsCount == 1) {
        if (isEn) "1 stop" else "1 parada"
    } else {
        if (isEn) "$stopsCount stops" else "$stopsCount paradas"
    }
    val durationLabel = if (itinerary.duracionTotalMin > 0) {
        Formatters.duration(itinerary.duracionTotalMin)
    } else {
        if (isEn) "Not provided" else "No informado"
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
            StatColumn(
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
            StatColumn(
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
            StatColumn(
                icon = {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                },
                value = Formatters.money(itinerary.costoTotal),
                label = if (isEn) "Total cost" else "Costo total",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StatColumn(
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
            maxLines = 1,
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
private fun StopItemCard(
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

private fun saveItineraryToRealtime(itinerary: Itinerary) {
    val uid = Firebase.auth.currentUser?.uid ?: "invitado"
    val database = Firebase.database("https://proyectoalm-default-rtdb.firebaseio.com")
    val itineraryKey = itinerary.id.ifBlank {
        database.reference.child("itinerarios").child(uid).push().key ?: "itinerario"
    }

    val paradasMap = itinerary.paradas.map { stop ->
        mapOf(
            "dia" to stop.dia,
            "orden" to stop.orden,
            "poiId" to stop.poiId,
            "poiNombre" to stop.poiNombre,
            "poiDescripcion" to stop.poiDescripcion,
            "horaInicio" to stop.horaInicio,
            "duracionMin" to stop.duracionMin,
            "costo" to stop.costo
        )
    }

    val data = mapOf(
        "id" to itineraryKey,
        "titulo" to itinerary.titulo,
        "descripcion" to itinerary.descripcion,
        "municipioId" to itinerary.municipioId,
        "dias" to itinerary.dias,
        "duracionTotalMin" to itinerary.duracionTotalMin,
        "costoTotal" to itinerary.costoTotal,
        "origen" to itinerary.origen,
        "paradas" to paradasMap,
        "fechaGuardado" to System.currentTimeMillis()
    )

    database.reference
        .child("itinerarios")
        .child(uid)
        .child(itineraryKey)
        .setValue(data)
        .addOnSuccessListener {
            Log.d("TrekkoRTDB", "Itinerario guardado en Realtime Database: $itineraryKey")
        }
        .addOnFailureListener { e ->
            Log.e("TrekkoRTDB", "Error al guardar en Realtime Database", e)
        }
}
