package com.akhilav.nutrilens.data.repository.remote.firebase

import com.akhilav.nutrilens.data.remote.dto.ProductDto
import com.akhilav.nutrilens.data.remote.model.FirestoreProduct
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.gson.Gson
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreFoodRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val gson: Gson
){
    companion object {
        private const val COLLECTION_FOOD_PRODUCTS = "food_products"
    }
    private val foodCollection get() = firestore.collection(COLLECTION_FOOD_PRODUCTS)

    private fun normalizeBarcode(barcode:String): String {
        val cleanBarcode = barcode.trim()
        require(cleanBarcode.all { it.isDigit() }) {
            "Barcode must contain only digits."
        }

        require(cleanBarcode.length in listOf(8, 12, 13, 14)) {
            "Unsupported barcode length."
        }
        val digits = cleanBarcode.map { it.digitToInt() }
        val sum = digits.dropLast(1).reversed().mapIndexed { index, digit ->
            digit * if(index%2 == 0) 3 else 1
        }.sum()

        val expectedCheckDigit = (10 - (sum%10)) % 10
        require(expectedCheckDigit == digits.last()) {
            "Invalid barcode check digit."
        }
        return cleanBarcode.padStart(14,'0')
    }

    suspend fun saveFirestoreProduct(product: FirestoreProduct, adminUid: String,publish:Boolean = false):String{
        require(product.productName.isNotBlank()) {
            "Product name is required."
        }

        require(adminUid.isNotBlank()) {
            "Admin UID is required."
        }

        val barcode = product.barcode?.trim()?.takeIf {
            it.isNotBlank()
        }

        require(barcode == null || barcode.all { it.isDigit() }) {
            "Barcode must contain only digits."
        }

        if(barcode != null){
            val currentProductId = product.productId.takeIf { it.isNotBlank() }
            require(
                !barcodeAlreadyExists(barcode, currentProductId)
            ) {
                "A product with this barcode already exists."
            }
        }

        val productId = product.productId.takeIf { it.isNotBlank() } ?: barcode ?: foodCollection.document().id
        val document = foodCollection.document(productId)
        val existing = document.get().await()

        val productToSave = product.copy(
            productId = productId,
            barcode = barcode,
            normalizedBarcode = barcode?.let { normalizeBarcode(it) },
            source = product.source.ifBlank { "NUTRILENS" },
            status = if(publish) "PUBLISHED" else "DRAFT",
            schemaVersion = 1,
            createdBy = if (existing.exists()) {
                existing.getString("createdBy") ?: adminUid
            } else {
                adminUid
            },
            updatedBy = adminUid
        )
        val productData = gson.fromJson(gson.toJson(productToSave), Map::class.java).toMutableMap()

        productData["createdAt"] = if(existing.exists()){
            existing.get("createdAt")
        } else {
            FieldValue.serverTimestamp()
        }
        productData["updatedAt"] = FieldValue.serverTimestamp()
        document.set(productData, SetOptions.merge()).await()
        return productId
    }

    suspend fun getFirestoreProductByBarcode(barcode: String): FirestoreProduct?{
        val normalizeBarcode = normalizeBarcode(barcode)
        // Search new NutriLens product records.
        val result = foodCollection.whereEqualTo("normalizedBarcode",normalizeBarcode)
            .limit(1).get().await()
        val matchingDocument = result.documents.firstOrNull()
        if(matchingDocument != null){
            return matchingDocument.toObject(FirestoreProduct::class.java)
        }
        // Backward compatibility with old barcode-based documents.
        val legacyDocument = foodCollection.document(barcode.trim()).get().await()

        if(legacyDocument.exists()){
            return legacyDocument.toObject(FirestoreProduct::class.java)
        }
        return null
    }
    suspend fun barcodeAlreadyExists(
        barcode: String,
        excludeProductId: String? = null
    ): Boolean {

        val normalizedBarcode = normalizeBarcode(barcode)

        val result = foodCollection
            .whereEqualTo("normalizedBarcode", normalizedBarcode)
            .get()
            .await()

        val duplicateExists = result.documents.any { document ->
            document.id != excludeProductId
        }

        if (duplicateExists) {
            return true
        }

        // Check legacy documents that use the original barcode as ID.
        val legacyDocument = foodCollection
            .document(barcode.trim())
            .get()
            .await()

        return legacyDocument.exists() &&
                legacyDocument.id != excludeProductId
    }

    suspend fun productExists(barcode: String): Boolean {
        require(barcode.isNotBlank()) { "Barcode cannot be empty." }
        return foodCollection.document(barcode).get().await().exists()
    }

    suspend fun getProduct(barcode:String): ProductDto? {
        require(barcode.isNotBlank()) { "Barcode cannot be empty." }
        val snapshot = foodCollection.document(barcode).get().await()
        if(!snapshot.exists()) return null

        return gson.fromJson(
            gson.toJson(snapshot.data), ProductDto::class.java
        )
    }

    suspend fun uploadProduct(product: ProductDto,adminUid:String, publish: Boolean = false){
        val barcode = product.barcode?.trim()?.takeIf { it.isNotBlank() }

        require(!product.productName.isNullOrBlank()) {
            "Product name is required."
        }

        require(adminUid.isNotBlank()) {
            "Admin UID is required."
        }
// Use barcode for existing barcode products.
        // Generate a unique ID when barcode is unavailable.
        val document = if (barcode != null) {
            foodCollection.document(barcode)
        } else {
            foodCollection.document()
        }
        val existing = document.get().await()

        val productData = gson.fromJson(
            gson.toJson(product),
            Map::class.java
        ).toMutableMap()

        productData["code"] = barcode
        productData["productId"] = document.id
        productData["source"] = "NUTRILENS"
        productData["status"] = if (publish) "PUBLISHED" else "DRAFT"
        productData["updatedBy"] = adminUid
        productData["updatedAt"] = FieldValue.serverTimestamp()

        productData.remove("barcode")

        if (!existing.exists()) {
            productData["createdBy"] = adminUid
            productData["createdAt"] = FieldValue.serverTimestamp()
        }

        document.set(productData, SetOptions.merge()).await()
    }

    suspend fun deleteDraft(barcode: String){
        require(barcode.isNotBlank()) { "Barcode cannot be empty." }
        val document = foodCollection.document(barcode)
        val snapshot = document.get().await()

        require(snapshot.getString("status") == "DRAFT") {
            "Only draft products can be deleted using this operation."
        }

        document.delete().await()
    }

}