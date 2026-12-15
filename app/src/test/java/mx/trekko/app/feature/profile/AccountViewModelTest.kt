package mx.trekko.app.feature.profile

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import mx.trekko.app.auth.AuthSession
import mx.trekko.app.common.UiState
import mx.trekko.app.data.fake.DemoData
import mx.trekko.app.data.fake.FakeCatalogRepository
import mx.trekko.app.data.fake.FakeUserRepository
import mx.trekko.app.data.model.Itinerary
import mx.trekko.app.data.model.UserProfile
import mx.trekko.app.data.repository.AuthRepository
import mx.trekko.app.data.repository.ItineraryRepository
import mx.trekko.app.data.repository.ItineraryRequest
import mx.trekko.app.data.repository.UserRepository
import mx.trekko.app.feature.home.HomeRoutesCatalog
import mx.trekko.app.navigation.SessionState
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AccountViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun validateDisplayName_validaLongitudYHtml() {
        assertNull(AccountViewModel.validateDisplayName("Harold Isai"))
        assertNotNull(AccountViewModel.validateDisplayName("A"))
        assertNotNull(AccountViewModel.validateDisplayName("   "))
        assertNotNull(AccountViewModel.validateDisplayName("<b>Harold</b>"))
        assertNotNull(AccountViewModel.validateDisplayName("A".repeat(61)))
    }

    @Test
    fun resolveSavedItems_resuelvePoiRutaYElementoNoDisponibleSinDuplicados() {
        val result = AccountViewModel.resolveSavedItems(
            savedIds = listOf(
                "poi-presa-calles",
                "poi-presa-calles",
                "route-sjg-2-dias",
                "poi-inexistente-999",
                "route-inexistente-999"
            ),
            pois = DemoData.pois,
            routes = HomeRoutesCatalog.defaultRoutes,
            categoryNames = DemoData.categories.associate { it.id to it.nombre },
            municipalityNames = DemoData.municipalities.associate { it.id to it.nombre }
        )

        assertEquals(4, result.size)
        assertTrue(result[0] is SavedItemUi.PoiItem)
        assertTrue(result[1] is SavedItemUi.RouteItem)
        assertTrue(result[2] is SavedItemUi.UnavailableItem)
        assertTrue(result[3] is SavedItemUi.UnavailableItem)
    }

    @Test
    fun saveEditedNameYLogout_actualizanEstadoYCierranSesion() = runTest {
        val fakeAuth = StubAuthRepository()
        val viewModel = AccountViewModel(
            authRepository = fakeAuth,
            userRepository = FakeUserRepository(),
            catalogRepository = FakeCatalogRepository(),
            itineraryRepository = StubItineraryRepository()
        )
        val session = SessionState.LoggedIn(
            userId = "uid_demo_001",
            nombre = "Usuario Demo",
            correo = "demo@trekko.mx"
        )

        viewModel.observeAccount(session)
        viewModel.prepareEditForm(session)
        viewModel.onNameInputChange("Harold Almonaci")
        viewModel.saveEditedName()

        val content = (viewModel.uiState.value as UiState.Success).data
        assertEquals("Harold Almonaci", content.nombre)
        assertEquals("demo@trekko.mx", content.correo)
        assertEquals("Explorador", content.modoLabel)

        viewModel.logout()
        assertTrue(fakeAuth.signedOut)
    }

    @Test
    fun saveEditedName_persisteNombreYSeReflejaEnNuevoViewModel() = runTest {
        val fakeUser = FakeUserRepository()
        val session = SessionState.LoggedIn(
            userId = "uid_demo_001",
            nombre = "Usuario Demo",
            correo = "demo@trekko.mx"
        )
        val viewModel = AccountViewModel(
            authRepository = StubAuthRepository(),
            userRepository = fakeUser,
            catalogRepository = FakeCatalogRepository(),
            itineraryRepository = StubItineraryRepository()
        )

        viewModel.observeAccount(session)
        viewModel.prepareEditForm(session)
        viewModel.onNameInputChange("  Harold Almonaci  ")
        viewModel.saveEditedName()

        assertTrue(viewModel.editState.value.savedSuccessfully)
        assertNull(viewModel.editState.value.nombreError)
        assertEquals("Harold Almonaci", viewModel.editState.value.nombreInput)
        assertEquals(
            "Harold Almonaci",
            fakeUser.observeProfile(session.userId).first()?.nombre
        )

        val secondViewModel = AccountViewModel(
            authRepository = StubAuthRepository(),
            userRepository = fakeUser,
            catalogRepository = FakeCatalogRepository(),
            itineraryRepository = StubItineraryRepository()
        )
        secondViewModel.observeAccount(session)
        val content = (secondViewModel.uiState.value as UiState.Success).data
        assertEquals("Harold Almonaci", content.nombre)
    }

    @Test
    fun saveEditedName_cuandoFallaPersistenciaMuestraErrorYNoMarcaExito() = runTest {
        val failingUser = object : UserRepository {
            override fun observeProfile(uid: String): Flow<UserProfile?> = flowOf(null)
            override suspend fun ensureProfile(
                uid: String,
                nombre: String,
                correo: String
            ): Result<Unit> = Result.success(Unit)

            override suspend fun updateName(uid: String, nombre: String): Result<Unit> =
                Result.failure(IllegalStateException("Sin conexión"))
        }
        val session = SessionState.LoggedIn(
            userId = "uid_demo_001",
            nombre = "Usuario Demo",
            correo = "demo@trekko.mx"
        )
        val viewModel = AccountViewModel(
            authRepository = StubAuthRepository(),
            userRepository = failingUser,
            catalogRepository = FakeCatalogRepository(),
            itineraryRepository = StubItineraryRepository()
        )

        viewModel.observeAccount(session)
        viewModel.prepareEditForm(session)
        viewModel.onNameInputChange("Harold Almonaci")
        viewModel.saveEditedName()

        val editState = viewModel.editState.value
        assertFalse(editState.isSaving)
        assertFalse(editState.savedSuccessfully)
        assertEquals("Sin conexión", editState.nombreError)
        val content = (viewModel.uiState.value as UiState.Success).data
        assertEquals("Usuario Demo", content.nombre)
    }

    private class StubAuthRepository : AuthRepository {
        var signedOut = false
        override val session: Flow<AuthSession?> = MutableStateFlow(null)
        override suspend fun signIn(email: String, password: String): Result<Unit> = Result.success(Unit)
        override suspend fun signUp(nombre: String, email: String, password: String): Result<Unit> = Result.success(Unit)
        override suspend fun signOut() {
            signedOut = true
        }
    }

    private class StubItineraryRepository : ItineraryRepository {
        override suspend fun generate(request: ItineraryRequest): Result<Itinerary> =
            Result.failure(UnsupportedOperationException())

        override suspend fun save(itinerary: Itinerary): Result<String> = Result.success(itinerary.id)
        override fun observeSaved(): Flow<List<Itinerary>> = flowOf(emptyList())
        override suspend fun getById(id: String): Itinerary? = null
    }
}