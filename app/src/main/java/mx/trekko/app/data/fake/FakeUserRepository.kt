package mx.trekko.app.data.fake

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import mx.trekko.app.data.model.UserProfile
import mx.trekko.app.data.repository.UserRepository

class FakeUserRepository @Inject constructor() : UserRepository {

    private val profiles = MutableStateFlow<Map<String, UserProfile>>(emptyMap())

    override fun observeProfile(uid: String): Flow<UserProfile?> =
        profiles.map { it[uid] }

    override suspend fun ensureProfile(
        uid: String,
        nombre: String,
        correo: String
    ): Result<Unit> {
        profiles.update { current ->
            if (current.containsKey(uid)) {
                current
            } else {
                current + (
                    uid to UserProfile(
                        uid = uid,
                        nombre = nombre,
                        correo = correo,
                        modo = "explorador",
                        fechaCreacion = System.currentTimeMillis(),
                        fechaActualizacion = System.currentTimeMillis()
                    )
                    )
            }
        }
        return Result.success(Unit)
    }

    override suspend fun updateName(uid: String, nombre: String): Result<Unit> {
        val cleanName = nombre.trim()
        profiles.update { current ->
            val existing = current[uid] ?: return@update current
            current + (uid to existing.copy(nombre = cleanName))
        }
        return Result.success(Unit)
    }
}
