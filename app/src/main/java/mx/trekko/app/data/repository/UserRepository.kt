package mx.trekko.app.data.repository

import kotlinx.coroutines.flow.Flow
import mx.trekko.app.data.model.UserProfile

interface UserRepository {
    fun observeProfile(uid: String): Flow<UserProfile?>
    suspend fun ensureProfile(uid: String, nombre: String, correo: String): Result<Unit>
    suspend fun updateName(uid: String, nombre: String): Result<Unit>
}
