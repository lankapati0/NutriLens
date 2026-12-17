package com.akhilav.nutrilens.viewmodels.SuperAdmin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akhilav.nutrilens.data.remote.dto.ProductDto
import com.akhilav.nutrilens.data.remote.model.FirestoreProduct
import com.akhilav.nutrilens.data.repository.local.ProductRepository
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
class SuperAdminProductViewModel @Inject constructor(
    private val firestoreFoodRepository: FirestoreFoodRepository,
    private val productRepository: ProductRepository,
    private val firebaseAuth: FirebaseAuth
): ViewModel(){
    private val _product = MutableStateFlow<ProductDto?>(null)
    val product: StateFlow<ProductDto?> = _product

    private val _savedProductId = MutableStateFlow<String?>(null)
    val savedProductId: StateFlow<String?> = _savedProductId
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _source = MutableStateFlow<String?>(null)
    val source: StateFlow<String?> = _source
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error
    private val _success = MutableStateFlow<String?>(null)
    val success: StateFlow<String?> = _success

    fun lookupProduct(barcode: String){
        viewModelScope.launch {
            val cleanBarcode = barcode.trim()
            if (cleanBarcode.isBlank()) {
                _error.value = "Please scan a valid barcode."
                return@launch
            }
            _isLoading.value = true
            _product.value = null
            _source.value = null
            _error.value = null
            _success.value = null

            try {
                // Check Firestore only
                val firestoreProduct = firestoreFoodRepository.getProduct(cleanBarcode)

                if (firestoreProduct != null) {
                    _product.value = firestoreProduct
                    _source.value = "FIRESTORE"
                } else {
                    val message = "Product not found. You can enter its details manually."

                    _error.value = message
                    _isLoading.value = false

                    delay(3000.milliseconds)

                    if (_error.value == message) {
                        _error.value = null
                    }
                }

            } catch (e: Exception) {
                _error.value = e.message ?: "Unable to fetch product."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun uploadProduct(publish: Boolean = false){
        viewModelScope.launch {
            val currentProduct = _product.value
            if(currentProduct == null){
                _error.value = "No product available to upload."
                return@launch
            }
            val adminUid = firebaseAuth.currentUser?.uid
            if (adminUid.isNullOrBlank()) {
                _error.value = "Admin login required."
                return@launch
            }
            _isLoading.value = true
            _error.value = null
            _success.value = null
            try {
                firestoreFoodRepository.uploadProduct(
                    product = currentProduct,
                    adminUid = adminUid,
                    publish = publish
                )
                _source.value = "FIRESTORE"
                _success.value = if(publish){
                    "Product published successfully."
                } else {
                    "Product saved as draft."
                }
            }catch (e: Exception){
                _error.value = e.message ?: "Unable to upload product."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun saveNutriLensProduct(product: FirestoreProduct, publish: Boolean = false){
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
                val productId = firestoreFoodRepository.saveFirestoreProduct(product = product,
                    adminUid = adminUid, publish = publish)
                _savedProductId.value = productId
                _source.value = "FIRESTORE"
                _success.value = if (publish) {
                    "NutriLens product published successfully."
                } else {
                    "NutriLens product saved as draft."
                }
            } catch (e: Exception){
                _error.value = e.message ?: "Unable to save NutriLens product."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearProduct(){
        _product.value = null
        _error.value = null
        _success.value = null
        _source.value = null
    }
}