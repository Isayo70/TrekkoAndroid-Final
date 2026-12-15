package mx.trekko.app.feature.profile

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.trekko.app.R
import mx.trekko.app.common.UiState
import mx.trekko.app.data.fake.DemoData
import mx.trekko.app.feature.home.HomeRoutesCatalog
import mx.trekko.app.navigation.SessionState
import mx.trekko.app.ui.components.TrekkoBadge
import mx.trekko.app.ui.components.TrekkoEmptyView
import mx.trekko.app.ui.components.TrekkoPoiCard
import mx.trekko.app.ui.components.TrekkoPrimaryButton
import mx.trekko.app.ui.components.TrekkoRouteCard
import mx.trekko.app.ui.components.TrekkoSecondaryButton
import mx.trekko.app.ui.components.TrekkoSectionHeader
import mx.trekko.app.ui.components.TrekkoUiStateHost
import mx.trekko.app.ui.i18n.AppLanguage
import mx.trekko.app.ui.i18n.LanguageSelectorCard
import mx.trekko.app.ui.i18n.LocalAppLanguage
import mx.trekko.app.ui.i18n.ProvideTrekkoLanguage
import mx.trekko.app.ui.i18n.t
import mx.trekko.app.ui.theme.TrekkoDimens
import mx.trekko.app.ui.theme.TrekkoTheme

@Composable
fun ProfileScreen(
    session: SessionState.LoggedIn,
    onEditProfile: (() -> Unit)? = null,
    onPoiClick: (String) -> Unit = {},
    onRouteClick: (String) -> Unit = {},
    viewModel: AccountViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val editState by viewModel.editState.collectAsStateWithLifecycle()
    val isLoggingOut by viewModel.isLoggingOut.collectAsStateWithLifecycle()

    var showInlineEdit by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(session.userId, session.nombre, session.correo) {
        viewModel.observeAccount(session)
    }

    LaunchedEffect(editState.savedSuccessfully, showInlineEdit) {
        if (showInlineEdit && editState.savedSuccessfully) {
            viewModel.clearEditSavedFlag()
            showInlineEdit = false
        }
    }

    if (showInlineEdit) {
        ProfileEditScreenContent(
            state = editState,
            onNameChange = viewModel::onNameInputChange,
            onSave = viewModel::saveEditedName,
            onBack = { showInlineEdit = false }
        )
    } else {
        ProfileScreenContent(
            uiState = uiState,
            isLoggingOut = isLoggingOut,
            onRetry = viewModel::retry,
            onEditProfile = {
                if (onEditProfile != null) {
                    onEditProfile()
                } else {
                    viewModel.prepareEditForm(session)
                    showInlineEdit = true
                }
            },
            onRemoveSavedItem = viewModel::removeSavedItem,
            onPoiClick = onPoiClick,
            onRouteClick = onRouteClick,
            onConfirmLogout = viewModel::logout
        )
    }
}

