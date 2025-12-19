package com.team78.app.ui.screens.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.team78.app.data.model.Category
import com.team78.app.data.repository.TaskRepository
import com.team78.app.data.repository.TaskRepositoryImpl
import com.team78.app.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class LogTaskViewModel(
    private val repository: TaskRepository = TaskRepositoryImpl()
) : ViewModel() {

    private val _categoriesState = MutableStateFlow<Resource<List<Category>>>(Resource.Loading)
    val categoriesState: StateFlow<Resource<List<Category>>> = _categoriesState.asStateFlow()
    
    private val _submissionState = MutableStateFlow<Resource<Unit>?>(null)
    val submissionState: StateFlow<Resource<Unit>?> = _submissionState.asStateFlow()

    init {
        loadCategories()
    }

    fun loadCategories() {
        viewModelScope.launch {
            repository.getCategories().collect {
                _categoriesState.value = it
            }
        }
    }

    fun submitTask(category: Category, description: String, imageBytes: ByteArray?) {
        viewModelScope.launch {
            _submissionState.value = Resource.Loading
            
            val imageUrl: String? = if (imageBytes != null) {
                val fileName = "${UUID.randomUUID()}.jpg"
                when (val uploadResult = repository.uploadImage(imageBytes, fileName)) {
                    is Resource.Success -> uploadResult.data
                    is Resource.Error -> {
                        _submissionState.value = Resource.Error("Image upload failed: ${uploadResult.message}")
                        return@launch
                    }
                    else -> null
                }
            } else {
                null 
            }
            
            // NOTE: Requirement says IMAGE PROOF IS MANDATORY?
            // "Upload image proof" is a bullet point. Let's assume mandatory for now, or warn.
            // But let's allow optional for "Learning" maybe? No, let's enforce non-null image if bytes are missing.
            
            if (imageUrl == null && imageBytes == null) {
                 _submissionState.value = Resource.Error("Image proof is required.")
                 return@launch
            }

            _submissionState.value = repository.submitTask(category.id, description, imageUrl)
        }
    }
    
    fun resetState() {
        _submissionState.value = null
    }
}
