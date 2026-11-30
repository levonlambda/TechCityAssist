package com.techcity.techcityassist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest

private val ACCENT = Color(0xFF2196F3)
private val MUTED = Color(0xFF666666)

/**
 * Two-field picker opened by an extended long press on a card
 * (spec: compare-with-phased-out-phones).
 *
 * Field one: Brand (starts empty; only brands with at least one phased-out
 * model of [deviceType]). Field two: that brand's phased-out models.
 * Tapping a model calls [onModelSelected] immediately.
 */
@Composable
fun PhasedOutComparisonDialog(
    heldPhone: Phone,
    deviceType: String,
    availableModelKeys: Set<String>,
    imageLoader: ImageLoader,
    onDismiss: () -> Unit,
    onModelSelected: (PhasedOutModel) -> Unit
) {
    var allModels by remember { mutableStateOf<List<PhasedOutModel>?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var reloadKey by remember { mutableIntStateOf(0) }
    var selectedBrand by remember { mutableStateOf("") }
    var brandMenuExpanded by remember { mutableStateOf(false) }
    var modelFilter by remember { mutableStateOf("") }
    var images by remember { mutableStateOf<Map<String, PhoneImages>>(emptyMap()) }

    LaunchedEffect(reloadKey) {
        isLoading = true
        errorMessage = null
        try {
            allModels = PhasedOutRepository.loadAllSpecModels()
        } catch (e: Exception) {
            errorMessage = "Could not load discontinued models. Check the connection and try again."
        }
        isLoading = false
    }

    val phasedOut = remember(allModels, deviceType, availableModelKeys) {
        allModels?.let { PhasedOutRepository.phasedOutFor(it, deviceType, availableModelKeys) }
            ?: emptyList()
    }
    val brands = remember(phasedOut) {
        phasedOut.map { it.phone.manufacturer }
            .distinctBy { it.lowercase() }
            .sortedBy { it.lowercase() }
    }
    val modelsForBrand = remember(phasedOut, selectedBrand) {
        if (selectedBrand.isEmpty()) emptyList()
        else phasedOut
            .filter { it.phone.manufacturer.equals(selectedBrand, ignoreCase = true) }
            .sortedBy { it.phone.model.lowercase() }
    }
    // Optional free-text filter on the model name (matches raw and display names).
    val filteredModels = remember(modelsForBrand, modelFilter) {
        val query = modelFilter.trim()
        if (query.isEmpty()) modelsForBrand
        else modelsForBrand.filter {
            it.phone.model.contains(query, ignoreCase = true) ||
                formatModelName(it.phone.model).contains(query, ignoreCase = true)
        }
    }

    // Thumbnails for the chosen brand, fetched once per doc.
    LaunchedEffect(modelsForBrand) {
        val missing = modelsForBrand
            .map { it.phone.phoneDocId }
            .filter { it.isNotEmpty() && it !in images }
        if (missing.isNotEmpty()) {
            images = images + PhasedOutRepository.imagesFor(missing)
        }
    }

    val typeLabel = when (deviceType.lowercase()) {
        "tablet" -> "tablets"
        "laptop" -> "laptops"
        else -> "phones"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Compare with a discontinued model",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Comparing against: ${getPhoneDisplayName(heldPhone)}",
                    fontSize = 14.sp,
                    color = MUTED
                )
                Spacer(modifier = Modifier.height(16.dp))

                when {
                    isLoading -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp,
                                color = ACCENT
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Loading discontinued models...", fontSize = 14.sp, color = MUTED)
                        }
                    }

                    errorMessage != null -> {
                        Text(text = errorMessage!!, fontSize = 14.sp, color = Color(0xFFB00020))
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(onClick = { reloadKey++ }) {
                            Text("Retry", color = ACCENT)
                        }
                    }

                    brands.isEmpty() -> {
                        Text(
                            text = "There are no discontinued $typeLabel to compare with. Every model on file still has stock.",
                            fontSize = 14.sp,
                            color = MUTED
                        )
                    }

                    else -> {
                        // Field 1: Brand
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = selectedBrand,
                                onValueChange = {},
                                readOnly = true,
                                singleLine = true,
                                label = { Text("Brand") },
                                placeholder = { Text("Select a brand") },
                                trailingIcon = {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            // Transparent overlay so the whole field opens the menu.
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { brandMenuExpanded = true }
                            )
                            DropdownMenu(
                                expanded = brandMenuExpanded,
                                onDismissRequest = { brandMenuExpanded = false }
                            ) {
                                brands.forEach { brand ->
                                    DropdownMenuItem(
                                        text = { Text(brand) },
                                        onClick = {
                                            selectedBrand = brand
                                            brandMenuExpanded = false
                                            modelFilter = ""
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Optional filter: narrows the model list by typed text.
                        OutlinedTextField(
                            value = modelFilter,
                            onValueChange = { modelFilter = it },
                            enabled = selectedBrand.isNotEmpty(),
                            singleLine = true,
                            label = { Text("Filter models") },
                            placeholder = { Text("Type part of a model name") },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = null)
                            },
                            trailingIcon = {
                                if (modelFilter.isNotEmpty()) {
                                    IconButton(onClick = { modelFilter = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear filter")
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Field 2: Model
                        Text(text = "Model", fontSize = 12.sp, color = MUTED)
                        Spacer(modifier = Modifier.height(4.dp))

                        if (selectedBrand.isEmpty()) {
                            Text(
                                text = "Choose a brand to see its discontinued models.",
                                fontSize = 13.sp,
                                color = Color(0xFF999999),
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        } else if (filteredModels.isEmpty()) {
                            Text(
                                text = "No $selectedBrand models match \"${modelFilter.trim()}\".",
                                fontSize = 13.sp,
                                color = Color(0xFF999999),
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 320.dp)
                            ) {
                                items(filteredModels, key = { it.phone.phoneDocId }) { model ->
                                    PhasedOutModelRow(
                                        model = model,
                                        phoneImages = images[model.phone.phoneDocId],
                                        imageLoader = imageLoader,
                                        onClick = { onModelSelected(model) }
                                    )
                                    HorizontalDivider(color = Color(0xFFEEEEEE))
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MUTED)
            }
        }
    )
}

@Composable
private fun PhasedOutModelRow(
    model: PhasedOutModel,
    phoneImages: PhoneImages?,
    imageLoader: ImageLoader,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val thumbnailUrl = remember(model, phoneImages) {
        val colorName = model.phone.colors.firstOrNull()
            ?: phoneImages?.getAvailableColors()?.firstOrNull()
        val images = colorName?.let { phoneImages?.getImagesForColor(it) }
        images?.lowRes?.ifEmpty { images.highRes }?.ifEmpty { null }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFF2F2F2)),
            contentAlignment = Alignment.Center
        ) {
            if (thumbnailUrl != null) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(thumbnailUrl)
                        .memoryCachePolicy(CachePolicy.ENABLED)
                        .diskCachePolicy(CachePolicy.ENABLED)
                        .build(),
                    imageLoader = imageLoader,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(44.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.PhoneAndroid,
                    contentDescription = null,
                    tint = Color(0xFFBDBDBD),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = formatModelName(model.phone.model),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1A1A1A)
            )
            val detail = buildList {
                if (model.storageOptions.isNotEmpty()) add(model.storageOptions.joinToString(" / ") + " GB")
                if (model.phone.colors.isNotEmpty()) add("${model.phone.colors.size} colours")
            }.joinToString("  ·  ")
            if (detail.isNotEmpty()) {
                Text(text = detail, fontSize = 12.sp, color = MUTED)
            }
        }
    }
}
