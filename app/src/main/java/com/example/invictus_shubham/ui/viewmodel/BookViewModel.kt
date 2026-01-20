package com.example.invictus_shubham.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.invictus_shubham.data.repository.BookRepository
import com.example.invictus_shubham.domain.model.Book
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookViewModel @Inject constructor(
    private val bookRepository: BookRepository
) : ViewModel() {
    val allBooks = bookRepository.getAllBooks().asLiveData()

    fun getBooksByUser(email: String) = bookRepository.getBooksByUser(email).asLiveData()

    fun searchBooks(keyword: String) = bookRepository.searchBooks(keyword).asLiveData()

    private val _actionState = MutableLiveData(UiState<Book>())
    val actionState: LiveData<UiState<Book>> = _actionState

    fun addBook(book: Book) {
        _actionState.value = UiState(loading = true)
        viewModelScope.launch {
            val result = bookRepository.addBook(book)
            _actionState.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "ADD_BOOK_FAILED") }
            )
        }
    }

    fun updateBook(book: Book) {
        _actionState.value = UiState(loading = true)
        viewModelScope.launch {
            val result = bookRepository.updateBook(book)
            _actionState.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "UPDATE_BOOK_FAILED") }
            )
        }
    }

    fun recommend(branch: String?, semester: String?, limit: Int): LiveData<List<Book>> {
        val result = MutableLiveData<List<Book>>()
        viewModelScope.launch {
            result.value = bookRepository.recommendBooks(branch, semester, limit)
        }
        return result
    }

    fun getBookById(id: String): LiveData<Book?> {
        val result = MutableLiveData<Book?>()
        viewModelScope.launch { result.value = bookRepository.getBookById(id) }
        return result
    }

    fun deleteBook(id: String) {
        _actionState.value = UiState(loading = true)
        viewModelScope.launch {
            val result = bookRepository.deleteBook(id)
            _actionState.value = result.fold(
                onSuccess = { UiState(data = null) },
                onFailure = { UiState(error = it.message ?: "DELETE_BOOK_FAILED") }
            )
        }
    }
}
