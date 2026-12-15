package mx.trekko.app.feature.home

import mx.trekko.app.data.model.Category
import mx.trekko.app.data.model.Municipality
import mx.trekko.app.data.model.Poi
import mx.trekko.app.data.model.Route

data class HomeContent(
    val municipalities: List<Municipality> = emptyList(),
    val categories: List<Category> = emptyList(),
    val selectedMunicipalityId: String? = null,
    val selectedCategoryId: String? = null,
    val searchQuery: String = "",
    val featuredPois: List<Poi> = emptyList(),
    val lodgingPois: List<Poi> = emptyList(),
    val routes: List<Route> = emptyList(),
    val savedIds: Set<String> = emptySet(),
    val categoryNames: Map<String, String> = emptyMap(),
    val municipalityNames: Map<String, String> = emptyMap(),
    val userName: String = ""
) {
    val hasActiveFilters: Boolean
        get() = selectedMunicipalityId != null ||
                selectedCategoryId != null ||
                searchQuery.isNotBlank()

    val hasAnyResults: Boolean
        get() = featuredPois.isNotEmpty() ||
                lodgingPois.isNotEmpty() ||
                routes.isNotEmpty()
}