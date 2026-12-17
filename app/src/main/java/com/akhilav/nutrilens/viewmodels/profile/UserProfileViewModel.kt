package com.akhilav.nutrilens.viewmodels.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akhilav.nutrilens.data.local.entity.UserProfileEntity
import com.akhilav.nutrilens.data.repository.local.Auth.AuthRepository
import com.akhilav.nutrilens.data.repository.local.UserProfileRepository
import com.akhilav.nutrilens.data.repository.remote.UserProfileFirestoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

@HiltViewModel
class UserProfileViewModel @Inject constructor(
    private val repository: UserProfileRepository,
    private val firestoreRepository: UserProfileFirestoreRepository,
    private val authRepository: AuthRepository
): ViewModel(){

    val profile = repository.getProfile().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000),null)
    private val profileUpdatedMutext = Mutex()
    val isProfileLoaded = repository.getProfile()
        .map { true }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            false
        )

    fun saveProfile(profile: UserProfileEntity){
        viewModelScope.launch {
            repository.saveProfile(profile)
        }
    }

    fun updateProfile(transform: (UserProfileEntity) -> UserProfileEntity){
        viewModelScope.launch {
            profileUpdatedMutext.withLock {
                val currentProfile = repository.getProfile().first() ?: UserProfileEntity()
                val updatedProfile = transform(currentProfile)
                repository.saveProfile(updatedProfile)
            }
        }
    }

    suspend fun updateProfileAndWait(transform: (UserProfileEntity) -> UserProfileEntity){
        profileUpdatedMutext.withLock {
            val currentProfile = repository.getProfile().first() ?: UserProfileEntity()
            repository.saveProfile(transform(currentProfile))
        }
    }

    fun resetProfile(onComplete:()-> Unit){
        viewModelScope.launch {
            repository.deleteProfile()
            repository.saveProfile(UserProfileEntity())
            onComplete()
        }
    }
    suspend fun getProfileOnce(): UserProfileEntity? {
        return repository.getProfile().first()
    }

    suspend fun restoreProfileFromFirestore(): Result<UserProfileEntity?> {
        return try {
            val user = authRepository.currentUser
                ?: throw Exception("No authenticated user found")

            val firestoreProfile = firestoreRepository.getUserProfile(user.uid)

            if (firestoreProfile != null) {
                repository.saveProfile(firestoreProfile)
            }

            Result.success(firestoreProfile)
        } catch (e: Exception){
            Result.failure(e)
        }
    }

    suspend fun syncProfileToFirestore(): Result<Unit> {
        return try {
            val currentProfile = repository.getProfile().first() ?: throw Exception("User profile not found")

            val user = authRepository.currentUser ?: throw Exception("No authenticated user found")

            val providerId = user.providerData.firstOrNull {it.providerId != "firebase"}?.providerId
            firestoreRepository.saveUserProfile(
                profile = currentProfile,
                uid = user.uid,
                email = user.email,
                phoneNumber = user.phoneNumber,
                providerId = providerId
            )
            Result.success(Unit)
        } catch (e: Exception){
            Result.failure(e)
        }
    }

    suspend fun syncProfileIfMissing(): Result<Unit> {
        return try {
            val user = authRepository.currentUser
                ?: throw Exception("No authenticated user found")

            val exists = firestoreRepository.isUserProfileExists(user.uid)
            if(!exists){
                syncProfileToFirestore()
            }else {
                Result.success(Unit)
            }

        } catch (e: Exception){
            Result.failure(e)
        }
    }

}
