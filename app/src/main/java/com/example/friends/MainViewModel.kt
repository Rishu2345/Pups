package com.example.friends

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel: ViewModel() {
    private var _isReady = MutableStateFlow(false)
    var isReady = _isReady.asStateFlow()

    init {
        viewModelScope.launch {
            delay(2000)
            _isReady.value = true
        }
    }

    private var likedImage: LikedImages? = null
    fun setLikedImage(image: LikedImages){
        likedImage = image
    }
    fun getLikedImage(): LikedImages?{
        return likedImage

    }
}