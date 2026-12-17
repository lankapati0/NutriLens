package com.akhilav.nutrilens.viewmodels.Auth

import android.app.Activity
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akhilav.nutrilens.data.local.database.NutriLensDatabase
import com.akhilav.nutrilens.data.local.datastore.NutritionPreferences
import com.akhilav.nutrilens.data.repository.local.Auth.AuthRepository
import com.akhilav.nutrilens.data.repository.local.ReportExportManager
import com.akhilav.nutrilens.utils.ThemePreferences
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
    val verificationId: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isNewUser: Boolean = false,
    val requiresEmailVerification: Boolean = false,
    val isEmailVerified: Boolean = false,
    val userRole: String? = null,
    val isRoleLoading: Boolean = false
)
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val database: NutriLensDatabase,
    private val nutritionPreferences: NutritionPreferences,
    private val themePreferences: ThemePreferences,
    private val reportExportManager: ReportExportManager,
    private val firestore: FirebaseFirestore
) : ViewModel() {

    val currentLoginProvider: String? get() = authRepository.currentLoginProvider

    private val _uiState = MutableStateFlow(
        AuthUiState(
            isAuthenticated = authRepository.currentUser != null
        )
    )

    val uiState = _uiState.asStateFlow()

    init {
        authRepository.currentUser?.uid?.let { uid ->
            loadUserRole(uid)
        }
    }

    private fun handleResult(result: Result<FirebaseUser>) {
        result.fold(
            onSuccess = {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isAuthenticated = true,
                    errorMessage = null,
                )
                loadUserRole(it.uid)
            },
            onFailure = { error ->
                Log.e("AuthViewModel", "Firebase authentication failed", error)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = when {
                        error.message?.contains("BILLING_NOT_ENABLED", ignoreCase = true) == true ->
                            "SMS verification is currently unavailable. Please try again later."

                        else ->
                            error.localizedMessage ?: "Authentication failed. Please try again."
                    }
                )
            }
        )
    }

    private fun handlePhoneResult(result: Result<FirebaseUser>,
                                  isNewUser: Boolean){
        result.fold(
            onSuccess = {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isAuthenticated = true,
                    isNewUser = isNewUser,
                    errorMessage = null,
                )
                loadUserRole(it.uid)
            },
            onFailure = { error ->
                handleResult(Result.failure(error))
            }
        )
    }

    fun registerWithEmail(email: String, password: String) {
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            errorMessage = null,
            successMessage = null
        )
        authRepository.registerWithEmail(email,password){ result ->
            result.fold(
                onSuccess = {
                    // Registration successful. Send verification email.
                    authRepository.sendEmailVerification { emailResult ->

                        emailResult.fold(
                            onSuccess = {
                                _uiState.value = _uiState.value.copy(
                                    isLoading = false,
                                    isAuthenticated = false,
                                    requiresEmailVerification = true,
                                    isEmailVerified = false,
                                    successMessage = "Verification email sent! Please check your inbox.",
                                    errorMessage = null
                                )
                            },
                            onFailure = { error ->
                                _uiState.value = _uiState.value.copy(
                                    isLoading = false,
                                    isAuthenticated = false,
                                    requiresEmailVerification = true,
                                    errorMessage = error.localizedMessage
                                        ?: "Unable to send verification email."
                                )
                            }
                        )
                    }
                },
                onFailure = { error ->
                    handleResult(Result.failure(error))
                }
            )
        }

    }

    fun loginWithEmail(email: String, password: String) {
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            errorMessage = null,
            successMessage = null
        )

        authRepository.loginWithEmail(email, password){result ->
            result.fold(
                onSuccess = { user ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Signed-in Firebase UID: ${user.uid}"
                    )
                    if (user.isEmailVerified) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isAuthenticated = true,
                            requiresEmailVerification = false,
                            isEmailVerified = true,
                            errorMessage = null,
                        )
                        loadUserRole(user.uid)
                    } else {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isAuthenticated = false,
                            requiresEmailVerification = true,
                            isEmailVerified = false,
                            errorMessage = null,
                            successMessage = "Please verify your email before continuing."
                        )
                    }
                },
                onFailure = { error ->
                    handleResult(Result.failure(error))
                }
            )
        }
    }

    fun resendVerificationEmail(){
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            successMessage = null,
            errorMessage = null
        )
        authRepository.sendEmailVerification { result ->
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Verification email sent again. Please check your inbox.",
                        errorMessage = null
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.localizedMessage
                            ?: "Unable to resend verification email."
                    )
                }
            )
        }
    }

    fun checkEmailVerification() {
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            errorMessage = null,
            successMessage = null
        )
        authRepository.checkEmailVerification { result ->
            result.fold(
                onSuccess = { isVerified ->

                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isEmailVerified = isVerified,
                        requiresEmailVerification = !isVerified,
                        isAuthenticated = isVerified,
                        successMessage = if (isVerified) {
                            "Email verified successfully!"
                        } else {
                            "Your email is not verified yet. Please check your inbox."
                        },
                        errorMessage = null
                    )
                    authRepository.currentUser?.uid?.let { uid ->
                        loadUserRole(uid)
                    }
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.localizedMessage
                            ?: "Unable to check email verification."
                    )
                }
            )
        }
    }

    fun sendPhoneOtp(activity: Activity, phoneNumber: String, onOtpReceived:(String)-> Unit = {}) {
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            errorMessage = null,
            verificationId = null
        )
        try {
        authRepository.sendPhoneOtp(
            activity = activity,
            phoneNumber = phoneNumber,
            onOtpReceived = {receivedOtp ->
                onOtpReceived(receivedOtp)
            },
            onCodeSent = { id ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    verificationId = id
                )
            },
            onResult = { result, isNewUser ->
                handlePhoneResult(result,isNewUser)
            }
        )
        }catch(e: NotImplementedError){
            handleUnexpectedError(e)
        } catch (exception: Exception){
            handleUnexpectedError(exception)
        }
    }

    fun verifyPhoneOtp(otp: String) {
        val id = _uiState.value.verificationId

        if (id == null) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Please request an OTP first"
            )
            return
        }

        _uiState.value = _uiState.value.copy(
            isLoading = true,
            errorMessage = null
        )
        try {
            authRepository.verifyPhoneOtp(
                verificationId = id,
                otp = otp,
                onResult = { result, isNewUser ->
                    handlePhoneResult(result,isNewUser)
                }
            )
        } catch(e: NotImplementedError){
            handleUnexpectedError(e)
        } catch (exception: Exception){
            handleUnexpectedError(exception)
        }
    }

    fun loginWithGoogle(idToken: String) {
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            errorMessage = null
        )

        authRepository.loginWithGoogle(idToken, ::handleResult)
    }

    fun signOut() {
        authRepository.signOut()

        _uiState.value = AuthUiState(
            isAuthenticated = false
        )
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null
        )
    }

    fun handleUnexpectedError(error: Throwable) {
        android.util.Log.e(
            "AuthViewModel",
            "Authentication error",
            error
        )

        _uiState.value = _uiState.value.copy(
            isLoading = false,
            errorMessage = when (error) {
                is NotImplementedError ->
                    "This authentication operation is not implemented yet."

                else ->
                    "Something went wrong. Please try again."
            }
        )
    }

    fun sendPasswordResetEmail(email:String){
        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null
            )
        }
        authRepository.sendPasswordResetEmail(email){result ->
            result.fold(onSuccess = {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        successMessage = "Password reset link sent! Please check your email."
                    )
                }
            },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage
                                ?: "Unable to send password reset email."
                        )
                    }
                })
        }
    }

    fun deleteAccount(onResult: (Result<Unit>) -> Unit){
        _uiState.update {
            it.copy(isLoading = true, errorMessage = null)
        }
        authRepository.deleteAccount { result ->
            result.fold(
                onSuccess = {
                    viewModelScope.launch {
                        try {
                            // Clear all local user data
                            Log.d("AccountCleanup", "Starting Room cleanup")
                            database.clearAllUserData()
                            Log.d("AccountCleanup", "Room cleanup successful")

                            Log.d("AccountCleanup", "Starting nutrition preferences cleanup")
                            nutritionPreferences.clearAllPreferences()
                            Log.d("AccountCleanup", "Nutrition preferences cleanup successful")

                            Log.d("AccountCleanup", "Starting theme cleanup")
                            themePreferences.clearThemePreference()
                            Log.d("AccountCleanup", "Theme cleanup successful")

                            Log.d("AccountCleanup", "Starting exported reports cleanup")
                            reportExportManager.clearExportedReports()
                            Log.d("AccountCleanup", "Exported reports cleanup successful")

                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    isAuthenticated = false,
                                    errorMessage = null
                                )
                            }

                            onResult(Result.success(Unit))

                        } catch (exception: Exception) {
                            Log.e(
                                "AuthViewModel",
                                "Local data cleanup failed",
                                exception
                            )

                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    isAuthenticated = false,
                                    errorMessage = "Account deleted, but local data cleanup failed."
                                )
                            }

                            onResult(Result.failure(exception))

                        } finally {
                            // Always sign out after Firebase account deletion
                            authRepository.signOut()
                        }
                    }
                },
                onFailure = { error ->

                    if (isAccountAlreadyDeleted(error)) {

                        viewModelScope.launch {
                            try {
                                // Account is already deleted from Firebase.
                                // Clear remaining local user data.
                                database.clearAllUserData()
                                nutritionPreferences.clearAllPreferences()
                                themePreferences.clearThemePreference()
                                reportExportManager.clearExportedReports()

                                _uiState.update {
                                    it.copy(
                                        isLoading = false,
                                        isAuthenticated = false,
                                        errorMessage = null
                                    )
                                }

                                onResult(Result.success(Unit))

                            } catch (exception: Exception) {
                                Log.e(
                                    "AuthViewModel",
                                    "Local cleanup failed for deleted account",
                                    exception
                                )

                                _uiState.update {
                                    it.copy(
                                        isLoading = false,
                                        isAuthenticated = false,
                                        errorMessage = "Account no longer exists, but local data cleanup failed."
                                    )
                                }

                                onResult(Result.failure(exception))

                            } finally {
                                authRepository.signOut()
                            }
                        }

                    } else {
                        // Network or another authentication error.
                        // Keep local data untouched.
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = error.localizedMessage
                                    ?: "Unable to delete account."
                            )
                        }

                        onResult(Result.failure(error))
                    }
                }
            )
        }
    }

    fun reauthenticateWithEmail(
        password: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        authRepository.reauthenticateWithEmail(password) { result ->
            onResult(result)
        }
    }

    fun reauthenticateWithPhone(
        verificationId: String,
        otp: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        authRepository.reauthenticateWithPhone(
            verificationId,
            otp
        ) { result ->
            onResult(result)
        }
    }

    fun sendPhoneReauthenticationOtp(activity: Activity,onCodeSent:(String)-> Unit,
                                     onResult: (Result<Unit>) -> Unit){
        authRepository.sendPhoneReauthenticationOtp(activity,onCodeSent,onResult)
    }

    private fun isAccountAlreadyDeleted(error: Throwable): Boolean{
        return error is FirebaseAuthInvalidUserException &&
                error.errorCode in listOf(
            "ERROR_USER_NOT_FOUND",
            "ERROR_USER_DISABLED"
                )
    }

    private fun loadUserRole(uid:String){
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isRoleLoading = true,
                    userRole = null
                )
            }

            try {
                val userDocument = firestore.collection("users").document(uid)
                var snapshot = userDocument.get().await()
/*                Log.d("ROLE_DEBUG", "Looking for document: users/$uid")
                Log.d("ROLE_DEBUG", "Document exists: ${snapshot.exists()}")
                Log.d("ROLE_DEBUG", "Document fields: ${snapshot.data}")
                Log.d("ROLE_DEBUG", "Role found: ${snapshot.getString("role")}")*/
                // Create a normal USER document if one doesn't exist.
                if(!snapshot.exists()){
                    userDocument.set(
                        mapOf("role" to "USER"), SetOptions.merge()
                    ).await()
                    snapshot = userDocument.get().await()
                }
                val role = snapshot.getString("role")
                val normalizedRole = role?.trim()?.uppercase()

                val finalRole = when (normalizedRole) {
                    "SUPER_ADMIN" -> "SUPER_ADMIN"
                    "USER", null, "" -> "USER"
                    else -> throw IllegalStateException("Invalid user role.")
                }

                _uiState.update {
                    it.copy(
                        userRole = finalRole,
                        isRoleLoading = false,
                        errorMessage = null
                    )
                }

                Log.d("AuthViewModel", "Role state updated: $finalRole")

            } catch (e: Exception){
                Log.e("AuthViewModel", "Unable to load user role", e)
                _uiState.update {
                    it.copy(
                        userRole = null,
                        isRoleLoading = false,
                        errorMessage = "Unable to verify your account role. Please try again."
                    )
                }
            }

        }
    }



    fun clearSuccessMessage(){
        _uiState.update { it.copy(successMessage = null) }
    }
}


