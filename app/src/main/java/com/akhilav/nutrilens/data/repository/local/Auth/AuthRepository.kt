package com.akhilav.nutrilens.data.repository.local.Auth

import android.app.Activity
import android.util.Log
import com.google.firebase.FirebaseException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(){

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    val currentUser: FirebaseUser?
        get() = auth.currentUser
    val currentLoginProvider:String?
        get() = auth.currentUser?.providerData?.firstOrNull(){
            it.providerId == "password" ||
            it.providerId == "phone"
        }?.providerId

    // Email registration
    fun registerWithEmail(
        email: String,
        password: String,
        onResult: (Result<FirebaseUser>) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    auth.currentUser?.let {
                        onResult(Result.success(it))
                    }
                } else {
                    onResult(
                        Result.failure(
                            task.exception ?: Exception("Registration failed")
                        )
                    )
                }
            }
    }

    // Email login
    fun loginWithEmail(
        email: String,
        password: String,
        onResult: (Result<FirebaseUser>) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    auth.currentUser?.let {
                        onResult(Result.success(it))
                    }
                } else {
                    onResult(
                        Result.failure(
                            task.exception ?: Exception("Login failed")
                        )
                    )
                }
            }
    }

    // Google login using Google ID token
    fun loginWithGoogle(
        idToken: String,
        onResult: (Result<FirebaseUser>) -> Unit
    ) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)

        auth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    auth.currentUser?.let {
                        onResult(Result.success(it))
                    }
                } else {
                    onResult(
                        Result.failure(
                            task.exception ?: Exception("Google login failed")
                        )
                    )
                }
            }
    }

    // Verify phone OTP
    fun verifyPhoneOtp(
        verificationId: String,
        otp: String,
        onResult: (Result<FirebaseUser>, Boolean) -> Unit
    ) {
        val credential =
            PhoneAuthProvider
                .getCredential(verificationId, otp)

        auth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    auth.currentUser?.let { user ->
                        val isNewUser = task.result ?.additionalUserInfo?.isNewUser == true
                        onResult(Result.success(user),isNewUser)
                    }
                } else {
                    onResult(
                        Result.failure(
                            task.exception ?: Exception("OTP verification failed")
                        ),false
                    )
                }
            }
    }


    fun sendPhoneOtp(
        activity: Activity,
        phoneNumber: String,
        onCodeSent: (String) -> Unit,
        onOtpReceived: (String) -> Unit,
        onResult: (Result<FirebaseUser>, Boolean) -> Unit
    ) {
        val callbacks =
            object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

                override fun onVerificationCompleted(
                    credential: PhoneAuthCredential
                ) {
                    credential.smsCode?.let { code ->
                        onOtpReceived(code)
                    }

                    auth.signInWithCredential(credential)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                auth.currentUser?.let { user ->
                                    val isNewUser = task.result?.additionalUserInfo?.isNewUser == true
                                    onResult(Result.success(user),isNewUser)
                                } ?: onResult(
                                    Result.failure(Exception("User not found")),false
                                )
                            } else {
                                onResult(
                                    Result.failure(
                                        task.exception
                                            ?: Exception("Phone verification failed")
                                    ),false
                                )
                            }
                        }
                }

                override fun onVerificationFailed(p0: FirebaseException) {
                    onResult(Result.failure(p0),false)
                }

                override fun onCodeSent(
                    verificationId: String,
                    token: PhoneAuthProvider.ForceResendingToken
                ) {
                    onCodeSent(verificationId)
                }
            }

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    fun sendPasswordResetEmail(email:String, onResult:(Result<Unit>)-> Unit){
        auth.sendPasswordResetEmail(email).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                onResult(Result.success(Unit))
            } else {
                onResult(
                    Result.failure(
                        task.exception
                            ?: Exception("Unable to send password reset email.")
                    )
                )
            }
        }
    }

    fun reauthenticateWithEmail(
        password: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        val user = auth.currentUser
        val email = user?.email

        if (user == null || email == null) {
            onResult(
                Result.failure(
                    Exception("Email account not found.")
                )
            )
            return
        }

        val credential = EmailAuthProvider.getCredential(
            email,
            password
        )

        user.reauthenticate(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onResult(Result.success(Unit))
                } else {
                    onResult(
                        Result.failure(
                            task.exception
                                ?: Exception("Password verification failed.")
                        )
                    )
                }
            }
    }

    fun reauthenticateWithPhone(verificationId: String,otp: String, onResult: (Result<Unit>) -> Unit){
        val user = auth.currentUser
        if (user == null) {
            onResult(
                Result.failure(Exception("No authenticated user found."))
            )
            return
        }
        val credential = PhoneAuthProvider.getCredential(
            verificationId,
            otp
        )

        user.reauthenticate(credential).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                onResult(Result.success(Unit))
            } else {
                onResult(
                    Result.failure(
                        task.exception
                            ?: Exception("Phone verification failed.")
                    )
                )
            }
        }


    }

    fun deleteAccount(onResult: (Result<Unit>) -> Unit){
        val user = auth.currentUser
        if(user == null){
            onResult(
                Result.failure(
                    FirebaseAuthInvalidUserException("ERROR_USER_NOT_FOUND", "Account no longer exists.")
                )
            )
            return
        }

        user.delete().addOnCompleteListener { task ->
            if(task.isSuccessful){
                onResult(Result.success(Unit))
            } else {
                val exception = task.exception

                val errorMessage = if (exception is FirebaseAuthException) {
                    "${exception.errorCode}: ${exception.localizedMessage}"

                } else {
                    exception?.localizedMessage ?: "Unknown Firebase error"
                }
                onResult(
                    Result.failure(exception ?: Exception("Unable to delete account."))
                )
            }
        }
    }

    fun sendPhoneReauthenticationOtp(activity: Activity, onCodeSent: (String) -> Unit,
                                     onResult: (Result<Unit>) -> Unit){
        val user = auth.currentUser
        val phoneNumber = user?.phoneNumber
        if (user == null || phoneNumber.isNullOrBlank()) {
            onResult(
                Result.failure(Exception("Phone number not found."))
            )
            return
        }
        val callback =
            object: PhoneAuthProvider.OnVerificationStateChangedCallbacks(){
                override fun onVerificationCompleted(p0: PhoneAuthCredential) {
                    user.reauthenticate(p0)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                onResult(Result.success(Unit))
                            } else {
                                onResult(
                                    Result.failure(
                                        task.exception
                                            ?: Exception("Phone verification failed.")
                                    )
                                )
                            }
                        }
                }

                override fun onVerificationFailed(exception: FirebaseException) {
                    onResult(Result.failure(exception))
                }

                override fun onCodeSent(p0: String, p1: PhoneAuthProvider.ForceResendingToken) {
                    onCodeSent(p0)
                }
            }

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callback)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    fun sendEmailVerification(onResult: (Result<Unit>) -> Unit){
        val user = auth.currentUser
        if (user == null) {
            onResult(
                Result.failure(
                    Exception("No authenticated user found.")
                )
            )
            return
        }
        user.sendEmailVerification()
            .addOnCompleteListener { task ->
                if(task.isSuccessful){
                    onResult(Result.success(Unit))
                } else {
                    onResult(Result.failure(task.exception
                        ?: Exception("Unable to send verification email.")))
                }
            }
    }

    // Reload user and check email verification
    fun checkEmailVerification(onResult: (Result<Boolean>) -> Unit){
        val user = auth.currentUser
        if (user == null) {
            onResult(
                Result.failure(
                    Exception("No authenticated user found.")
                )
            )
            return
        }
        user.reload().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                onResult(
                    Result.success(user.isEmailVerified)
                )
            } else {
                onResult(
                    Result.failure(
                        task.exception
                            ?: Exception("Unable to check email verification.")
                    )
                )
            }
        }
    }

    fun signOut() {
        auth.signOut()
    }
}
