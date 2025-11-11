package com.example.prueba_tecnica.ui.list

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prueba_tecnica.data.api.models.AbilityBasic
import com.example.prueba_tecnica.data.repository.PokemonRepository
import com.example.prueba_tecnica.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AbilityListViewModel @Inject constructor(
    private val repository: PokemonRepository
) : ViewModel() {
    
    private val _abilities = MutableLiveData<List<AbilityBasic>>(emptyList())
    val abilities: LiveData<List<AbilityBasic>> = _abilities
    
    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    
    private var currentOffset = 0
    private val pageSize = 10
    private var isLastPage = false
    
    private val _isLoadingMore = MutableLiveData(false)
    val isLoadingMore: LiveData<Boolean> = _isLoadingMore
    
    init {
        loadAbilities()
    }
    
    fun loadAbilities() {
        if (_isLoading.value == true) return
        
        viewModelScope.launch {
            repository.getAbilities(limit = pageSize, offset = 0).collect { resource ->
                when (resource) {
                    is Resource.Loading -> {
                        _isLoading.value = true
                        _error.value = null
                    }
                    is Resource.Success -> {
                        _isLoading.value = false
                        resource.data?.let { response ->
                            _abilities.value = response.results
                            currentOffset = pageSize
                            isLastPage = response.next == null
                        }
                    }
                    is Resource.Error -> {
                        _isLoading.value = false
                        _error.value = resource.message
                    }
                }
            }
        }
    }
    
    fun loadMoreAbilities() {
        if (_isLoadingMore.value == true || isLastPage || _isLoading.value == true) {
            return
        }
        
        _isLoadingMore.value = true
        
        viewModelScope.launch {
            repository.getAbilities(limit = pageSize, offset = currentOffset).collect { resource ->
                when (resource) {
                    is Resource.Loading -> {}
                    is Resource.Success -> {
                        _isLoadingMore.value = false
                        resource.data?.let { response ->
                            val currentList = _abilities.value ?: emptyList()
                            _abilities.value = currentList + response.results
                            currentOffset += pageSize
                            isLastPage = response.next == null
                        }
                    }
                    is Resource.Error -> {
                        _isLoadingMore.value = false
                        _error.value = resource.message
                    }
                }
            }
        }
    }
    
    fun clearError() {
        _error.value = null
    }
    
    fun retry() {
        currentOffset = 0
        isLastPage = false
        _isLoadingMore.value = false
        loadAbilities()
    }
}

