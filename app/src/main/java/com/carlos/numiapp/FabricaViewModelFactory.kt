package com.carlos.numiapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class FabricaViewModelFactory(private val dao: UserStatsDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FabricaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FabricaViewModel(dao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}