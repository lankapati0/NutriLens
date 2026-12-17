package com.akhilav.nutrilens.ui.screens.SuperAdmin

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageProxy
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akhilav.nutrilens.data.remote.model.FirestoreNutritionData
import com.akhilav.nutrilens.data.remote.model.FirestoreProduct
import com.akhilav.nutrilens.ui.theme.BrandOceanTeal
import com.akhilav.nutrilens.utils.BarcodeAnalyzer
import com.akhilav.nutrilens.utils.CameraPreview
import com.akhilav.nutrilens.utils.SuperAdmin.FrontProductData
import com.akhilav.nutrilens.utils.SuperAdmin.FrontProductParser
import com.akhilav.nutrilens.utils.SuperAdmin.SuperAdminCameraPreview
import com.akhilav.nutrilens.utils.parser.FoodImageAnalyzer
import com.akhilav.nutrilens.utils.parser.FoodRecognitionResult
import com.akhilav.nutrilens.utils.parser.IngredientLabelAnalyzer
import com.akhilav.nutrilens.utils.parser.IngredientLabelData
import com.akhilav.nutrilens.utils.parser.IngredientLabelParser
import com.akhilav.nutrilens.utils.parser.IngredientTextLine
import com.akhilav.nutrilens.utils.parser.NutritionLabelData
import com.akhilav.nutrilens.utils.parser.NutritionLabelParser
import com.akhilav.nutrilens.viewmodels.SuperAdmin.SuperAdminProductViewModel
import com.akhilav.nutrilens.viewmodels.SuperAdmin.SuperAdminScanViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.collections.emptyList

@OptIn(ExperimentalMaterial3Api::class)

