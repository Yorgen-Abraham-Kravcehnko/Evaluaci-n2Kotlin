package com.example.ev2rinconsur.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ev2rinconsur.data.remote.feriados.FeriadosClient
import com.example.ev2rinconsur.data.repository.FeriadosRepository

class FeriadosViewModelFactory(
    private val repository: FeriadosRepository = FeriadosRepository(FeriadosClient.api)
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FeriadosViewModel::class.java)) {
            return FeriadosViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
