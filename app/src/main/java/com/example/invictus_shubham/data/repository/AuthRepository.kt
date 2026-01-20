package com.example.invictus_shubham.data.repository

import com.example.invictus_shubham.data.local.SecureSessionManager
import com.example.invictus_shubham.data.local.dao.UserDao
import com.example.invictus_shubham.data.local.entity.UserEntity
import com.example.invictus_shubham.data.mapper.toDomain
import com.example.invictus_shubham.domain.model.User
import com.example.invictus_shubham.util.CryptoUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository(
    private val userDao: UserDao,
    private val sessionManager: SecureSessionManager
) {
    suspend fun register(name: String, email: String, password: String): Result<User> {
        return withContext(Dispatchers.IO) {
            val existing = userDao.getByEmail(email)
            if (existing != null) {
                return@withContext Result.failure(IllegalStateException("EMAIL_EXISTS"))
            }
            val salt = CryptoUtils.generateSalt()
            val hash = CryptoUtils.hashPassword(password, salt)
            val user = UserEntity(
                id = email,
                name = name,
                email = email,
                passwordHash = hash,
                passwordSalt = salt,
                phone = null
            )
            userDao.upsert(user)
            sessionManager.setCurrentUser(user.id, user.email, user.name)
            Result.success(user.toDomain())
        }
    }

    suspend fun login(email: String, password: String): Result<User> {
        return withContext(Dispatchers.IO) {
            val user = userDao.getByEmail(email) ?: return@withContext Result.failure(IllegalStateException("USER_NOT_FOUND"))
            val ok = CryptoUtils.verifyPassword(password, user.passwordSalt, user.passwordHash)
            if (!ok) return@withContext Result.failure(IllegalStateException("INVALID_PASSWORD"))
            sessionManager.setCurrentUser(user.id, user.email, user.name)
            Result.success(user.toDomain())
        }
    }

    suspend fun logout() {
        withContext(Dispatchers.IO) { sessionManager.clear() }
    }

    suspend fun updateProfile(name: String?, phone: String?): Result<User> {
        return withContext(Dispatchers.IO) {
            val currentId = sessionManager.getUserId() ?: return@withContext Result.failure(IllegalStateException("NOT_LOGGED_IN"))
            val user = userDao.getById(currentId) ?: return@withContext Result.failure(IllegalStateException("USER_NOT_FOUND"))
            val updated = user.copy(
                name = name?.takeIf { it.isNotBlank() } ?: user.name,
                phone = phone?.takeIf { it.isNotBlank() } ?: user.phone
            )
            userDao.update(updated)
            sessionManager.setCurrentUser(updated.id, updated.email, updated.name)
            Result.success(updated.toDomain())
        }
    }

    suspend fun currentUser(): User? {
        val id = sessionManager.getUserId() ?: return null
        return withContext(Dispatchers.IO) { userDao.getById(id)?.toDomain() }
    }

    fun currentUserEmail(): String? = sessionManager.getUserEmail()
    fun currentUserName(): String? = sessionManager.getUserName()
    fun isLoggedIn(): Boolean = sessionManager.getUserId() != null
}
