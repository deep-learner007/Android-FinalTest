package com.example.invictus_shubham.data.repository

import com.example.invictus_shubham.data.local.dao.BookDao
import com.example.invictus_shubham.data.mapper.toDomain
import com.example.invictus_shubham.data.mapper.toEntity
import com.example.invictus_shubham.data.remote.ApiService
import com.example.invictus_shubham.domain.model.Book
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

class BookRepository(
    private val bookDao: BookDao,
    private val apiService: ApiService
) {
    fun getAllBooks(): Flow<List<Book>> = bookDao.getAll().map { list -> list.map { it.toDomain() } }

    fun getBooksByUser(email: String): Flow<List<Book>> = bookDao.getByUser(email).map { list -> list.map { it.toDomain() } }

    fun searchBooks(keyword: String): Flow<List<Book>> {
        val key = "%${keyword.trim()}%"
        return bookDao.search(key).map { list -> list.map { it.toDomain() } }
    }

    suspend fun addBook(book: Book): Result<Book> {
        return withContext(Dispatchers.IO) {
            val id = if (book.id.isBlank()) UUID.randomUUID().toString() else book.id
            val entity = book.copy(id = id).toEntity()
            bookDao.upsert(entity)
            Result.success(entity.toDomain())
        }
    }

    suspend fun updateBook(book: Book): Result<Book> {
        return withContext(Dispatchers.IO) {
            bookDao.update(book.toEntity())
            Result.success(book)
        }
    }

    suspend fun recommendBooks(branch: String?, semester: String?, limit: Int): List<Book> {
        return withContext(Dispatchers.IO) {
            val data = if (branch.isNullOrEmpty() && semester.isNullOrEmpty()) {
                bookDao.recent(limit)
            } else {
                bookDao.recommend(branch, semester, limit)
            }
            data.map { it.toDomain() }
        }
    }

    suspend fun getBookById(id: String): Book? {
        return withContext(Dispatchers.IO) { bookDao.getById(id)?.toDomain() }
    }

    suspend fun deleteBook(id: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            bookDao.deleteById(id)
            Result.success(Unit)
        }
    }
}
