package mx.trekko.app.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import mx.trekko.app.auth.firebase.toAppError
import mx.trekko.app.common.AppError
import mx.trekko.app.data.fake.DemoData
import mx.trekko.app.data.model.Category
import mx.trekko.app.data.model.Municipality
import mx.trekko.app.data.model.Poi
import mx.trekko.app.data.model.Route
import mx.trekko.app.data.repository.CatalogFilters
import mx.trekko.app.data.repository.CatalogRepository

@Singleton
class FirestoreCatalogRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) : CatalogRepository {

    override fun observePois(filters: CatalogFilters): Flow<List<Poi>> = callbackFlow {
        var query: Query = firestore.collection("pois")
            .whereEqualTo("publicado", true)

        if (!filters.municipioId.isNullOrBlank()) {
            query = query.whereEqualTo("municipioId", filters.municipioId)
        }
        if (!filters.categoriaId.isNullOrBlank()) {
            query = query.whereEqualTo("categoriaId", filters.categoriaId)
        }

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(fallbackPois(filters))
                close()
                return@addSnapshotListener
            }
            val pois = snapshot?.documents
                ?.mapNotNull { doc ->
                    doc.data?.let { FirestoreMappers.mapToPoi(doc.id, it) }
                }
                ?.filter { FirestoreMappers.matchesCatalogFilters(it, filters) }
                ?.sortedBy { it.nombre.lowercase() }
                .orEmpty()

            trySend(pois.ifEmpty { fallbackPois(filters) })
        }
        awaitClose { listener.remove() }
    }

    private fun fallbackPois(filters: CatalogFilters): List<Poi> =
        DemoData.pois
            .filter { FirestoreMappers.matchesCatalogFilters(it, filters) }
            .sortedBy { it.nombre.lowercase() }

    override fun observeRoutes(): Flow<List<Route>> = callbackFlow {
        val query = firestore.collection("routes")
            .whereEqualTo("publicado", true)
            .orderBy("calificacion", Query.Direction.DESCENDING)

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error.toAppError())
                return@addSnapshotListener
            }
            val routes = snapshot?.documents
                ?.mapNotNull { doc ->
                    doc.data?.let { FirestoreMappers.mapToRoute(doc.id, it) }
                }
                ?.filter { it.publicado }
                ?.sortedByDescending { it.calificacion }
                ?: emptyList()

            trySend(routes)
        }
        awaitClose { listener.remove() }
    }

    override suspend fun getPoi(id: String): Result<Poi> = try {
        val snapshot = firestore.collection("pois").document(id).get().await()
        val data = snapshot.data
        if (snapshot.exists() && data != null) {
            val poi = FirestoreMappers.mapToPoi(snapshot.id, data)
            if (poi.publicado) {
                Result.success(poi)
            } else {
                fallbackPoi(id) ?: Result.failure(AppError.NotFound())
            }
        } else {
            fallbackPoi(id) ?: Result.failure(AppError.NotFound())
        }
    } catch (_: Throwable) {
        fallbackPoi(id) ?: Result.failure(AppError.NotFound())
    }

    private fun fallbackPoi(id: String): Result<Poi>? =
        DemoData.pois.firstOrNull { it.id == id && it.publicado }?.let { Result.success(it) }

    override suspend fun getCategories(): List<Category> = try {
        val remote = firestore.collection("categories")
            .whereEqualTo("activo", true)
            .get()
            .await()
            .documents
            .mapNotNull { doc ->
                doc.data?.let { FirestoreMappers.mapToCategory(doc.id, it) }
            }
            .sortedBy { it.orden }
        remote.ifEmpty { DemoData.categories }
    } catch (_: Throwable) {
        DemoData.categories
    }

    override suspend fun getMunicipalities(): List<Municipality> = try {
        val remote = firestore.collection("municipalities")
            .whereEqualTo("activo", true)
            .get()
            .await()
            .documents
            .mapNotNull { doc ->
                doc.data?.let { FirestoreMappers.mapToMunicipality(doc.id, it) }
            }
            .sortedBy { it.orden }
        remote.ifEmpty { DemoData.municipalities }
    } catch (_: Throwable) {
        DemoData.municipalities
    }
}