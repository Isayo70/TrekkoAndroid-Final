package mx.trekko.app.feature.profile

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
import mx.trekko.app.common.Validators
import mx.trekko.app.data.model.Poi
import mx.trekko.app.data.model.Route
import mx.trekko.app.data.repository.AuthRepository
import mx.trekko.app.data.repository.CatalogFilters
import mx.trekko.app.data.repository.CatalogRepository
import mx.trekko.app.data.repository.ItineraryRepository
import mx.trekko.app.data.repository.UserRepository
import mx.trekko.app.feature.home.HomeRoutesCatalog
import mx.trekko.app.navigation.SessionState

private data class LocalAccountOverrides(
    val editedName: String? = null,
    val removedSavedIds: Set<String> = emptySet()
)

@HiltViewModel
class AccountViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val catalogRepository: CatalogRepository,
    private val itineraryRepository: ItineraryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<AccountContent>>(UiState.Loading)
    val uiState: StateFlow<UiState<AccountContent>> = _uiState.asStateFlow()

    private val _editState = MutableStateFlow(ProfileEditUiState())
    val editState: StateFlow<ProfileEditUiState> = _editState.asStateFlow()

    private val _isLoggingOut = MutableStateFlow(false)
    val isLoggingOut: StateFlow<Boolean> = _isLoggingOut.asStateFlow()

    private val localOverrides = MutableStateFlow(LocalAccountOverrides())

    private var observeJob: Job? = null
    private var currentSession: SessionState.LoggedIn? = null

    fun observeAccount(session: SessionState.LoggedIn) {
        if (currentSession == session && observeJob?.isActive == true) return
        currentSession = session
        loadAccount(session)
    }

    fun retry() {
        val session = currentSession ?: return
        loadAccount(session)
    }

    private fun loadAccount(session: SessionState.LoggedIn) {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                userRepository.ensureProfile(
                    uid = session.userId,
                    nombre = session.nombre,
                    correo = session.correo
                )

                val categoryNames = catalogRepository.getCategories()
                    .associate { it.id to it.nombre }
                val municipalityNames = catalogRepository.getMunicipalities()
                    .associate { it.id to it.nombre }

                combine(
                    userRepository.observeProfile(session.userId),
                    catalogRepository.observePois(CatalogFilters()),
                    itineraryRepository.observeSaved(),
                    localOverrides,
                    catalogRepository.observeRoutes().catch { emit(emptyList()) }
                ) { profile, pois, itineraries, overrides, remoteRoutes ->
                    val effectiveName = overrides.editedName
                        ?: profile?.nombre?.takeIf { it.isNotBlank() }
                        ?: session.nombre
                    val effectiveEmail = profile?.correo?.takeIf { it.isNotBlank() }
                        ?: session.correo
                    val effectiveMode = profile?.modo?.takeIf { it.isNotBlank() }
                        ?: "explorador"

                    val rawSavedIds = profile?.savedIds.orEmpty()
                        .distinct()
                        .filterNot { it in overrides.removedSavedIds }

                    val effectiveRoutes = if (remoteRoutes.isNotEmpty()) {
                        remoteRoutes.filter { it.publicado }
                    } else {
                        HomeRoutesCatalog.defaultRoutes.filter { it.publicado }
                    }

                    val resolvedItems = resolveSavedItems(
                        savedIds = rawSavedIds,
                        pois = pois.filter { it.publicado },
                        routes = effectiveRoutes,
                        categoryNames = categoryNames,
                        municipalityNames = municipalityNames
                    )

                    AccountContent(
                        uid = session.userId,
                        nombre = effectiveName,
                        correo = effectiveEmail,
                        modo = effectiveMode,
                        savedItems = resolvedItems,
                        savedItinerariesCount = itineraries.size
                    )
                }.catch { error ->
                    _uiState.value = UiState.Error(
                        message = error.message ?: "No se pudo cargar tu cuenta."
                    )
                }.collect { content ->
                    _uiState.value = UiState.Success(content)
                }
            } catch (error: Exception) {
                _uiState.value = UiState.Error(
                    message = error.message ?: "No se pudo cargar tu cuenta."
                )
            }
        }
    }

    fun prepareEditForm(fallbackSession: SessionState.LoggedIn? = null) {
        val account = (_uiState.value as? UiState.Success)?.data
        _editState.value = ProfileEditUiState(
            nombreInput = account?.nombre ?: fallbackSession?.nombre.orEmpty(),
            correo = account?.correo ?: fallbackSession?.correo.orEmpty(),
            modoLabel = account?.modoLabel ?: "Explorador",
            nombreError = null,
            isSaving = false,
            savedSuccessfully = false
        )
    }

    fun onNameInputChange(value: String) {
        _editState.update { current ->
            current.copy(
                nombreInput = value,
                nombreError = null,
                savedSuccessfully = false
            )
        }
    }

    fun saveEditedName() {
        val current = _editState.value
        if (current.isSaving) return

        val validationError = validateDisplayName(current.nombreInput)
        if (validationError != null) {
            _editState.update { it.copy(nombreError = validationError) }
            return
        }

        val cleanName = current.nombreInput.trim()
        val uid = currentSession?.userId
            ?: (_uiState.value as? UiState.Success)?.data?.uid
        if (uid.isNullOrBlank()) {
            _editState.update {
                it.copy(
                    isSaving = false,
                    savedSuccessfully = false,
                    nombreError = "No se pudo identificar tu cuenta. Vuelve a iniciar sesión."
                )
            }
            return
        }

        _editState.update {
            it.copy(
                isSaving = true,
                nombreError = null,
                savedSuccessfully = false
            )
        }

        viewModelScope.launch {
            val result = try {
                userRepository.updateName(uid, cleanName)
            } catch (error: Exception) {
                Result.failure(error)
            }
            result.fold(
                onSuccess = {
                    localOverrides.update { it.copy(editedName = cleanName) }
                    _editState.update {
                        it.copy(
                            nombreInput = cleanName,
                            isSaving = false,
                            nombreError = null,
                            savedSuccessfully = true
                        )
                    }
                },
                onFailure = { error ->
                    _editState.update {
                        it.copy(
                            isSaving = false,
                            savedSuccessfully = false,
                            nombreError = error.message?.takeIf { message -> message.isNotBlank() }
                                ?: "No se pudo guardar tu nombre. Intenta de nuevo."
                        )
                    }
                }
            )
        }
    }

    fun clearEditSavedFlag() {
        _editState.update { it.copy(savedSuccessfully = false) }
    }

    fun removeSavedItem(itemId: String) {
        localOverrides.update { current ->
            current.copy(removedSavedIds = current.removedSavedIds + itemId)
        }
    }

    fun logout() {
        if (_isLoggingOut.value) return
        viewModelScope.launch {
            _isLoggingOut.value = true
            try {
                authRepository.signOut()
            } finally {
                _isLoggingOut.value = false
            }
        }
    }

    companion object {
        private val forbiddenHtmlChars = setOf('<', '>')

        fun validateDisplayName(rawName: String): String? {
            val trimmed = rawName.trim()
            return when {
                trimmed.any { it in forbiddenHtmlChars } ->
                    "El nombre no puede contener caracteres HTML (< o >)."
                !Validators.isValidName(trimmed) ->
                    "Escribe un nombre entre 2 y 60 caracteres."
                else -> null
            }
        }

        fun resolveSavedItems(
            savedIds: List<String>,
            pois: List<Poi>,
            routes: List<Route>,
            categoryNames: Map<String, String>,
            municipalityNames: Map<String, String>
        ): List<SavedItemUi> {
            val poisById = pois.associateBy { it.id }
            val routesById = routes.associateBy { it.id }

            return savedIds.distinct().map { id ->
                when {
                    id.startsWith("poi-") -> {
                        val poi = poisById[id]
                        if (poi != null) {
                            SavedItemUi.PoiItem(
                                id = id,
                                poi = poi,
                                categoryLabel = categoryNames[poi.categoriaId] ?: poi.categoriaId,
                                municipalityLabel = municipalityNames[poi.municipioId]
                                    ?: poi.municipioId
                            )
                        } else {
                            SavedItemUi.UnavailableItem(id = id, typeLabel = "Lugar")
                        }
                    }

                    id.startsWith("route-") -> {
                        val route = routesById[id]
                        if (route != null) {
                            SavedItemUi.RouteItem(
                                id = id,
                                route = route,
                                municipalityLabel = municipalityNames[route.municipioId]
                                    ?: route.municipioId
                            )
                        } else {
                            SavedItemUi.UnavailableItem(id = id, typeLabel = "Ruta")
                        }
                    }

                    else -> SavedItemUi.UnavailableItem(id = id, typeLabel = "Elemento")
                }
            }
        }
    }
}