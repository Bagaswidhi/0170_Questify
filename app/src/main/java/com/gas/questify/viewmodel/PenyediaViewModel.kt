package com.gas.questify.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.gas.questify.repositori.QuestifyApplication
import com.gas.questify.viewmodel.admin.AnalitikAdminViewModel
import com.gas.questify.viewmodel.admin.DetailUserViewModel
import com.gas.questify.viewmodel.admin.EditUserViewModel
import com.gas.questify.viewmodel.admin.EntryUserViewModel
import com.gas.questify.viewmodel.admin.KelolaUserViewModel
import com.gas.questify.viewmodel.dosen.AnalitikDosenViewModel
import com.gas.questify.viewmodel.dosen.EditModulViewModel
import com.gas.questify.viewmodel.dosen.EntryModulViewModel
import com.gas.questify.viewmodel.dosen.KelolaChallengeViewModel
import com.gas.questify.viewmodel.dosen.KelolaModulViewModel
import com.gas.questify.viewmodel.mahasiswa.ChallengeMahasiswaViewModel
import com.gas.questify.viewmodel.mahasiswa.HasilChallengeViewModel
import com.gas.questify.viewmodel.mahasiswa.ModulMahasiswaViewModel

object PenyediaViewModel {
    val Factory = viewModelFactory {
        // ================= AUTH & SHARED =================
        initializer {
            SessionViewModel(aplikasiQuestify().container.repositoryAuth)
        }
        initializer {
            LoginViewModel(aplikasiQuestify().container.repositoryAuth)
        }
        initializer {
            DetailModulViewModel(
                savedStateHandle = createSavedStateHandle(),
                repositoryModul = aplikasiQuestify().container.repositoryModul
            )
        }

        // ================= MAHASISWA =================
        initializer {
            ModulMahasiswaViewModel(aplikasiQuestify().container.repositoryModul)
        }
        initializer {
            ChallengeMahasiswaViewModel(
                savedStateHandle = createSavedStateHandle(),
                repositoryChallenge = aplikasiQuestify().container.repositoryChallenge,
                repositoryModul = aplikasiQuestify().container.repositoryModul
            )
        }
        initializer {
            HasilChallengeViewModel(
                savedStateHandle = createSavedStateHandle(),
                repositoryAnalitik = aplikasiQuestify().container.repositoryAnalitik,
                repositoryModul = aplikasiQuestify().container.repositoryModul
            )
        }

        // ================= DOSEN =================
        initializer {
            KelolaModulViewModel(aplikasiQuestify().container.repositoryModul)
        }
        initializer {
            EntryModulViewModel(aplikasiQuestify().container.repositoryModul)
        }
        initializer {
            EditModulViewModel(
                savedStateHandle = createSavedStateHandle(),
                repositoryModul = aplikasiQuestify().container.repositoryModul
            )
        }
        initializer {
            KelolaChallengeViewModel(
                savedStateHandle = createSavedStateHandle(),
                repositoryChallenge = aplikasiQuestify().container.repositoryChallenge,
                repositoryModul = aplikasiQuestify().container.repositoryModul
            )
        }
        initializer {
            AnalitikDosenViewModel(
                repositoryAnalitik = aplikasiQuestify().container.repositoryAnalitik,
                repositoryModul = aplikasiQuestify().container.repositoryModul,
                repositoryChallenge = aplikasiQuestify().container.repositoryChallenge
            )
        }

        // ================= ADMIN =================
        initializer {
            KelolaUserViewModel(aplikasiQuestify().container.repositoryUser)
        }
        initializer {
            EntryUserViewModel(aplikasiQuestify().container.repositoryUser)
        }
        initializer {
            DetailUserViewModel(
                savedStateHandle = createSavedStateHandle(),
                repositoryUser = aplikasiQuestify().container.repositoryUser
            )
        }
        initializer {
            EditUserViewModel(
                savedStateHandle = createSavedStateHandle(),
                repositoryUser = aplikasiQuestify().container.repositoryUser
            )
        }
        initializer {
            AnalitikAdminViewModel(aplikasiQuestify().container.repositoryUser)
        }
    }
}

fun CreationExtras.aplikasiQuestify(): QuestifyApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as QuestifyApplication)