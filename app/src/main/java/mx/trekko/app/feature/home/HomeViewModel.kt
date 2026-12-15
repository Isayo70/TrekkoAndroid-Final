package mx.trekko.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.trekko.app.common.UiState
import mx.trekko.app.data.model.Poi
import mx.trekko.app.data.model.Route
import mx.trekko.app.data.repository.CatalogFilters
import mx.trekko.app.data.repository.CatalogRepository
import mx.trekko.app.data.repository.UserRepository

private data class HomeFilters(
    val query: String = "",
    val municipalityId: String? = null,
    val categoryId: String? = null
)

private data class HomeUserSnapshot(
    val savedIds: Set<String> = emptySet(),
    val nombre: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val catalogRepository: CatalogRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<HomeContent>>(UiState.Loading)
    val uiState: StateFlow<UiState<HomeContent>> = _uiState.asStateFlow()

    private val filters = MutableStateFlow(HomeFilters())
    private val remoteUser = MutableStateFlow(HomeUserSnapshot())
    private val localSavedOverrides = MutableStateFlow(emptyMap<String, Boolean>())

    private var loadJob: Job? = null
    private var userJob: Job? = null
    private var observedUid: String? = null

    init {
        loadHome()
    }

    fun observeUser(uid: String) {
        if (uid.isBlank() || observedUid == uid) return
        observedUid = uid
        userJob?.cancel()
        userJob = viewModelScope.launch {
            userRepository.observeProfile(uid)
                .catch { /* Mantiene el estado local si el perfil remoto no responde */ }
                .collect { profile ->
                    remoteUser.value = HomeUserSnapshot(
                        savedIds = profile?.savedIds?.toSet().orEmpty(),
                        nombre = profile?.nombre?.trim()?.takeIf { it.isNotBlank() }
                    )
                }
        }
    }

    fun loadHome() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                val municipalities = catalogRepository.getMunicipalities()
                    .filter { it.activo }
                    .sortedBy { it.orden }
                val categories = catalogRepository.getCategories()
                    .filter { it.activo }
                    .sortedBy { it.orden }

                val municipalityNames = municipalities.associate { it.id to it.nombre }
                val categoryNames = categories.associate { it.id to it.nombre }

                combine(
                    catalogRepository.observePois(CatalogFilters()),
                    filters,
                    remoteUser,
                    localSavedOverrides,
                    catalogRepository.observeRoutes().catch { emit(emptyList()) }
                ) { allPois, currentFilters, remoteProfile, overrides, remoteRoutes ->
                    val publishedPois = allPois.filter { it.publicado }
                    val filteredPois = filterPois(
                        pois = publishedPois,
                        filters = currentFilters,
                        municipalityNames = municipalityNames
                    )

                    val explicitlyFeatured = filteredPois
                        .filter { it.destacado }
                        .sortedBy { it.nombre }

                    val featuredPois = when {
                        explicitlyFeatured.isNotEmpty() -> explicitlyFeatured
                        publishedPois.none { it.destacado } -> filteredPois
                            .filter { it.categoriaId != "hospedaje" }
                            .sortedWith(
                                compareByDescending<Poi> { it.calificacion }
                                    .thenBy { it.nombre }
                            )
                            .take(6)

                        else -> emptyList()
                    }

                    val lodgingPois = filteredPois
                        .filter { it.categoriaId == "hospedaje" }
                        .sortedBy { it.nombre }

                    val effectiveRoutes = if (remoteRoutes.isNotEmpty()) {
                        remoteRoutes.filter { it.publicado }
                    } else {
                        HomeRoutesCatalog.defaultRoutes.filter { it.publicado }
                    }

                    val routes = filterRoutes(
                        routes = effectiveRoutes,
                        filters = currentFilters,
                        municipalityNames = municipalityNames
                    ).sortedByDescending { it.calificacion }

                    val effectiveSavedIds = buildSet {
                        addAll(remoteProfile.savedIds)
                        overrides.forEach { (id, saved) ->
                            if (saved) add(id) else remove(id)
                        }
                    }

                    HomeContent(
                        municipalities = municipalities,
                        categories = categories,
                        selectedMunicipalityId = currentFilters.municipalityId,
                        selectedCategoryId = currentFilters.categoryId,
                        searchQuery = currentFilters.query,
                        featuredPois = featuredPois,
                        lodgingPois = lodgingPois,
                        routes = routes,
                        savedIds = effectiveSavedIds,
                        categoryNames = categoryNames,
                        municipalityNames = municipalityNames,
                        userName = remoteProfile.nombre.orEmpty()
                    )
                }.catch { error ->
                    _uiState.value = UiState.Error(
                        message = error.message ?: "No se pudo cargar el inicio."
                    )
                }.collect { content ->
                    _uiState.value = if (content.hasAnyResults || content.hasActiveFilters) {
                        UiState.Success(content)
                    } else {
                        UiState.Empty
                    }
                }
            } catch (error: Exception) {
                _uiState.value = UiState.Error(
                    message = error.message ?: "No se pudo cargar el inicio."
                )
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        filters.update { it.copy(query = query) }
    }

    fun onSelectMunicipality(municipalityId: String?) {
        filters.update { current ->
            val next = if (current.municipalityId == municipalityId) null else municipalityId
            current.copy(municipalityId = next)
        }
    }

    fun onSelectCategory(categoryId: String?) {
        filters.update { current ->
            val next = if (current.categoryId == categoryId) null else categoryId
            current.copy(categoryId = next)
        }
    }

    fun clearFilters() {
        filters.value = HomeFilters()
    }

    fun onToggleSaved(itemId: String) {
        val currentState = (_uiState.value as? UiState.Success)?.data ?: return
        val nextSaved = itemId !in currentState.savedIds
        localSavedOverrides.update { it + (itemId to nextSaved) }
    }

    private fun filterPois(
        pois: List<Poi>,
        filters: HomeFilters,
        municipalityNames: Map<String, String>
    ): List<Poi> {
        val query = filters.query.trim()
        return pois.filter { poi ->
            val matchesMunicipality = filters.municipalityId == null ||
                    poi.municipioId == filters.municipalityId
            val matchesCategory = filters.categoryId == null ||
                    poi.categoriaId == filters.categoryId
            val matchesQuery = query.isBlank() ||
                    poi.nombre.contains(query, ignoreCase = true) ||
                    poi.descripcion.contains(query, ignoreCase = true) ||
                    municipalityNames[poi.municipioId].orEmpty().contains(query, ignoreCase = true)

            matchesMunicipality && matchesCategory && matchesQuery
        }
    }

    private fun filterRoutes(
        routes: List<Route>,
        filters: HomeFilters,
        municipalityNames: Map<String, String>
    ): List<Route> {
        val query = filters.query.trim()
        return routes.filter { route ->
            val matchesMunicipality = filters.municipalityId == null ||
                    route.municipioId == filters.municipalityId
            val matchesCategory = filters.categoryId == null ||
                    route.categoriaId == filters.categoryId
            val matchesQuery = query.isBlank() ||
                    route.titulo.contains(query, ignoreCase = true) ||
                    route.descripcion.contains(query, ignoreCase = true) ||
                    municipalityNames[route.municipioId].orEmpty().contains(query, ignoreCase = true)

            matchesMunicipality && matchesCategory && matchesQuery
        }
    }
}