package mx.trekko.app.feature.catalog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import java.util.Locale
import kotlinx.coroutines.launch
import mx.trekko.app.R
import mx.trekko.app.common.UiState
import mx.trekko.app.data.fake.DemoData
import mx.trekko.app.data.model.Poi
import mx.trekko.app.ui.components.formatPoiCost
import mx.trekko.app.ui.i18n.AppLanguage
import mx.trekko.app.ui.i18n.LocalAppLanguage
import mx.trekko.app.ui.i18n.ProvideTrekkoLanguage
import mx.trekko.app.ui.i18n.t
import mx.trekko.app.ui.theme.TrekkoDimens

@Composable
fun PoiDetailScreen(
    poiId: String,
    onBack: () -> Unit,
    onPoiClick: (String) -> Unit = {},
    onOpenMap: (() -> Unit)? = null,
    viewModel: PoiDetailViewModel = hiltViewModel(),
    onAddToItinerary: (() -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val isEn = LocalAppLanguage.current.language == AppLanguage.EN

    val noPhoneMsg = if (isEn) {
        "No phone app is available on this device."
    } else {
        "No hay una app de teléfono disponible en este dispositivo."
    }
    val noWhatsAppMsg = if (isEn) {
        "Could not open WhatsApp or a browser on this device."
    } else {
        "No se pudo abrir WhatsApp o el navegador en este dispositivo."
    }
    val noMapsMsg = if (isEn) {
        "No maps app is available on this device."
    } else {
        "No hay una app de mapas disponible en este dispositivo."
    }
    val noShareMsg = if (isEn) {
        "Could not open the share menu."
    } else {
        "No se pudo abrir el menú de compartir."
    }

    LaunchedEffect(poiId) {
        viewModel.loadPoi(poiId)
    }

    fun showFeedback(message: String) {
        coroutineScope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    PoiDetailScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onRetry = viewModel::retry,
        onCall = { poi ->
            val opened = PoiContactHelper.openDialer(context, poi.telefono)
            if (!opened) showFeedback(noPhoneMsg)
        },
        onWhatsApp = { poi ->
            val opened = PoiContactHelper.openWhatsApp(context, poi.whatsapp, poi.nombre)
            if (!opened) showFeedback(noWhatsAppMsg)
        },
        onDirections = { poi ->
            val opened = PoiContactHelper.openInMaps(context, poi)
            if (!opened) showFeedback(noMapsMsg)
        },
        onShare = { poi, municipalityName ->
            val shared = PoiContactHelper.sharePoi(context, poi, municipalityName)
            if (!shared) showFeedback(noShareMsg)
        },
        onOpenMap = onOpenMap,
        onRelatedPoiClick = onPoiClick,
        onAddToItinerary = onAddToItinerary
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PoiDetailScreenContent(
    uiState: UiState<PoiDetailContent>,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onCall: (Poi) -> Unit,
    onWhatsApp: (Poi) -> Unit,
    onDirections: (Poi) -> Unit,
    onShare: (Poi, String) -> Unit,
    onOpenMap: (() -> Unit)?,
    onRelatedPoiClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onAddToItinerary: (() -> Unit)? = null
) {
    val isEn = LocalAppLanguage.current.language == AppLanguage.EN
    val successContent = (uiState as? UiState.Success)?.data

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = t(R.string.nav_directory),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1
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
                    if (successContent != null) {
                        IconButton(
                            onClick = {
                                onShare(successContent.poi, successContent.municipalityName)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = if (isEn) "Share place" else "Compartir lugar"
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (successContent != null && onAddToItinerary != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    shadowElevation = 6.dp
                ) {
                    Button(
                        onClick = onAddToItinerary,
                        shape = RoundedCornerShape(24.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = TrekkoDimens.ScreenHorizontalPadding,
                                vertical = 14.dp
                            )
                            .defaultMinSize(minHeight = 56.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isEn) "Add to itinerary" else "Agregar a un itinerario",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        when (uiState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is UiState.Empty, is UiState.Error -> {
                val message = (uiState as? UiState.Error)?.message
                    ?: if (isEn) {
                        "We couldn't find this place."
                    } else {
                        "No encontramos este lugar."
                    }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isEn) "Place unavailable" else "Lugar no disponible",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onRetry, shape = RoundedCornerShape(12.dp)) {
                        Text(t(R.string.action_retry))
                    }
                }
            }

            is UiState.Success -> {
                val data = uiState.data
                val poi = data.poi
                val canCall = PoiContactHelper.buildPhoneUri(poi.telefono) != null
                val canWhatsApp =
                    PoiContactHelper.buildWhatsAppUri(poi.whatsapp, poi.nombre) != null
                val notSpecified = if (isEn) "Not specified" else "No informado"
                val locationText = "${data.municipalityName}, Aguascalientes"

                val isFree = poi.costo <= 0.0 ||
                    poi.unidadCosto.equals("Gratis", ignoreCase = true)
                val costValue = formatPoiCost(poi.costo, poi.unidadCosto, isEn)
                val costCaption = when {
                    isFree -> if (isEn) "No entry fee" else "Sin costo de entrada"
                    poi.unidadCosto.isBlank() ->
                        if (isEn) "Unit not specified" else "Unidad no indicada"
                    poi.unidadCosto.equals("promedio", ignoreCase = true) ->
                        if (isEn) "Estimated price" else "Precio estimado"
                    else -> if (isEn) "Estimated cost" else "Costo estimado"
                }
                val durationValue = if (poi.duracionEstimadaMin <= 0 &&
                    poi.categoriaId != "hospedaje"
                ) {
                    notSpecified
                } else {
                    val raw = PoiContactHelper.formatPoiDuration(poi)
                    if (isEn && raw == "Estancia libre") "Flexible stay" else raw
                }
                val horarioValue = poi.horario.trim().ifBlank { notSpecified }
                val descripcionValue = poi.descripcion.trim().ifBlank { notSpecified }
                val direccionValue = poi.direccion.trim().ifBlank {
                    if (isEn) "Address not specified" else "Dirección no informada"
                }
                val authorValue = if (poi.autorNombre.isBlank()) {
                    notSpecified
                } else if (poi.autorHandle.isNotBlank()) {
                    "${poi.autorNombre} (${poi.autorHandle})"
                } else {
                    poi.autorNombre
                }
                val photoUrl = poi.fotos.firstOrNull()?.takeIf { it.isNotBlank() }
                var imageFailed by remember(photoUrl) { mutableStateOf(false) }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(
                        horizontal = TrekkoDimens.ScreenHorizontalPadding,
                        vertical = 12.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(TrekkoDimens.SectionSpacing)
                ) {
                    item(key = "hero") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = poi.nombre,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = locationText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DetailChip(
                                    text = data.categoryName,
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                if (poi.calificacion > 0.0) {
                                    DetailChip(
                                        text = String.format(
                                            Locale.US,
                                            "%.1f",
                                            poi.calificacion
                                        ),
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        icon = Icons.Default.Star,
                                        iconTint = MaterialTheme.colorScheme.primary,
                                        iconDescription = if (isEn) "Rating" else "Calificación"
                                    )
                                }
                                if (poi.destacado) {
                                    DetailChip(
                                        text = if (isEn) "Featured" else "Destacado",
                                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            }
                        }
                    }

                    item(key = "photos") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (photoUrl != null && !imageFailed) {
                                AsyncImage(
                                    model = photoUrl,
                                    contentDescription = if (isEn) {
                                        "Photo of ${poi.nombre}"
                                    } else {
                                        "Foto de ${poi.nombre}"
                                    },
                                    contentScale = ContentScale.Crop,
                                    onError = { imageFailed = true },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Place,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                            .copy(alpha = 0.75f),
                                        modifier = Modifier.size(56.dp)
                                    )
                                }
                                Text(
                                    text = if (isEn) {
                                        "Illustrative image"
                                    } else {
                                        "Imagen ilustrativa"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                        }
                    }

                    item(key = "plan") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            DetailSectionTitle(
                                text = if (isEn) "Plan your visit" else "Planea tu visita"
                            )
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(TrekkoDimens.CardCornerRadius),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                        .copy(alpha = 0.5f)
                                )
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        DetailPlanMetric(
                                            label = if (isEn) "Cost" else "Costo",
                                            value = costValue,
                                            caption = costCaption,
                                            icon = Icons.Default.Info,
                                            modifier = Modifier.weight(1f)
                                        )
                                        DetailPlanMetric(
                                            label = if (isEn) "Duration" else "Duración",
                                            value = durationValue,
                                            caption = if (isEn) {
                                                "Estimated duration"
                                            } else {
                                                "Duración estimada"
                                            },
                                            icon = Icons.Default.DateRange,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant
                                            .copy(alpha = 0.6f)
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DateRange,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = if (isEn) "Hours" else "Horario",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = horarioValue,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item(key = "about") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            DetailSectionTitle(
                                text = if (isEn) "About this place" else "Acerca del lugar"
                            )
                            Text(
                                text = descripcionValue,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    item(key = "directions") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            DetailSectionTitle(
                                text = if (isEn) "Getting there" else "Cómo llegar"
                            )
                            Card(
                                onClick = { onDirections(poi) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 56.dp),
                                shape = RoundedCornerShape(TrekkoDimens.CardCornerRadius),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(
                                                MaterialTheme.colorScheme.primaryContainer
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Place,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = if (isEn) "Address" else "Dirección",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = direccionValue,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = locationText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (onOpenMap != null) {
                                OutlinedButton(
                                    onClick = onOpenMap,
                                    shape = RoundedCornerShape(TrekkoDimens.CardCornerRadius),
                                    border = BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = TrekkoDimens.MinTouchTarget)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        if (isEn) {
                                            "Explore Trekko map"
                                        } else {
                                            "Explorar mapa de Trekko"
                                        }
                                    )
                                }
                            }
                        }
                    }

                    item(key = "contact") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            DetailSectionTitle(
                                text = if (isEn) "Contact" else "Contacto"
                            )
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(TrekkoDimens.CardCornerRadius),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Column {
                                    DetailContactRow(
                                        icon = Icons.Default.Call,
                                        title = if (isEn) "Phone" else "Teléfono",
                                        subtitle = poi.telefono.trim().ifBlank { notSpecified },
                                        enabled = canCall,
                                        onClick = { onCall(poi) }
                                    )
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                    DetailContactRow(
                                        icon = Icons.AutoMirrored.Filled.Send,
                                        title = "WhatsApp",
                                        subtitle = poi.whatsapp.trim().ifBlank { notSpecified },
                                        enabled = canWhatsApp,
                                        onClick = { onWhatsApp(poi) }
                                    )
                                }
                            }
                        }
                    }

                    item(key = "fact_sheet") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            DetailSectionTitle(text = t(R.string.poi_detail_title))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(TrekkoDimens.CardCornerRadius),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                        .copy(alpha = 0.5f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(
                                                MaterialTheme.colorScheme.primaryContainer
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = if (isEn) "Author" else "Autor",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = authorValue,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (data.relatedPois.isNotEmpty()) {
                        item(key = "related_header") {
                            DetailSectionTitle(
                                text = if (isEn) {
                                    "More in ${data.municipalityName}"
                                } else {
                                    "Más en ${data.municipalityName}"
                                }
                            )
                        }
                        items(data.relatedPois, key = { it.id }) { related ->
                            Card(
                                onClick = { onRelatedPoiClick(related.id) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 56.dp),
                                shape = RoundedCornerShape(TrekkoDimens.CardCornerRadius),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(
                                                MaterialTheme.colorScheme.secondaryContainer
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Place,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = related.nombre,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = related.horario.trim().ifBlank { notSpecified },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = formatPoiCost(
                                            related.costo,
                                            related.unidadCosto,
                                            isEn
                                        ),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        textAlign = TextAlign.End
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun DetailChip(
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
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DetailPlanMetric(
    label: String,
    value: String,
    caption: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = caption,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DetailContactRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val contentAlpha = if (enabled) 1f else 0.45f
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .defaultMinSize(minHeight = 56.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary.copy(alpha = contentAlpha),
            modifier = Modifier.size(22.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = contentAlpha)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = contentAlpha)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PoiDetailScreenPreview() {
    val sample = DemoData.pois.first { it.id == "poi-presa-calles" }
    ProvideTrekkoLanguage {
        MaterialTheme {
            PoiDetailScreenContent(
                uiState = UiState.Success(
                    PoiDetailContent(
                        poi = sample,
                        categoryName = "Aventura",
                        municipalityName = "San José de Gracia",
                        relatedPois = DemoData.pois.filter { it.municipioId == "sjg" && it.id != sample.id }
                    )
                ),
                snackbarHostState = remember { SnackbarHostState() },
                onBack = {},
                onRetry = {},
                onCall = {},
                onWhatsApp = {},
                onDirections = {},
                onShare = { _, _ -> },
                onOpenMap = {},
                onRelatedPoiClick = {}
            )
        }
    }
}
