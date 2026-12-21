package com.gas.questify.repositori

import com.gas.questify.modeldata.ChallengeRequest
import com.gas.questify.modeldata.DataChallenge
import com.gas.questify.modeldata.HasilSubmitChallenge
import com.gas.questify.modeldata.SubmitChallengeRequest

interface RepositoryChallenge {
    suspend fun getAllChallenges(idModul: Int? = null, search: String? = null): List<DataChallenge>
    suspend fun getChallengeById(id: Int): DataChallenge
    suspend fun createChallenge(request: ChallengeRequest): DataChallenge
    suspend fun updateChallenge(id: Int, request: ChallengeRequest): DataChallenge
    suspend fun deleteChallenge(id: Int): String
    suspend fun submitChallenge(id: Int, request: SubmitChallengeRequest): HasilSubmitChallenge
}