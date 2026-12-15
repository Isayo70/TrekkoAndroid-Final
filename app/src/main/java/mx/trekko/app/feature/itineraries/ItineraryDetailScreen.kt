package mx.trekko.app.feature.itineraries

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.trekko.app.common.Formatters
import mx.trekko.app.data.model.ItineraryStop
import mx.trekko.app.ui.i18n.AppLanguage
import mx.trekko.app.ui.i18n.LocalAppLanguage

private val DetailDeepBlue = Color(0xFF0A3641)
private val DetailGreen = Color(0xFF00A86B)
private val DetailBorder = Color(0xFFE0E4E8)

@Composable
fun ItineraryDetailScreen(
    itineraryId: String,
    onBack: () -> Unit,
    viewModel: ItinerariesViewModel = hiltViewModel()
) {
    val state by viewModel.detailState.collectAsStateWithLifecycle()
    val isEn = LocalAppLanguage.current.language == AppLanguage.EN

    LaunchedEffect(itineraryId) {
        viewModel.loadItinerary(itineraryId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = if (isEn) "Back" else "Volver",
                    tint = DetailDeepBlue
                )
            }
            Text(
                text = if (isEn) "Itinerary details" else "Detalle del itinerario",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = DetailDeepBlue
            )
        }

        when {
            state.isLoading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = DetailGreen)
                }
            }

            state.itinerary == null -> {
                Text(
                    text = if (isEn) "Itinerary not found." else "No se encontró el itinerario.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Gray
                )
            }

            else -> {
                val itinerary = state.itinerary!!
                Card(
                    colors = CardDefaults.cardColors(containerColor = DetailDeepBlue),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = itinerary.titulo,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = itinerary.descripcion,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isEn) {
                                    "Cost: ${Formatters.money(itinerary.costoTotal)}"
                                } else {
                                    "Costo: ${Formatters.money(itinerary.costoTotal)}"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF7CF2C2)
                            )
                            Text(
                                text = if (isEn) {
                                    "Duration: ${Formatters.duration(itinerary.duracionTotalMin)}"
                                } else {
                                    "Duración: ${Formatters.duration(itinerary.duracionTotalMin)}"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White
                            )
                        }
                    }
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(itinerary.paradas, key = { "${it.orden}-${it.poiId}" }) { stop ->
                        StopItemCard(stop = stop, isEn = isEn)
                    }
                }

                state.savedMessage?.let { msg ->
                    val displayMsg = if (isEn && msg.contains("guardado", ignoreCase = true)) {
                        "Itinerary saved offline on your device"
                    } else {
                        msg
                    }
                    Text(
                        text = displayMsg,
                        color = DetailGreen,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Button(
                    onClick = { viewModel.saveOffline(itinerary) },
                    colors = ButtonDefaults.buttonColors(containerColor = DetailGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(Modifier.padding(horizontal = 4.dp))
                    Text(
                        text = if (isEn) {
                            "Save offline (Room)"
                        } else {
                            "Guardar sin conexión (Room)"
                        },
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun StopItemCard(stop: ItineraryStop, isEn: Boolean) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, DetailBorder),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = DetailGreen.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "${stop.orden}. ${stop.horaInicio}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = DetailGreen,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = if (stop.costo == 0.0) {
                        if (isEn) "Free" else "Gratis"
                    } else {
                        Formatters.money(stop.costo)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = DetailDeepBlue
                )
            }
            Text(
                text = stop.poiNombre,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DetailDeepBlue
            )
            if (stop.poiDescripcion.isNotBlank()) {
                Text(
                    text = stop.poiDescripcion,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
            Text(
                text = if (isEn) {
                    "Estimated visit: ${Formatters.duration(stop.duracionMin)}"
                } else {
                    "Visita estimada: ${Formatters.duration(stop.duracionMin)}"
                },
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray
            )
        }
    }
}