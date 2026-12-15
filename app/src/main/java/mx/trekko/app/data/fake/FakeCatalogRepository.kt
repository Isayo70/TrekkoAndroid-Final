package mx.trekko.app.data.fake

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import mx.trekko.app.common.AppError
import mx.trekko.app.data.model.Category
import mx.trekko.app.data.model.Municipality
import mx.trekko.app.data.model.Poi
import mx.trekko.app.data.model.Route
import mx.trekko.app.data.repository.CatalogFilters
import mx.trekko.app.data.repository.CatalogRepository
import mx.trekko.app.feature.home.HomeRoutesCatalog

class FakeCatalogRepository @Inject constructor() : CatalogRepository {

    override fun observePois(filters: CatalogFilters): Flow<List<Poi>> =
        flowOf(DemoData.pois).map { all ->
            all.filter { poi ->
                (filters.municipioId == null || poi.municipioId == filters.municipioId) &&
                    (filters.categoriaId == null || poi.categoriaId == filters.categoriaId) &&
                    (filters.maxCosto == null || poi.costo <= filters.maxCosto) &&
                    (filters.texto.isBlank() || poi.nombre.contains(filters.texto, ignoreCase = true))
            }
        }

    override fun observeRoutes(): Flow<List<Route>> =
        flowOf(HomeRoutesCatalog.defaultRoutes.filter { it.publicado })

    override suspend fun getPoi(id: String): Result<Poi> =
        DemoData.pois.firstOrNull { it.id == id }
            ?.let { Result.success(it) }
            ?: Result.failure(AppError.NotFound())

    override suspend fun getCategories(): List<Category> = DemoData.categories

    override suspend fun getMunicipalities(): List<Municipality> = DemoData.municipalities
}
