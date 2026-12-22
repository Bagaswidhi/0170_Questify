package com.gas.questify.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.gas.questify.repositori.QuestifyApplication

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            SessionViewModel(aplikasiQuestify().container.repositoryAuth)
        }
        initializer {
            LoginViewModel(aplikasiQuestify().container.repositoryAuth)
        }
    }
}

fun CreationExtras.aplikasiQuestify(): QuestifyApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as QuestifyApplication)