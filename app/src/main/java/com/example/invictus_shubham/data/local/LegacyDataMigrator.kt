package com.example.invictus_shubham.data.local

import android.content.Context
import com.example.invictus_shubham.data.local.entity.BookEntity
import com.example.invictus_shubham.data.local.entity.UserEntity
import com.example.invictus_shubham.util.CryptoUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LegacyDataMigrator {
    suspend fun migrate(context: Context, db: AppDatabase, sessionManager: SecureSessionManager) {
        withContext(Dispatchers.IO) {
            val migrationPrefs = context.getSharedPreferences("migration_prefs", Context.MODE_PRIVATE)
            if (migrationPrefs.getBoolean("legacy_migrated", false)) {
                return@withContext
            }

            migrateUsers(context, db)
            migrateBooks(context, db)
            migrateSession(context, sessionManager)

            migrationPrefs.edit().putBoolean("legacy_migrated", true).apply()
        }
    }

    private suspend fun migrateUsers(context: Context, db: AppDatabase) {
        val userPrefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val emails = userPrefs.getStringSet("registered_emails", emptySet()) ?: emptySet()
        for (email in emails) {
            val name = userPrefs.getString("${email}_name", "") ?: ""
            val password = userPrefs.getString("${email}_password", "") ?: ""
            if (email.isNotEmpty() && password.isNotEmpty()) {
                val salt = CryptoUtils.generateSalt()
                val hash = CryptoUtils.hashPassword(password, salt)
                db.userDao().upsert(
                    UserEntity(
                        id = email,
                        name = name,
                        email = email,
                        passwordHash = hash,
                        passwordSalt = salt,
                        phone = null
                    )
                )
            }
        }
    }

    private suspend fun migrateBooks(context: Context, db: AppDatabase) {
        val bookPrefs = context.getSharedPreferences("book_prefs", Context.MODE_PRIVATE)
        val bookList = bookPrefs.getString("book_list", "") ?: ""
        if (bookList.isEmpty()) return
        val bookIds = bookList.split(",").filter { it.isNotBlank() }
        for (bookId in bookIds) {
            val entity = BookEntity(
                id = bookId,
                title = bookPrefs.getString("${bookId}_title", "") ?: "",
                author = bookPrefs.getString("${bookId}_author", "") ?: "",
                bookType = bookPrefs.getString("${bookId}_bookType", ""),
                branch = bookPrefs.getString("${bookId}_branch", ""),
                semester = bookPrefs.getString("${bookId}_semester", ""),
                course = bookPrefs.getString("${bookId}_course", ""),
                condition = bookPrefs.getString("${bookId}_condition", ""),
                price = bookPrefs.getString("${bookId}_price", ""),
                sellerId = bookPrefs.getString("${bookId}_sellerId", ""),
                sellerName = bookPrefs.getString("${bookId}_sellerName", ""),
                seller = bookPrefs.getString("${bookId}_seller", ""),
                phone = bookPrefs.getString("${bookId}_phone", ""),
                imageUrl = bookPrefs.getString("${bookId}_imageUrl", ""),
                userEmail = bookPrefs.getString("${bookId}_userEmail", ""),
                publishDate = bookPrefs.getString("${bookId}_publishDate", ""),
                description = bookPrefs.getString("${bookId}_description", ""),
                isSold = bookPrefs.getBoolean("${bookId}_isSold", false)
            )
            if (entity.title.isNotEmpty()) {
                db.bookDao().upsert(entity)
            }
        }
    }

    private fun migrateSession(context: Context, sessionManager: SecureSessionManager) {
        val loginPrefs = context.getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
        val isLoggedIn = loginPrefs.getBoolean("is_logged_in", false)
        val userId = loginPrefs.getString("user_id", "") ?: ""
        val userEmail = loginPrefs.getString("user_email", "") ?: ""
        val userName = loginPrefs.getString("user_name", "") ?: ""
        if (isLoggedIn && userId.isNotEmpty()) {
            sessionManager.setCurrentUser(userId, userEmail.ifEmpty { userId }, userName)
        }
    }
}
