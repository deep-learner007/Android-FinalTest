package com.example.invictus_shubham.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.invictus_shubham.data.local.entity.BookEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(book: BookEntity)

    @Update
    suspend fun update(book: BookEntity)

    @Query("SELECT * FROM books ORDER BY publishDate DESC")
    fun getAll(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): BookEntity?

    @Query("SELECT * FROM books WHERE userEmail = :email ORDER BY publishDate DESC")
    fun getByUser(email: String): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE title LIKE :keyword OR author LIKE :keyword ORDER BY publishDate DESC")
    fun search(keyword: String): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE branch = :branch OR semester = :semester ORDER BY publishDate DESC LIMIT :limit")
    suspend fun recommend(branch: String?, semester: String?, limit: Int): List<BookEntity>

    @Query("SELECT * FROM books ORDER BY publishDate DESC LIMIT :limit")
    suspend fun recent(limit: Int): List<BookEntity>

    @Query("DELETE FROM books WHERE id = :id")
    suspend fun deleteById(id: String)
}
