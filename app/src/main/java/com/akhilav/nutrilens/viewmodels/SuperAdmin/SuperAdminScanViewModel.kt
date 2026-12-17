package com.akhilav.nutrilens.viewmodels.SuperAdmin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akhilav.nutrilens.data.remote.model.FirestoreProduct
import com.akhilav.nutrilens.data.repository.remote.firebase.FirestoreFoodRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class SuperAdminScanViewModel @Inject constructor(
    private val firestoreFoodRepository: FirestoreFoodRepository,
    private val firebaseAuth: FirebaseAuth
): ViewModel(){
    private val _existingProduct =
        MutableStateFlow<FirestoreProduct?>(null)
    val existingProduct: StateFlow<FirestoreProduct?> = _existingProduct

    private val _savedProductId =
        MutableStateFlow<String?>(null)
    val savedProductId: StateFlow<String?> = _savedProductId

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _success = MutableStateFlow<String?>(null)
    val success: StateFlow<String?> = _success

    fun lookupBarcode(barcode:String){
        viewModelScope.launch {
            val cleanBarcode = barcode.trim()

            if (cleanBarcode.isBlank()) {
                _error.value = "Please scan a valid barcode."
                return@launch
            }

            _isLoading.value = true
            _error.value = null
            _success.value = null
            _existingProduct.value = null

            try {
                val product = firestoreFoodRepository.getFirestoreProductByBarcode(cleanBarcode)
                _existingProduct.value = product
                if (product != null) {
                    _success.value = if (product != null) {
                        "Existing NutriLens product found. You can update it."
                    } else {
                        "New product. Add its ingredients and nutrition details."
                    }

                    val message = _success.value
                    delay(3000.milliseconds)

                    if (_success.value == message) {
                        _success.value = null
                    }
                }
            }catch (e: Exception){
                _error.value = e.message ?: "Unable to check product."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun saveProduct(product: FirestoreProduct, publish: Boolean = false){
        viewModelScope.launch {
            val adminUid = firebaseAuth.currentUser?.uid
            if (adminUid.isNullOrBlank()) {
                _error.value = "Admin login required."
                return@launch
            }

            _isLoading.value = true
            _error.value = null
            _success.value = null
            try {
                val existingId = _savedProductId.value ?: _existingProduct.value?.productId

                val productToSave = product.copy(
                    productId = existingId
                        ?: product.productId.takeIf { it.isNotBlank() }
                        ?: product.barcode?.trim().orEmpty()
                )

                val productId =
                    firestoreFoodRepository.saveFirestoreProduct(
                        product = productToSave,
                        adminUid = adminUid,
                        publish = publish
                    )

                _savedProductId.value = productId

                _success.value = if (publish) {
                    "Product published successfully."
                } else {
                    "Product saved as draft."
                }

            } catch (e: Exception) {
                _error.value =
                    e.message ?: "Unable to save product."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearScan() {
        _existingProduct.value = null
        _savedProductId.value = null
        _error.value = null
        _success.value = null
    }
}