@Composable
fun SuperAdminProductScreen(
    scanViewModel: SuperAdminScanViewModel = hiltViewModel()
) {
    val existingFirestoreProduct by scanViewModel.existingProduct.collectAsState()
    val scanLoading by scanViewModel.isLoading.collectAsState()
    val scanError by scanViewModel.error.collectAsState()
    val scanSuccess by scanViewModel.success.collectAsState()

    val context = LocalContext.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var captureRequest by remember { mutableIntStateOf(0) }
    var barcodeResetRequest by remember { mutableIntStateOf(0) }
    var isFlashOn by remember { mutableStateOf(false) }

    var showProductStudio by remember { mutableStateOf(false) }
    var showAddNutrientDialog by remember { mutableStateOf(false) }

    var productNameInput by remember { mutableStateOf("") }
    var brandInput by remember { mutableStateOf("") }
    var barcodeInput by remember { mutableStateOf("") }
    var descriptionInput by remember { mutableStateOf("") }

    var ingredientsInput by remember { mutableStateOf("") }
    var containsInput by remember { mutableStateOf("") }
    var mayContainInput by remember { mutableStateOf("") }
    var servingSizeInput by remember { mutableStateOf("") }

    var nutrientRows by remember {
        mutableStateOf<List<NutritionLabelData>>(emptyList())
    }

    var allOcrText by remember {
        mutableStateOf<List<IngredientTextLine>>(emptyList())
    }

    var newNutrientName by remember { mutableStateOf("") }
    var newNutrientValue by remember { mutableStateOf("") }

    var lastLookedUpBarcode by remember {
        mutableStateOf<String?>(null)
    }

    // Automatically process all OCR text.
    fun processOcrResult(text: List<IngredientTextLine>) {

        if (text.isEmpty()) return

        allOcrText = (allOcrText + text)
            .distinctBy { it.text.trim().lowercase() }

        // Product name and brand
        val productData = FrontProductParser.parse(text)

        productData?.productName?.let { name ->
            if (name.isNotBlank()) {
                productNameInput = name
            }
        }

        productData?.brand?.let { brand ->
            if (brand.isNotBlank()) {
                brandInput = brand
            }
        }

        // Ingredients and allergens
        val ingredientResult = IngredientLabelParser.parse(text)

        ingredientResult?.let { result ->

            result.ingredientsText
                ?.takeIf { it.isNotBlank() }
                ?.let { ingredientsInput = it }

            result.containsStatement
                ?.takeIf { it.isNotBlank() }
                ?.let { containsInput = it }

            result.mayContainStatement
                ?.takeIf { it.isNotBlank() }
                ?.let { mayContainInput = it }
        }

        // Nutrition information
        val nutritionResult = NutritionLabelParser.parse(text)

        if (nutritionResult.isNotEmpty()) {
            nutrientRows = nutritionResult
        }

        showProductStudio = true
    }

    // Camera permission
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {

        if (hasCameraPermission) {

            SuperAdminCameraPreview(
                isFlashOn = isFlashOn,
                captureRequest = captureRequest,
                barcodeResetRequest = barcodeResetRequest,

                // Barcode detection is automatic.
                onBarcodeDetected = { barcode ->

                    if (barcode.isNotBlank()) {

                        barcodeInput = barcode

                        showProductStudio = true

                        // Avoid looking up the same barcode repeatedly.
                        if (lastLookedUpBarcode != barcode) {

                            lastLookedUpBarcode = barcode

                            scanViewModel.lookupBarcode(barcode)
                        }
                    }
                },

                // Process all detected product text.
                onTextDetected = { text ->
                    processOcrResult(text)
                },

                modifier = Modifier.fillMaxSize()
            )
        }

        if (!hasCameraPermission) {

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(48.dp)
                )

                Text(
                    text = "Camera permission required",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge
                )

                Button(
                    onClick = {
                        permissionLauncher.launch(
                            Manifest.permission.CAMERA
                        )
                    }
                ) {
                    Text("Allow Camera")
                }
            }
        }

        // Top heading
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "NutriLens",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Scan any side of the product package",
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Camera frame
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(width = 280.dp, height = 300.dp)
        ) {

            val cornerColor = Color.White
            val cornerLength = 30.dp
            val cornerThickness = 4.dp

            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .size(cornerLength, cornerThickness)
                    .background(cornerColor)
            )

            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .size(cornerThickness, cornerLength)
                    .background(cornerColor)
            )

            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .size(cornerLength, cornerThickness)
                    .background(cornerColor)
            )

            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .size(cornerThickness, cornerLength)
                    .background(cornerColor)
            )

            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .size(cornerLength, cornerThickness)
                    .background(cornerColor)
            )

            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .size(cornerThickness, cornerLength)
                    .background(cornerColor)
            )

            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .size(cornerLength, cornerThickness)
                    .background(cornerColor)
            )

            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .size(cornerThickness, cornerLength)
                    .background(cornerColor)
            )
        }

        // Camera controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            if (scanLoading) {

                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = BrandOceanTeal
                )

                Text(
                    text = "Checking product information...",
                    color = Color.White,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            Button(
                onClick = {
                    captureRequest++
                },
                enabled = hasCameraPermission && !scanLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandOceanTeal
                )
            ) {

                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null
                )

                Spacer(Modifier.width(10.dp))

                Text(
                    text = "Scan Product",
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                TextButton(
                    onClick = {
                        isFlashOn = !isFlashOn
                    }
                ) {

                    Icon(
                        imageVector = if (isFlashOn) {
                            Icons.Default.FlashOn
                        } else {
                            Icons.Default.FlashOff
                        },
                        contentDescription = null,
                        tint = Color.White
                    )

                    Spacer(Modifier.width(6.dp))

                    Text(
                        text = if (isFlashOn) "Flash On" else "Flash Off",
                        color = Color.White
                    )
                }

                TextButton(
                    onClick = {
                        showProductStudio = true
                    }
                ) {

                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = Color.White
                    )

                    Spacer(Modifier.width(6.dp))

                    Text(
                        text = "Product Studio",
                        color = Color.White
                    )
                }
            }

            Text(
                text = "Scan the front first, then turn the package around to scan its label and barcode.",
                color = Color.White.copy(alpha = 0.75f),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
        }

        // Error message
        scanError?.let { message ->

            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 120.dp, start = 20.dp, end = 20.dp),
                color = Color(0xFFFFEBEE),
                shape = RoundedCornerShape(12.dp)
            ) {

                Text(
                    text = message,
                    color = Color(0xFFB71C1C),
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        // Success message
        scanSuccess?.let { message ->

            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 170.dp, start = 20.dp, end = 20.dp),
                color = Color(0xFFE8F5E9),
                shape = RoundedCornerShape(12.dp)
            ) {

                Text(
                    text = message,
                    color = Color(0xFF1B5E20),
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }

    // Load an existing Firestore product.
    LaunchedEffect(existingFirestoreProduct) {

        existingFirestoreProduct?.let { food ->

            productNameInput = food.productName
            brandInput = food.brand.orEmpty()

            barcodeInput = food.barcode
                ?: food.normalizedBarcode.orEmpty()

            descriptionInput = food.description.orEmpty()

            ingredientsInput =
                food.ingredients?.ingredientsText.orEmpty()

            containsInput =
                food.ingredients?.containsStatement.orEmpty()

            mayContainInput =
                food.ingredients?.mayContainStatement.orEmpty()

            servingSizeInput =
                food.nutrition?.servingSize.orEmpty()

            nutrientRows =
                food.nutrition?.labelRows.orEmpty()

            showProductStudio = true
        }
    }

    // Product Studio
    if (showProductStudio) {

        ModalBottomSheet(
            onDismissRequest = {
                showProductStudio = false
            }
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                Text(
                    text = "Product Studio",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Review and edit the scanned product information.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Raw OCR
                if (allOcrText.isNotEmpty()) {

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            Text(
                                text = "Raw OCR Result",
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = allOcrText.joinToString("\n") {
                                    it.text
                                },
                                style = MaterialTheme.typography.bodySmall
                            )

                            OutlinedButton(
                                onClick = {

                                    val clipboard =
                                        context.getSystemService(
                                            Context.CLIPBOARD_SERVICE
                                        ) as ClipboardManager

                                    clipboard.setPrimaryClip(
                                        ClipData.newPlainText(
                                            "NutriLens OCR",
                                            allOcrText.joinToString("\n") {
                                                it.text
                                            }
                                        )
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Copy OCR Text")
                            }
                        }
                    }
                }

                // Product identity
                Text(
                    text = "01 · Product Identity",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = productNameInput,
                    onValueChange = { productNameInput = it },
                    label = { Text("Product Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = brandInput,
                    onValueChange = { brandInput = it },
                    label = { Text("Brand") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = barcodeInput,
                    onValueChange = { barcodeInput = it },
                    label = { Text("Barcode") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = descriptionInput,
                    onValueChange = { descriptionInput = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5
                )

                HorizontalDivider()

                // Ingredients
                Text(
                    text = "02 · Ingredients",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = ingredientsInput,
                    onValueChange = { ingredientsInput = it },
                    label = { Text("Ingredients") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4,
                    maxLines = 8
                )

                HorizontalDivider()

                // Allergens
                Text(
                    text = "03 · Allergens",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = containsInput,
                    onValueChange = { containsInput = it },
                    label = { Text("Contains") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )

                OutlinedTextField(
                    value = mayContainInput,
                    onValueChange = { mayContainInput = it },
                    label = { Text("May Contain") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )

                HorizontalDivider()

                // Nutrition
                Text(
                    text = "04 · Nutrition",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = servingSizeInput,
                    onValueChange = { servingSizeInput = it },
                    label = { Text("Serving Size") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (nutrientRows.isEmpty()) {

                    Text(
                        text = "No nutrition information detected yet.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                nutrientRows.forEachIndexed { index, row ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {

                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            Text(
                                text = row.nutrient,
                                fontWeight = FontWeight.Bold
                            )

                            OutlinedTextField(
                                value = row.per100g.orEmpty(),
                                onValueChange = { value ->
                                    nutrientRows =
                                        nutrientRows.toMutableList().also {
                                            it[index] = it[index].copy(
                                                per100g = value
                                            )
                                        }
                                },
                                label = { Text("Per 100g") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = row.perServing.orEmpty(),
                                onValueChange = { value ->
                                    nutrientRows =
                                        nutrientRows.toMutableList().also {
                                            it[index] = it[index].copy(
                                                perServing = value
                                            )
                                        }
                                },
                                label = { Text("Per Serving") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = row.rda.orEmpty(),
                                onValueChange = { value ->
                                    nutrientRows =
                                        nutrientRows.toMutableList().also {
                                            it[index] = it[index].copy(
                                                rda = value
                                            )
                                        }
                                },
                                label = { Text("RDA") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        newNutrientName = ""
                        newNutrientValue = ""
                        showAddNutrientDialog = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null
                    )

                    Spacer(Modifier.width(8.dp))

                    Text("Add Custom Nutrient")
                }

                HorizontalDivider()

                // Product readiness
                val completedFields = listOf(
                    productNameInput.isNotBlank(),
                    ingredientsInput.isNotBlank(),
                    nutrientRows.isNotEmpty()
                ).count { it }

                LinearProgressIndicator(
                    progress = {
                        completedFields / 3f
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                )

                Text(
                    text = "$completedFields of 3 product fields completed",
                    style = MaterialTheme.typography.bodySmall
                )

                // Firestore product
                val productToSave = FirestoreProduct(

                    barcode = barcodeInput.trim()
                        .takeIf { it.isNotBlank() },

                    productName = productNameInput.trim(),

                    brand = brandInput.trim()
                        .takeIf { it.isNotBlank() },

                    description = descriptionInput.trim()
                        .takeIf { it.isNotBlank() },

                    ingredients = IngredientLabelData(
                        ingredientsText = ingredientsInput.trim(),

                        containsStatement = containsInput.trim()
                            .takeIf { it.isNotBlank() },

                        mayContainStatement = mayContainInput.trim()
                            .takeIf { it.isNotBlank() }
                    ),

                    nutrition = FirestoreNutritionData(
                        servingSize = servingSizeInput.trim()
                            .takeIf { it.isNotBlank() },

                        labelRows = nutrientRows
                    ),

                    allergens = (containsInput + "," + mayContainInput)
                        .split(",")
                        .map { it.trim() }
                        .filter { it.isNotBlank() }
                        .distinct(),

                    source = "NUTRILENS"
                )

                HorizontalDivider()

                // Save draft
                Button(
                    onClick = {
                        scanViewModel.saveProduct(
                            product = productToSave,
                            publish = false
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = productNameInput.isNotBlank() && !scanLoading
                ) {

                    Icon(
                        Icons.Default.Save,
                        contentDescription = null
                    )

                    Spacer(Modifier.width(8.dp))

                    Text("Save as Draft")
                }

                // Publish
                Button(
                    onClick = {
                        scanViewModel.saveProduct(
                            product = productToSave,
                            publish = true
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = productNameInput.isNotBlank() && !scanLoading
                ) {

                    Icon(
                        Icons.Default.CloudUpload,
                        contentDescription = null
                    )

                    Spacer(Modifier.width(8.dp))

                    Text("Publish Product")
                }

                if (scanLoading) {

                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                scanSuccess?.let { message ->

                    Text(
                        text = message,
                        color = Color(0xFF2E7D32)
                    )
                }

                scanError?.let { message ->

                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                OutlinedButton(
                    onClick = {
                        showProductStudio = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Close")
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // Add custom nutrient dialog
    if (showAddNutrientDialog) {

        AlertDialog(
            onDismissRequest = {
                showAddNutrientDialog = false
            },
            title = {
                Text("Add Custom Nutrient")
            },
            text = {

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    OutlinedTextField(
                        value = newNutrientName,
                        onValueChange = { newNutrientName = it },
                        label = { Text("Nutrient Name") },
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = newNutrientValue,
                        onValueChange = { newNutrientValue = it },
                        label = { Text("Per 100g Value") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        if (newNutrientName.isNotBlank()) {

                            nutrientRows = nutrientRows + NutritionLabelData(
                                nutrient = newNutrientName.trim(),
                                per100g = newNutrientValue.trim()
                                    .takeIf { it.isNotBlank() }
                            )

                            showAddNutrientDialog = false
                        }
                    },
                    enabled = newNutrientName.isNotBlank()
                ) {
                    Text("Add Nutrient")
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        showAddNutrientDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
