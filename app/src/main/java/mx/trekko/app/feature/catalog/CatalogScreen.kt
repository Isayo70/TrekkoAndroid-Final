package mx.trekko.app.feature.catalog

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.trekko.app.R
import mx.trekko.app.common.UiState
import mx.trekko.app.data.fake.DemoData
import mx.trekko.app.data.model.Poi
import mx.trekko.app.ui.i18n.AppLanguage
import mx.trekko.app.ui.i18n.LocalAppLanguage
import mx.trekko.app.ui.i18n.ProvideTrekkoLanguage
import mx.trekko.app.ui.i18n.t

@Composable
fun CatalogScreen(
    onPoiClick: (String) -> Unit,
    onOpenMap: (() -> Unit)? = null,
    viewModel: CatalogViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CatalogScreenContent(
        uiState = uiState,
        onRetry = viewModel::loadCatalog,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onSelectMunicipality = viewModel::onSelectMunicipality,
        onSelectCategory = viewModel::onSelectCategory,
        onSelectBudget = viewModel::onSelectBudget,
        onSelectSort = viewModel::onSelectSort,
        onClearFilters = viewModel::clearFilters,
        onPoiClick = onPoiClick,
        onOpenMap = onOpenMap
    )
}

@Composable
fun CatalogScreenContent(
    uiState: UiState<CatalogContent>,
    onRetry: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectMunicipality: (String?) -> Unit,
    onSelectCategory: (String?) -> Unit,
    onSelectBudget: (CatalogBudgetFilter) -> Unit,
    onSelectSort: (CatalogSortOption) -> Unit,
    onClearFilters: () -> Unit,
    onPoiClick: (String) -> Unit,
    onOpenMap: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val isEn = LocalAppLanguage.current.language == AppLanguage.EN

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        when (uiState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = if (isEn) {
                                "Loading places directory..."
                            } else {
                                "Cargando directorio de lugares..."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            is UiState.Empty -> {
                CatalogMessageView(
                    title = if (isEn) "Empty directory" else "Directorio vacío",
                    description = if (isEn) {
                        "There are no published places to explore yet."
                    } else {
                        "Aún no hay lugares publicados para explorar."
                    },
                    actionLabel = if (isEn) "Reload" else "Recargar",
                    onAction = onRetry
                )
            }

            is UiState.Error -> {
                CatalogMessageView(
                    title = if (isEn) {
                        "Could not load directory"
                    } else {
                        "No se pudo cargar el directorio"
                    },
                    description = uiState.message,
                    actionLabel = t(R.string.action_retry),
                    onAction = onRetry
                )
            }

            is UiState.Success -> {
                val content = uiState.data
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = t(R.string.dir_title),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = if (isEn) {
                                        "${content.pois.size} places found"
                                    } else {
                                        "${content.pois.size} lugares encontrados"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (onOpenMap != null) {
                                OutlinedButton(
                                    onClick = onOpenMap,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Place,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(t(R.string.dir_open_map))
                                }
                            }
                        }
                    }

                    item(key = "search") {
                        OutlinedTextField(
                            value = content.searchQuery,
                            onValueChange = onSearchQueryChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                            placeholder = { Text(t(R.string.dir_search_hint)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = if (isEn) "Search" else "Buscar"
                                )
                            },
                            trailingIcon = {
                                if (content.searchQuery.isNotBlank()) {
                                    IconButton(onClick = { onSearchQueryChange("") }) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = if (isEn) {
                                                "Clear search"
                                            } else {
                                                "Limpiar búsqueda"
                                            }
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    if (content.municipalities.isNotEmpty()) {
                        item(key = "municipalities") {
                            FilterRowSection(title = if (isEn) "Municipality" else "Municipio") {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 24.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    item(key = "mun_all") {
                                        FilterChip(
                                            selected = content.selectedMunicipalityId == null,
                                            onClick = { onSelectMunicipality(null) },
                                            label = { Text(t(R.string.home_all)) }
                                        )
                                    }
                                    items(content.municipalities, key = { it.id }) { municipality ->
                                        FilterChip(
                                            selected = content.selectedMunicipalityId == municipality.id,
                                            onClick = { onSelectMunicipality(municipality.id) },
                                            label = { Text(municipality.nombre) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (content.categories.isNotEmpty()) {
                        item(key = "categories") {
                            FilterRowSection(title = if (isEn) "Category" else "Categoría") {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 24.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    item(key = "cat_all") {
                                        FilterChip(
                                            selected = content.selectedCategoryId == null,
                                            onClick = { onSelectCategory(null) },
                                            label = { Text(t(R.string.home_all)) }
                                        )
                                    }
                                    items(content.categories, key = { it.id }) { category ->
                                        FilterChip(
                                            selected = content.selectedCategoryId == category.id,
                                            onClick = { onSelectCategory(category.id) },
                                            label = { Text(category.nombre) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "budget") {
                        FilterRowSection(title = if (isEn) "Budget" else "Presupuesto") {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 24.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(CatalogBudgetFilter.entries, key = { it.name }) { budget ->
                                    FilterChip(
                                        selected = content.budgetFilter == budget,
                                        onClick = { onSelectBudget(budget) },
                                        label = { Text(translateCatalogLabel(budget.label, isEn)) }
                                    )
                                }
                            }
                        }
                    }

                    item(key = "sort") {
                        FilterRowSection(title = if (isEn) "Sort by" else "Ordenar por") {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 24.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(CatalogSortOption.entries, key = { it.name }) { option ->
                                    FilterChip(
                                        selected = content.sortOption == option,
                                        onClick = { onSelectSort(option) },
                                        label = { Text(translateCatalogLabel(option.label, isEn)) }
                                    )
                                }
                            }
                        }
                    }

                    if (content.pois.isEmpty()) {
                        item(key = "no_matches") {
                            CatalogMessageView(
                                title = t(R.string.empty_results),
                                description = if (isEn) {
                                    "Try changing the municipality, category, or max budget."
                                } else {
                                    "Prueba cambiando el municipio, categoría o presupuesto máximo."
                                },
                                actionLabel = t(R.string.home_clear_filters),
                                onAction = onClearFilters,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                    } else {
                        items(content.pois, key = { it.id }) { poi ->
                            CatalogPoiCard(
                                poi = poi,
                                categoryLabel = content.categoryNames[poi.categoriaId]
                                    ?: poi.categoriaId,
                                municipalityLabel = content.municipalityNames[poi.municipioId]
                                    ?: poi.municipioId,
                                isEn = isEn,
                                onClick = { onPoiClick(poi.id) },
                                modifier = Modifier.padding(horizontal = 24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun translateCatalogLabel(label: String, isEn: Boolean): String {
    if (!isEn) return label
    return when (label.trim().lowercase()) {
        "todos", "cualquiera" -> "All"
        "gratis" -> "Free"
        "económico", "economico", "bajo" -> "Budget"
        "moderado", "medio" -> "Moderate"
        "alto", "premium" -> "High"
        "destacados", "relevancia" -> "Featured"
        "mejor calificados", "calificación", "calificacion" -> "Top rated"
        "menor costo", "precio: menor a mayor", "más barato", "mas barato" -> "Lowest cost"
        "mayor costo", "precio: mayor a menor" -> "Highest cost"
        "nombre (a-z)", "a-z", "alfabético", "alfabetico" -> "Name (A-Z)"
        else -> label
    }
}

@Composable
private fun FilterRowSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        content()
    }
}

@Composable
private fun CatalogPoiCard(
    poi: Poi,
    categoryLabel: String,
    municipalityLabel: String,
    isEn: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = categoryLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                if (poi.calificacion > 0.0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = if (isEn) "Rating" else "Calificación",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = String.format("%.1f", poi.calificacion),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            Text(
                text = poi.nombre,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = municipalityLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = poi.descripcion,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = PoiContactHelper.formatPoiCost(poi.costo, poi.unidadCosto),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = PoiContactHelper.formatPoiDuration(poi),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CatalogMessageView(
    title: String,
    description: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Button(
            onClick = onAction,
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(actionLabel)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CatalogScreenPreview() {
    ProvideTrekkoLanguage {
        MaterialTheme {
            CatalogScreenContent(
                uiState = UiState.Success(
                    CatalogContent(
                        municipalities = DemoData.municipalities,
                        categories = DemoData.categories,
                        pois = DemoData.pois.take(4),
                        categoryNames = DemoData.categories.associate { it.id to it.nombre },
                        municipalityNames = DemoData.municipalities.associate { it.id to it.nombre }
                    )
                ),
                onRetry = {},
                onSearchQueryChange = {},
                onSelectMunicipality = {},
                onSelectCategory = {},
                onSelectBudget = {},
                onSelectSort = {},
                onClearFilters = {},
                onPoiClick = {},
                onOpenMap = {}
            )
        }
    }
}