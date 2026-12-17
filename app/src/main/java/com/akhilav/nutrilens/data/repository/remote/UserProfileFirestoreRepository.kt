package com.akhilav.nutrilens.data.repository.remote

import com.akhilav.nutrilens.data.local.entity.UserProfileEntity
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.toObject
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserProfileFirestoreRepository @Inject constructor(){
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun saveUserProfile(
        profile: UserProfileEntity,
        uid:String,
        email: String?,
        phoneNumber: String?,
        providerId: String?
    ){
        val userData = hashMapOf(
            "uid" to uid,
            "email" to email,
            "phoneNumber" to phoneNumber,
            "providerId" to providerId,

            "displayName" to profile.displayName,
            "profileImageUrl" to profile.profileImageUrl,
            "heightCm" to profile.heightCm,
            "weightKg" to profile.weightKg,
            "dateOfBirth" to profile.dateOfBirth,
            "measurementSystem" to profile.measurementSystem,
            "bmrSex" to profile.bmrSex,
            "activityLevel" to profile.activityLevel,
            "gender" to profile.gender,
            "onboardingCompleted" to profile.onboardingCompleted,

            "updatedAt" to FieldValue.serverTimestamp()
        )
        firestore.collection("users").document(uid)
            .set(userData, SetOptions.merge()).await()
    }

    suspend fun isUserProfileExists(uid:String): Boolean {
        return firestore.collection("users")
            .document(uid).get().await().exists()
    }

    suspend fun getUserProfile(uid: String): UserProfileEntity?{
        return try {
            val document = firestore.collection("users")
                .document(uid).get().await()
            if(document.exists()){
                document.toObject(UserProfileEntity::class.java)?.copy(id=1)
            } else {
                null
            }
        } catch (e: Exception){
            throw e
        }
    }



}