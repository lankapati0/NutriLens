package com.akhilav.nutrilens.data.repository.local

import com.akhilav.nutrilens.data.local.dao.ProductDao
import com.akhilav.nutrilens.data.local.entity.ProductEntity
import com.akhilav.nutrilens.data.remote.api.OpenFoodFactsApi
import com.akhilav.nutrilens.data.remote.dto.ProductDto
import com.akhilav.nutrilens.data.repository.remote.firebase.FirestoreFoodRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import kotlin.collections.emptyList

class ProductRepository @Inject constructor(
    private val productDao: ProductDao,
    private val api: OpenFoodFactsApi,
    private val firestoreFoodRepository: FirestoreFoodRepository
) {
    suspend fun getProduct(barcode: String): ProductEntity? {

        val cleanBarcode = barcode.trim()
        if (cleanBarcode.isBlank()) return null

        // Check local database first
        val cachedProduct = productDao.getProductByBarcode(barcode)

        if (cachedProduct != null) {
            return cachedProduct
        }
        // 2. Check NutriLens Firestore database
        try{
            val firstoreProduct = firestoreFoodRepository.getProduct(cleanBarcode)
            if(firstoreProduct != null){
                val product = firstoreProduct.toEntity(cleanBarcode)
                productDao.insertProduct(product)
                return product
            }
        }catch (e: Exception){
            e.printStackTrace()
            // Continue to Open Food Facts if Firestore fails
        }
        // 3. Check Open Food Facts API
        return try {
            val response = api.getProduct(cleanBarcode)
            if (response.isSuccessful) {
                val body = response.body()

                if (body?.status == 1 && body.product != null) {
                    val product = body.product.toEntity(cleanBarcode)
                    productDao.insertProduct(product)
                    product
                } else {
                    null
                }
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun ProductDto.toEntity(barcode: String) = ProductEntity(
        barcode = barcode,
        productName = productName,
        brands = brands,
        categories = categories,
        imageUrl = imageUrl,
        energyKcal = nutriments?.energyKcal,
        proteins = nutriments?.proteins,
        carbohydrates = nutriments?.carbohydrates,
        fat = nutriments?.fat,
        sugars = nutriments?.sugars,
        fiber = nutriments?.fiber,
        salt = nutriments?.salt,
        vitaminA = nutriments?.vitaminA,
        vitaminC = nutriments?.vitaminC,
        vitaminD = nutriments?.vitaminD,
        vitaminB12 = nutriments?.vitaminB12,
        calcium = nutriments?.calcium,
        magnesium = nutriments?.magnesium,
        iron = nutriments?.iron,
        potassium = nutriments?.potassium,
        zinc = nutriments?.zinc,
        ingredientsText = ingredientsText,
        nutritionGrade = nutritionGrade,
        novaGroup = novaGroup,
        fatLevel = nutrientLevels?.fat,
        saturatedFatLevel = nutrientLevels?.saturatedFat,
        sugarLevel = nutrientLevels?.sugars,
        saltLevel = nutrientLevels?.salt,

        additivesCount = additivesCount,
        additivesTags = additivesTags?.joinToString(","),
        allergens = allergens,
        allergensTags = allergensTags?.joinToString(","),
        tracesTags = tracesTags?.joinToString(","),
        ingredientsAnalysisTags = ingredientsAnalysisTags?.joinToString(","),
        labelsTags = labelsTags?.joinToString(","),
        ecoScoreGrade = ecoScoreGrade
    )

    fun searchProduct(query: String): Flow<List<ProductEntity>>{
        return productDao.searchProducts(query)
    }

    fun getProductsByCategory(category:String, excludedBarcode:String): Flow<List<ProductEntity>>{
        return productDao.getProductsbyCategory(category,excludedBarcode)
    }

    suspend fun searchOnlineProducts(query:String): List<ProductEntity>{
        return try {
            val response = api.searchProducts(query)

            if(response.isSuccessful){
                val products = response.body()?.products.orEmpty()
                val entities = products.mapNotNull { dto ->
                    val barcode = dto.barcode?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    dto.toEntity(barcode)
                }
                entities.forEach { product ->
                    productDao.insertProduct(product)
                }
                entities
            } else {
                emptyList()
            }
        } catch (e: Exception){
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun updateFavorite(barcode: String,isFavorite: Boolean){
        productDao.updateFavorite(barcode,isFavorite)
    }

    fun getFavoriteProducts(): Flow<List<ProductEntity>>{
        return productDao.getFavoriteProduct()
    }

    suspend fun getProductDtoFromOpenFoodFacts(barcode: String): ProductDto?{
        val cleanBarcode = barcode.trim()
        if (cleanBarcode.isBlank()) return null

        return try{
            val response = api.getProduct(cleanBarcode)

            if(response.isSuccessful){
                val body = response.body()
                if(body?.status == 1){
                    body.product
                } else {
                    null
                }
            } else {
                null
            }
        }catch (e: Exception){
            e.printStackTrace()
            null
        }
    }



}