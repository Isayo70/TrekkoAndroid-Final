package mx.trekko.app.feature.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.trekko.app.R
import mx.trekko.app.common.UiState
import mx.trekko.app.data.fake.DemoData
import mx.trekko.app.navigation.SessionState
import mx.trekko.app.ui.components.TrekkoEmptyView
import mx.trekko.app.ui.components.TrekkoPoiCard
import mx.trekko.app.ui.components.TrekkoRouteCard
import mx.trekko.app.ui.components.TrekkoSectionHeader
import mx.trekko.app.ui.components.TrekkoUiStateHost
import mx.trekko.app.ui.i18n.AppLanguage
import mx.trekko.app.ui.i18n.LanguageToggleChip
import mx.trekko.app.ui.i18n.LocalAppLanguage
import mx.trekko.app.ui.i18n.ProvideTrekkoLanguage
import mx.trekko.app.ui.i18n.t
import mx.trekko.app.ui.theme.TrekkoDimens
import mx.trekko.app.ui.theme.TrekkoTheme

@Composable
fun HomeScreen(
    session: SessionState.LoggedIn,
    onCatalog: () -> Unit,
    onItineraries: () -> Unit,
    onProfile: () -> Unit,
    onPoiClick: (String) -> Unit = { onCatalog() },
    onRouteClick: (String) -> Unit = { onItineraries() },
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(session.userId) {
        viewModel.observeUser(session.userId)
    }

    HomeScreenContent(
        userName = session.nombre.ifBlank { session.correo.substringBefore("@") },
        uiState = uiState,
        onRetry = viewModel::loadHome,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onSelectMunicipality = viewModel::onSelectMunicipality,
        onSelectCategory = viewModel::onSelectCategory,
        onClearFilters = viewModel::clearFilters,
        onToggleSaved = viewModel::onToggleSaved,
        onCatalog = onCatalog,
        onItineraries = onItineraries,
        onProfile = onProfile,
        onPoiClick = onPoiClick,
        onRouteClick = onRouteClick
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreenContent(
    userName: String,
    uiState: UiState<HomeContent>,
    onRetry: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectMunicipality: (String?) -> Unit,
    onSelectCategory: (String?) -> Unit,
    onClearFilters: () -> Unit,
    onToggleSaved: (String) -> Unit,
    onCatalog: () -> Unit,
    onItineraries: () -> Unit,
    onProfile: () -> Unit,
    onPoiClick: (String) -> Unit,
    onRouteClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isEn = LocalAppLanguage.current.language == AppLanguage.EN

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        TrekkoUiStateHost(
            state = uiState,
            emptyTitle = t(R.string.empty_results),
            emptyDescription = if (isEn) {
                "There are no published places to show on Home yet."
            } else {
                "Aún no hay lugares publicados para mostrar en Inicio."
            },
            onRetry = onRetry,
            loadingMessage = if (isEn) {
                "Loading destinations in Aguascalientes..."
            } else {
                "Cargando destinos de Aguascalientes..."
            },
            modifier = Modifier.fillMaxSize()
        ) { content ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "header") {
                    HomeHeader(
                        userName = content.userName.ifBlank { userName },
                        onProfile = onProfile,
                        modifier = Modifier.padding(horizontal = TrekkoDimens.ScreenHorizontalPadding)
                    )
                }

                stickyHeader(key = "search") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        OutlinedTextField(
                            value = content.searchQuery,
                            onValueChange = onSearchQueryChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = TrekkoDimens.ScreenHorizontalPadding,
                                    end = TrekkoDimens.ScreenHorizontalPadding,
                                    top = 4.dp,
                                    bottom = 8.dp
                                ),
                            placeholder = {
                                Text(
                                    text = t(R.string.home_search_hint),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            },
                            trailingIcon = {
                                if (content.searchQuery.isNotBlank()) {
                                    IconButton(
                                        onClick = { onSearchQueryChange("") },
                                        modifier = Modifier.size(TrekkoDimens.MinTouchTarget)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = if (isEn) "Clear search" else "Limpiar búsqueda"
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = if (isEn) "Search" else "Buscar"
                                    )
                                }
                            },
                            singleLine = true,
                            shape = CircleShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = Color.Transparent,
                                cursorColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }

                item(key = "quick_actions") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = TrekkoDimens.ScreenHorizontalPadding),
                        horizontalArrangement = Arrangement.spacedBy(TrekkoDimens.ItemSpacing)
                    ) {
                        QuickActionPill(
                            title = t(R.string.home_quick_directory),
                            icon = Icons.AutoMirrored.Filled.List,
                            onClick = onCatalog
                        )
                        QuickActionPill(
                            title = t(R.string.home_quick_itineraries),
                            icon = Icons.Default.Star,
                            onClick = onItineraries
                        )
                    }
                }

                if (content.municipalities.isNotEmpty()) {
                    item(key = "municipalities") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            HomeFilterTitle(
                                text = t(R.string.home_municipalities),
                                modifier = Modifier.padding(horizontal = TrekkoDimens.ScreenHorizontalPadding)
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = TrekkoDimens.ScreenHorizontalPadding),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                item(key = "mun_all") {
                                    FilterChip(
                                        selected = content.selectedMunicipalityId == null,
                                        onClick = { onSelectMunicipality(null) },
                                        label = { Text(t(R.string.home_all)) },
                                        leadingIcon = {
                                            if (content.selectedMunicipalityId == null) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    )
                                }
                                items(content.municipalities, key = { it.id }) { municipality ->
                                    val selected = content.selectedMunicipalityId == municipality.id
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectMunicipality(municipality.id) },
                                        label = { Text(municipality.nombre) },
                                        leadingIcon = {
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                if (content.categories.isNotEmpty()) {
                    item(key = "categories") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            HomeFilterTitle(
                                text = t(R.string.home_categories_label),
                                modifier = Modifier.padding(horizontal = TrekkoDimens.ScreenHorizontalPadding)
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = TrekkoDimens.ScreenHorizontalPadding),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                item(key = "cat_all") {
                                    FilterChip(
                                        selected = content.selectedCategoryId == null,
                                        onClick = { onSelectCategory(null) },
                                        label = { Text(t(R.string.home_all_categories)) },
                                        leadingIcon = {
                                            if (content.selectedCategoryId == null) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    )
                                }
                                items(content.categories, key = { it.id }) { category ->
                                    val selected = content.selectedCategoryId == category.id
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectCategory(category.id) },
                                        label = { Text(category.nombre) },
                                        leadingIcon = {
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                if (!content.hasAnyResults && content.hasActiveFilters) {
                    item(key = "empty_filters") {
                        TrekkoEmptyView(
                            title = t(R.string.empty_results),
                            description = if (isEn) {
                                "No places or routes match the selected filters."
                            } else {
                                "No encontramos lugares ni rutas con los filtros seleccionados."
                            },
                            actionLabel = t(R.string.home_clear_filters),
                            onAction = onClearFilters
                        )
                    }
                } else {
                    if (content.routes.isNotEmpty()) {
                        item(key = "routes_section") {
                            Column(verticalArrangement = Arrangement.spacedBy(TrekkoDimens.ItemSpacing)) {
                                HomeSectionHeader(
                                    title = t(R.string.home_routes),
                                    subtitle = t(R.string.home_routes_sub),
                                    modifier = Modifier.padding(horizontal = TrekkoDimens.ScreenHorizontalPadding)
                                )
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = TrekkoDimens.ScreenHorizontalPadding),
                                    horizontalArrangement = Arrangement.spacedBy(TrekkoDimens.ItemSpacing)
                                ) {
                                    items(content.routes, key = { it.id }) { route ->
                                        TrekkoRouteCard(
                                            route = route,
                                            municipalityLabel = content.municipalityNames[route.municipioId]
                                                ?: route.municipioId,
                                            isSaved = route.id in content.savedIds,
                                            onToggleSave = { onToggleSaved(route.id) },
                                            onClick = { onRouteClick(route.id) },
                                            modifier = Modifier.width(300.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (content.featuredPois.isNotEmpty()) {
                        item(key = "featured_section") {
                            Column(verticalArrangement = Arrangement.spacedBy(TrekkoDimens.ItemSpacing)) {
                                HomeSectionHeader(
                                    title = t(R.string.home_featured),
                                    subtitle = t(R.string.home_featured_sub),
                                    modifier = Modifier.padding(horizontal = TrekkoDimens.ScreenHorizontalPadding)
                                )
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = TrekkoDimens.ScreenHorizontalPadding),
                                    horizontalArrangement = Arrangement.spacedBy(TrekkoDimens.ItemSpacing)
                                ) {
                                    items(content.featuredPois, key = { it.id }) { poi ->
                                        TrekkoPoiCard(
                                            poi = poi,
                                            categoryLabel = content.categoryNames[poi.categoriaId]
                                                ?: poi.categoriaId,
                                            municipalityLabel = content.municipalityNames[poi.municipioId]
                                                ?: poi.municipioId,
                                            isSaved = poi.id in content.savedIds,
                                            onToggleSave = { onToggleSaved(poi.id) },
                                            onClick = { onPoiClick(poi.id) },
                                            modifier = Modifier.width(300.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (content.lodgingPois.isNotEmpty()) {
                        item(key = "lodging_section") {
                            Column(verticalArrangement = Arrangement.spacedBy(TrekkoDimens.ItemSpacing)) {
                                HomeSectionHeader(
                                    title = t(R.string.home_lodging),
                                    subtitle = if (isEn) {
                                        "Stays for your getaway"
                                    } else {
                                        "Estancias para tu escapada"
                                    },
                                    modifier = Modifier.padding(horizontal = TrekkoDimens.ScreenHorizontalPadding)
                                )
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = TrekkoDimens.ScreenHorizontalPadding),
                                    horizontalArrangement = Arrangement.spacedBy(TrekkoDimens.ItemSpacing)
                                ) {
                                    items(content.lodgingPois, key = { it.id }) { poi ->
                                        TrekkoPoiCard(
                                            poi = poi,
                                            categoryLabel = content.categoryNames[poi.categoriaId]
                                                ?: t(R.string.home_lodging),
                                            municipalityLabel = content.municipalityNames[poi.municipioId]
                                                ?: poi.municipioId,
                                            isSaved = poi.id in content.savedIds,
                                            onToggleSave = { onToggleSaved(poi.id) },
                                            onClick = { onPoiClick(poi.id) },
                                            modifier = Modifier.width(300.dp)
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
}

@Composable
private fun HomeHeader(
    userName: String,
    onProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEn = LocalAppLanguage.current.language == AppLanguage.EN
    val firstName = userName.trim().substringBefore(" ").ifBlank {
        if (isEn) "Explorer" else "Explorador"
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = t(R.string.home_greeting, firstName),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = t(R.string.home_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LanguageToggleChip()
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                IconButton(
                    onClick = onProfile,
                    modifier = Modifier.size(TrekkoDimens.MinTouchTarget)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = t(R.string.nav_account),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionPill(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 44.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun HomeFilterTitle(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier
    )
}

@Composable
private fun HomeSectionHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true, name = "Home - Claro")
@Composable
private fun HomeScreenLightPreview() {
    val previewContent = HomeContent(
        municipalities = DemoData.municipalities,
        categories = DemoData.categories,
        featuredPois = DemoData.pois.filter { it.categoriaId != "hospedaje" }.take(4),
        lodgingPois = DemoData.pois.filter { it.categoriaId == "hospedaje" },
        routes = HomeRoutesCatalog.defaultRoutes,
        savedIds = setOf("poi-presa-calles", "route-sjg-2-dias"),
        categoryNames = DemoData.categories.associate { it.id to it.nombre },
        municipalityNames = DemoData.municipalities.associate { it.id to it.nombre }
    )

    ProvideTrekkoLanguage {
        TrekkoTheme(darkTheme = false) {
            HomeScreenContent(
                userName = "Harold Isai",
                uiState = UiState.Success(previewContent),
                onRetry = {},
                onSearchQueryChange = {},
                onSelectMunicipality = {},
                onSelectCategory = {},
                onClearFilters = {},
                onToggleSaved = {},
                onCatalog = {},
                onItineraries = {},
                onProfile = {},
                onPoiClick = {},
                onRouteClick = {}
            )
        }
    }
}

@Preview(showBackground = true, name = "Home - Oscuro")
@Composable
private fun HomeScreenDarkPreview() {
    val previewContent = HomeContent(
        municipalities = DemoData.municipalities,
        categories = DemoData.categories,
        featuredPois = DemoData.pois.filter { it.categoriaId != "hospedaje" }.take(3),
        lodgingPois = DemoData.pois.filter { it.categoriaId == "hospedaje" },
        routes = HomeRoutesCatalog.defaultRoutes.take(2),
        savedIds = setOf("poi-cristo-roto"),
        categoryNames = DemoData.categories.associate { it.id to it.nombre },
        municipalityNames = DemoData.municipalities.associate { it.id to it.nombre }
    )

    ProvideTrekkoLanguage {
        TrekkoTheme(darkTheme = true) {
            HomeScreenContent(
                userName = "Harold Isai",
                uiState = UiState.Success(previewContent),
                onRetry = {},
                onSearchQueryChange = {},
                onSelectMunicipality = {},
                onSelectCategory = {},
                onClearFilters = {},
                onToggleSaved = {},
                onCatalog = {},
                onItineraries = {},
                onProfile = {},
                onPoiClick = {},
                onRouteClick = {}
            )
        }
    }
}