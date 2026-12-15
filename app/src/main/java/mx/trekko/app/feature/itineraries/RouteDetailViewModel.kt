package mx.trekko.app.feature.itineraries

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import mx.trekko.app.common.UiState
import mx.trekko.app.data.fake.DemoData
import mx.trekko.app.data.model.Route
import mx.trekko.app.data.repository.CatalogRepository
import mx.trekko.app.feature.home.HomeRoutesCatalog

data class RouteDetailContent(
    val route: Route,
    val categoryName: String,
    val municipalityName: String
)

@HiltViewModel
class RouteDetailViewModel @Inject constructor(
    private val catalogRepository: CatalogRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<RouteDetailContent>>(UiState.Loading)
    val uiState: StateFlow<UiState<RouteDetailContent>> = _uiState.asStateFlow()

    private var currentRouteId: String? = null
    private var loadJob: Job? = null

    fun loadRoute(routeId: String) {
        if (routeId.isBlank()) {
            _uiState.value = UiState.Error("Identificador de ruta inválido.")
            return
        }
        if (currentRouteId == routeId && _uiState.value is UiState.Success) return
        currentRouteId = routeId
        fetchRoute(routeId)
    }

    fun retry() {
        val id = currentRouteId ?: return
        fetchRoute(id)
    }

    private fun fetchRoute(routeId: String) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = UiState.Loading

            val remoteRoutes = try {
                catalogRepository.observeRoutes().first()
            } catch (error: CancellationException) {
                throw error
            } catch (_: Throwable) {
                emptyList()
            }

            val route = remoteRoutes.firstOrNull { it.id == routeId }
                ?: HomeRoutesCatalog.defaultRoutes.firstOrNull { it.id == routeId }

            if (route == null) {
                _uiState.value = UiState.Error(
                    message = "No encontramos la información de esta ruta."
                )
                return@launch
            }

            val categories = try {
                catalogRepository.getCategories()
            } catch (error: CancellationException) {
                throw error
            } catch (_: Throwable) {
                emptyList()
            }.ifEmpty { DemoData.categories }

            val municipalities = try {
                catalogRepository.getMunicipalities()
            } catch (error: CancellationException) {
                throw error
            } catch (_: Throwable) {
                emptyList()
            }.ifEmpty { DemoData.municipalities }

            val categoryNames = categories.associate { it.id to it.nombre }
            val municipalityNames = municipalities.associate { it.id to it.nombre }

            _uiState.value = UiState.Success(
                RouteDetailContent(
                    route = route,
                    categoryName = categoryNames[route.categoriaId] ?: route.categoriaId,
                    municipalityName = municipalityNames[route.municipioId] ?: route.municipioId
                )
            )
        }
    }
}
