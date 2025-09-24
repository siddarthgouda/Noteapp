package com.example.noteapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteapp.data.api.RetrofitInstance
import com.example.noteapp.data.local.DataStore
import com.example.noteapp.data.models.Note
import com.example.noteapp.data.models.NoteRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class NoteViewModel(private val dataStore: DataStore) : ViewModel() {
    private val _notes = MutableStateFlow<List<Note>>(emptyList())
    val notes: StateFlow<List<Note>> = _notes

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun getNotes() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val token = dataStore.authToken.first()
                if (!token.isNullOrEmpty()) {
                    val response = RetrofitInstance.api.getNotes(token)
                    if (response.isSuccessful) {
                        _notes.value = response.body() ?: emptyList()
                    } else {
                        _errorMessage.value = "Failed to fetch notes"
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = "Network error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createNote(title: String, content: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                val token = dataStore.authToken.first()
                if (!token.isNullOrEmpty()) {
                    val response = RetrofitInstance.api.createNote(token,
                        NoteRequest(title, content)
                    )
                    if (response.isSuccessful) {
                        getNotes()
                        onSuccess()
                    } else {
                        _errorMessage.value = "Failed to create note"
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = "Network error: ${e.message}"
            }
        }
    }

    fun updateNote(id: String, title: String, content: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                val token = dataStore.authToken.first()
                if (!token.isNullOrEmpty()) {
                    val response = RetrofitInstance.api.updateNote(token, id, NoteRequest(title, content))
                    if (response.isSuccessful) {
                        getNotes()
                        onSuccess()
                    } else {
                        _errorMessage.value = "Failed to update note"
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = "Network error: ${e.message}"
            }
        }
    }

    fun deleteNote(id: String) {
        viewModelScope.launch {
            try {
                val token = dataStore.authToken.first()
                if (!token.isNullOrEmpty()) {
                    val response = RetrofitInstance.api.deleteNote(token, id)
                    if (response.isSuccessful) {
                        getNotes()
                    } else {
                        _errorMessage.value = "Failed to delete note"
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = "Network error: ${e.message}"
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}