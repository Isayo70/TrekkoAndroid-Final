package mx.trekko.app.feature.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.NumberFormat
import java.util.Locale
import mx.trekko.app.R
import mx.trekko.app.common.UiState
import mx.trekko.app.data.fake.DemoData
import mx.trekko.app.ui.components.TrekkoPoiCard
import mx.trekko.app.ui.i18n.AppLanguage
import mx.trekko.app.ui.i18n.LocalAppLanguage
import mx.trekko.app.ui.i18n.ProvideTrekkoLanguage
import mx.trekko.app.ui.i18n.t
import mx.trekko.app.ui.theme.TrekkoTheme

private val CatalogHorizontalPadding = 20.dp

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
    var showAdvancedFilters by rememberSaveable { mutableStateOf(false) }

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
                val resultCount = content.pois.size
                val hasCustomAdvancedFilter = content.budgetFilter != CatalogBudgetFilter.ALL ||
                        content.sortOption != CatalogSortOption.RATING_DESC

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = CatalogHorizontalPadding),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = t(R.string.dir_title),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = formatResultCount(resultCount, isEn),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (onOpenMap != null) {
                                Spacer(modifier = Modifier.width(12.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    IconButton(
                                        onClick = onOpenMap,
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Place,
                                            contentDescription = t(R.string.dir_open_map),
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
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
                                .padding(horizontal = CatalogHorizontalPadding),
                            placeholder = { Text(t(R.string.dir_search_hint)) },
                            trailingIcon = {
                                if (content.searchQuery.isNotBlank()) {
                                    IconButton(
                                        onClick = { onSearchQueryChange("") },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = if (isEn) {
                                                "Clear search"
                                            } else {
                                                "Limpiar búsqueda"
                                            }
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = if (isEn) "Search" else "Buscar",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            singleLine = true,
                            shape = CircleShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = Color.Transparent,
                                disabledBorderColor = Color.Transparent,
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                cursorColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    if (content.municipalities.isNotEmpty()) {
                        item(key = "municipalities") {
                            FilterRowSection(title = t(R.string.home_municipalities)) {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = CatalogHorizontalPadding),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    item(key = "mun_all") {
                                        CatalogFilterChip(
                                            label = t(R.string.home_all),
                                            selected = content.selectedMunicipalityId == null,
                                            onClick = { onSelectMunicipality(null) }
                                        )
                                    }
                                    items(content.municipalities, key = { it.id }) { municipality ->
                                        CatalogFilterChip(
                                            label = municipality.nombre,
                                            selected = content.selectedMunicipalityId == municipality.id,
                                            onClick = { onSelectMunicipality(municipality.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (content.categories.isNotEmpty()) {
                        item(key = "categories") {
                            FilterRowSection(title = t(R.string.home_categories_label)) {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = CatalogHorizontalPadding),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    item(key = "cat_all") {
                                        CatalogFilterChip(
                                            label = t(R.string.home_all_categories),
                                            selected = content.selectedCategoryId == null,
                                            onClick = { onSelectCategory(null) }
                                        )
                                    }
                                    items(content.categories, key = { it.id }) { category ->
                                        CatalogFilterChip(
                                            label = category.nombre,
                                            selected = content.selectedCategoryId == category.id,
                                            onClick = { onSelectCategory(category.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "advanced_filters_toggle") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val summaryActive = !showAdvancedFilters && hasCustomAdvancedFilter
                            val toggleLabel = if (summaryActive) {
                                val budgetLabel = translateCatalogLabel(content.budgetFilter.label, isEn)
                                val sortLabel = translateCatalogLabel(content.sortOption.label, isEn)
                                "$budgetLabel · $sortLabel"
                            } else if (isEn) {
                                "Budget & sort"
                            } else {
                                "Presupuesto y orden"
                            }
                            TextButton(
                                onClick = { showAdvancedFilters = !showAdvancedFilters },
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(
                                    imageVector = if (showAdvancedFilters) {
                                        Icons.Default.KeyboardArrowUp
                                    } else {
                                        Icons.Default.KeyboardArrowDown
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = toggleLabel,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (content.hasActiveFilters) {
                                TextButton(
                                    onClick = onClearFilters,
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(
                                        text = t(R.string.home_clear_filters),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    if (showAdvancedFilters) {
                        item(key = "advanced_filters") {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                FilterRowSection(title = if (isEn) "Budget" else "Presupuesto") {
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = CatalogHorizontalPadding),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(CatalogBudgetFilter.entries, key = { it.name }) { budget ->
                                            CatalogFilterChip(
                                                label = translateCatalogLabel(budget.label, isEn),
                                                selected = content.budgetFilter == budget,
                                                onClick = { onSelectBudget(budget) }
                                            )
                                        }
                                    }
                                }
                                FilterRowSection(title = if (isEn) "Sort by" else "Ordenar por") {
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = CatalogHorizontalPadding),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(CatalogSortOption.entries, key = { it.name }) { option ->
                                            CatalogFilterChip(
                                                label = translateCatalogLabel(option.label, isEn),
                                                selected = content.sortOption == option,
                                                onClick = { onSelectSort(option) }
                                            )
                                        }
                                    }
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
                            TrekkoPoiCard(
                                poi = poi,
                                categoryLabel = content.categoryNames[poi.categoriaId]
                                    ?: poi.categoriaId,
                                municipalityLabel = content.municipalityNames[poi.municipioId]
                                    ?: poi.municipioId,
                                onClick = { onPoiClick(poi.id) },
                                modifier = Modifier.padding(horizontal = CatalogHorizontalPadding)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatResultCount(count: Int, isEn: Boolean): String {
    val locale = Locale.forLanguageTag(if (isEn) "en" else "es-MX")
    val formatted = NumberFormat.getIntegerInstance(locale).format(count.toLong())
    return if (isEn) {
        if (count == 1) "1 place found" else "$formatted places found"
    } else {
        if (count == 1) "1 lugar encontrado" else "$formatted lugares encontrados"
    }
}

private fun translateCatalogLabel(label: String, isEn: Boolean): String {
    if (!isEn) return label
    return when (label.trim().lowercase()) {
        "todos", "cualquiera" -> "All"
        "cualquier costo" -> "Any cost"
        "gratis" -> "Free"
        "hasta $100" -> "Up to $100"
        "hasta $200" -> "Up to $200"
        "hasta $500" -> "Up to $500"
        "económico", "economico", "bajo" -> "Budget"
        "moderado", "medio" -> "Moderate"
        "alto", "premium" -> "High"
        "destacados", "relevancia" -> "Featured"
        "mejor calificados", "calificación", "calificacion" -> "Top rated"
        "menor costo", "precio: menor a mayor", "más barato", "mas barato" -> "Lowest cost"
        "mayor costo", "precio: mayor a menor" -> "Highest cost"
        "nombre (a-z)", "nombre a–z", "nombre a-z", "a-z", "alfabético", "alfabetico" -> "Name (A-Z)"
        else -> label
    }
}

@Composable
private fun CatalogFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        label = {
            Text(
                text = label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = if (selected) {
            {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        } else {
            null
        },
        shape = RoundedCornerShape(50),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surface,
            labelColor = MaterialTheme.colorScheme.onSurface,
            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
    )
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
            modifier = Modifier.padding(horizontal = CatalogHorizontalPadding)
        )
        content()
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
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Button(
            onClick = onAction,
            modifier = Modifier.heightIn(min = 48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(actionLabel)
        }
    }
}

@Preview(showBackground = true, name = "Directorio - Claro")
@Composable
private fun CatalogScreenPreview() {
    ProvideTrekkoLanguage {
        TrekkoTheme(darkTheme = false) {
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
