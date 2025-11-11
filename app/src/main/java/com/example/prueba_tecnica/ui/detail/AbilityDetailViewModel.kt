package com.example.prueba_tecnica.ui.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prueba_tecnica.data.api.models.AbilityDetailResponse
import com.example.prueba_tecnica.data.repository.PokemonRepository
import com.example.prueba_tecnica.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AbilityDetailViewModel @Inject constructor(
    private val repository: PokemonRepository
) : ViewModel() {
    
    private val _abilityDetail = MutableLiveData<AbilityDetailResponse?>()
    val abilityDetail: LiveData<AbilityDetailResponse?> = _abilityDetail
    
    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    
    fun loadAbilityDetail(abilityId: Int) {
        if (_isLoading.value == true) return
        
        viewModelScope.launch {
            repository.getAbilityDetail(abilityId).collect { resource ->
                when (resource) {
                    is Resource.Loading -> {
                        _isLoading.value = true
                        _error.value = null
                    }
                    is Resource.Success -> {
                        _isLoading.value = false
                        _abilityDetail.value = resource.data
                    }
                    is Resource.Error -> {
                        _isLoading.value = false
                        _error.value = resource.message
                    }
                }
            }
        }
    }
    
    fun clearError() {
        _error.value = null
    }
    
    fun retry(abilityId: Int) {
        loadAbilityDetail(abilityId)
    }
}