@Composable
fun ProfileScreenContent(
    uiState: UiState<AccountContent>,
    isLoggingOut: Boolean,
    onRetry: () -> Unit,
    onEditProfile: () -> Unit,
    onRemoveSavedItem: (String) -> Unit,
    onPoiClick: (String) -> Unit,
    onRouteClick: (String) -> Unit,
    onConfirmLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEn = LocalAppLanguage.current.language == AppLanguage.EN
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        TrekkoUiStateHost(
            state = uiState,
            emptyTitle = if (isEn) "No account information" else "Sin información de cuenta",
            emptyDescription = if (isEn) {
                "We couldn't find your profile data."
            } else {
                "No encontramos los datos de tu perfil."
            },
            onRetry = onRetry,
            loadingMessage = if (isEn) "Loading your account..." else "Cargando tu cuenta...",
            modifier = Modifier.fillMaxSize()
        ) { content ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = TrekkoDimens.ScreenHorizontalPadding,
                    vertical = 20.dp
                ),
                verticalArrangement = Arrangement.spacedBy(TrekkoDimens.SectionSpacing)
            ) {
                item(key = "title") {
                    Text(
                        text = t(R.string.account_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                item(key = "profile_card") {
                    AccountSummaryCard(
                        content = content,
                        onEditProfile = onEditProfile
                    )
                }

                item(key = "language_selector") {
                    LanguageSelectorCard()
                }

                item(key = "stats") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(TrekkoDimens.ItemSpacing)
                    ) {
                        AccountStatCard(
                            value = content.savedCount.toString(),
                            label = t(R.string.account_saved),
                            modifier = Modifier.weight(1f)
                        )
                        AccountStatCard(
                            value = content.savedItinerariesCount.toString(),
                            label = t(R.string.itin_title),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item(key = "saved_header") {
                    TrekkoSectionHeader(
                        title = t(R.string.account_saved),
                        subtitle = if (isEn) {
                            "Favorite places and routes (${content.savedCount})"
                        } else {
                            "Lugares y rutas favoritas (${content.savedCount})"
                        }
                    )
                }

                if (content.savedItems.isEmpty()) {
                    item(key = "saved_empty") {
                        TrekkoEmptyView(
                            title = if (isEn) "No saved items yet" else "Aún no tienes guardados",
                            description = if (isEn) {
                                "Tap the heart on places or routes to access them quickly from your account."
                            } else {
                                "Marca lugares o rutas con el corazón para consultarlos rápido desde tu cuenta."
                            }
                        )
                    }
                } else {
                    items(content.savedItems, key = { it.id }) { item ->
                        when (item) {
                            is SavedItemUi.PoiItem -> TrekkoPoiCard(
                                poi = item.poi,
                                categoryLabel = item.categoryLabel,
                                municipalityLabel = item.municipalityLabel,
                                isSaved = true,
                                onToggleSave = { onRemoveSavedItem(item.id) },
                                onClick = { onPoiClick(item.poi.id) }
                            )

                            is SavedItemUi.RouteItem -> TrekkoRouteCard(
                                route = item.route,
                                municipalityLabel = item.municipalityLabel,
                                isSaved = true,
                                onToggleSave = { onRemoveSavedItem(item.id) },
                                onClick = { onRouteClick(item.route.id) }
                            )

                            is SavedItemUi.UnavailableItem -> UnavailableSavedCard(
                                item = item,
                                onRemove = { onRemoveSavedItem(item.id) }
                            )
                        }
                    }
                }

                item(key = "logout_section") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Spacer(modifier = Modifier.height(4.dp))
                        TrekkoPrimaryButton(
                            text = if (isLoggingOut) {
                                if (isEn) "Signing out..." else "Cerrando sesión..."
                            } else {
                                t(R.string.account_logout)
                            },
                            onClick = { showLogoutDialog = true },
                            loading = isLoggingOut
                        )
                        Text(
                            text = if (isEn) {
                                "Your email and account mode are read-only."
                            } else {
                                "Tu correo y modo de cuenta son de solo lectura."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { if (!isLoggingOut) showLogoutDialog = false },
            title = { Text(t(R.string.account_logout_title)) },
            text = { Text(t(R.string.account_logout_msg)) },
            confirmButton = {
                TextButton(
                    enabled = !isLoggingOut,
                    onClick = {
                        showLogoutDialog = false
                        onConfirmLogout()
                    }
                ) {
                    Text(if (isEn) "Sign out" else "Salir")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isLoggingOut,
                    onClick = { showLogoutDialog = false }
                ) {
                    Text(t(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun AccountSummaryCard(
    content: AccountContent,
    onEditProfile: () -> Unit
) {
    val isEn = LocalAppLanguage.current.language == AppLanguage.EN
    val initials = content.nombre
        .trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "T" }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(TrekkoDimens.CardCornerRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = content.nombre,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = content.correo,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TrekkoBadge(
                        text = if (isEn) "Mode: ${content.modoLabel}" else "Modo: ${content.modoLabel}",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            TrekkoSecondaryButton(
                text = t(R.string.account_edit),
                onClick = onEditProfile
            )
        }
    }
}

@Composable
private fun AccountStatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(TrekkoDimens.CardCornerRadius),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun UnavailableSavedCard(
    item: SavedItemUi.UnavailableItem,
    onRemove: () -> Unit
) {
    val isEn = LocalAppLanguage.current.language == AppLanguage.EN

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(TrekkoDimens.CardCornerRadius),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = if (isEn) "Unavailable" else "No disponible",
                tint = MaterialTheme.colorScheme.error
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isEn) "No longer available" else "Ya no disponible",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isEn) {
                        "${item.typeLabel} removed or unpublished (${item.id})"
                    } else {
                        "${item.typeLabel} eliminado o sin publicar (${item.id})"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(TrekkoDimens.MinTouchTarget)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = if (isEn) "Remove unavailable item" else "Quitar elemento no disponible",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Cuenta - Claro")
@Composable
private fun ProfileScreenLightPreview() {
    val samplePoi = DemoData.pois.first { it.id == "poi-presa-calles" }
    val sampleRoute = HomeRoutesCatalog.defaultRoutes.first()

    ProvideTrekkoLanguage {
        TrekkoTheme(darkTheme = false) {
            ProfileScreenContent(
                uiState = UiState.Success(
                    AccountContent(
                        uid = "uid_demo_001",
                        nombre = "Harold Isai",
                        correo = "demo@trekko.mx",
                        modo = "explorador",
                        savedItems = listOf(
                            SavedItemUi.PoiItem(
                                id = samplePoi.id,
                                poi = samplePoi,
                                categoryLabel = "Aventura",
                                municipalityLabel = "San José de Gracia"
                            ),
                            SavedItemUi.RouteItem(
                                id = sampleRoute.id,
                                route = sampleRoute,
                                municipalityLabel = "San José de Gracia"
                            ),
                            SavedItemUi.UnavailableItem(
                                id = "poi-eliminado-demo",
                                typeLabel = "Lugar"
                            )
                        ),
                        savedItinerariesCount = 2
                    )
                ),
                isLoggingOut = false,
                onRetry = {},
                onEditProfile = {},
                onRemoveSavedItem = {},
                onPoiClick = {},
                onRouteClick = {},
                onConfirmLogout = {}
            )
        }
    }
}