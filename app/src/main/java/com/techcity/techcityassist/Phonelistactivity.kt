package com.techcity.techcityassist

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.ui.layout.SubcomposeLayout
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import coil.decode.SvgDecoder
import coil.ImageLoader
import coil.imageLoader
import coil.memory.MemoryCache
import coil.request.CachePolicy
import coil.request.ImageRequest
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.graphics.ColorFilter
import android.os.Bundle
import android.util.Log
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.heightIn
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.techcity.techcityassist.ui.theme.TechCityAssistTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit

// ============================================
// TEST MODE - Set to false for production
// ============================================
const val TEST_MODE = false
const val TEST_PHONE_DOC_ID = "ia2JilFWjlB2su72xY56"

// Add multiple inventory doc IDs here
val TEST_INVENTORY_DOC_IDS = listOf(
    "2S2C1bGKckqBMXBYjoUN",
    "4eKU2rU8ntAa71yDmSyM",
    "AsrLbThr0AV25TcjM5fx",
    "B2g3xu38zg29r54WMKgD",
    "Q6SnPYasmNBr9hUYwJ0u",
    "SxZUY7nnWm2Kn1xG0Fo5",
    "el3mzxh08kJoYm6i4p21",
    "p02OUgpbgn7reLdrSVRK",
    "sefplzk0hP8mcCO2Jj7U",
    "za5Je0wc5rjGNaTJqTFc"
    // Add more IDs as needed
)
// ============================================

// CHANGE #1: Cache for AutoSizeText computed font sizes - avoids repeated layout passes
private val autoSizeTextCache = mutableMapOf<String, TextUnit>()

// OPTIMIZATION #10: Pre-allocated elevation values - avoids creating new Dp objects on every recomposition
private val CARD_ELEVATION_ODD = 1.dp
private val CARD_ELEVATION_EVEN = 8.dp

// Comparison card background color
private val COMPARISON_MARKED_COLOR = Color(0xFFE3F2FD)  // Light blue tint for marked cards
private val COMPARISON_BORDER_COLOR = Color(0xFF2196F3)  // Blue border for marked cards

// List of manufacturers for filter buttons
val MANUFACTURER_FILTERS = listOf(
    "All",
    "Apple",
    "Samsung",
    "Infinix",
    "Tecno",
    "Xiaomi",
    "Poco",
    "Honor",
    "Vivo",
    "Villaon",
    "Itel",
    "Oppo",
    "Realme"
)

// Priority order for manufacturers. Drives both the home screen brand grid
// and the filter chip row; brands not listed follow alphabetically.
// The three yellow logos (Poco, Villaon, Realme) are spaced so that no two
// are side by side or stacked in the home screen's two-column grid.
val MANUFACTURER_PRIORITY = listOf(
    "Apple",
    "Samsung",
    "Infinix",
    "Tecno",
    "Xiaomi",
    "Poco",
    "Honor",
    "Vivo",
    "Villaon",
    "Itel",
    "Oppo",
    "Realme"
)

class PhoneListActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Get device type from intent
        val deviceType = intent.getStringExtra("DEVICE_TYPE") ?: "phone"

        // Optional brand pre-selection from the home screen's brand buttons
        val initialBrand = intent.getStringExtra("SELECTED_BRAND")

        setContent {
            TechCityAssistTheme {
                MainScreen(
                    deviceType = deviceType,
                    initialBrand = initialBrand,
                    onBackPress = { finish() }
                )
            }
        }
    }
}

// Data class for filter state
data class DisplayFilters(
    val showPhonesBrandNew: Boolean = true,
    val showPhonesRefurbished: Boolean = false,
    val showTablets: Boolean = false,
    val showLaptops: Boolean = false,
    // Price filter - separate enable flags for min and max
    val enableMinPrice: Boolean = false,
    val enableMaxPrice: Boolean = false,
    val minPrice: Double? = null,
    val maxPrice: Double? = null
)

// OPTIMIZATION #8: Pre-computed layout values hoisted from PhoneCard
// These values depend only on screen width, which doesn't change during scroll.
// Computing once in parent and passing down eliminates redundant calculations per card.
data class CardLayoutConfig(
    val useVerticalSpecLayout: Boolean,
    val cardHeight: Dp,
    val specRowStartPadding: Dp,
    val startPadding: Dp,
    val estimatedContentWidth: Dp,
    val ramStorageFontSize: TextUnit,
    val priceFontSize: TextUnit,
    val chipPaddingH: Dp,
    val chipPaddingV: Dp,
    val storagePriceSpacing: Dp,
    val ramStorageWeight: Float,
    val priceWeight: Float,

    // MEDIUM tier only (wide but short tablets, see Screensizeclass.kt):
    // and SMALL tier (9" or less): the card image fills this fraction of its
    // slot height (~15% smaller) so its edges stay inside the 140dp column. Other tiers
    // keep 1f, i.e. the original fillMaxHeight().
    val imageHeightFraction: Float = 1f,

    // Compact Mode (spec: compact-mode-phone-list): hide the card's image
    // column (pager, colour name, colour dots) so the specs get the full width.
    val hideImageColumn: Boolean = false
)

/**
 * Sort manufacturers with priority ordering
 * Priority manufacturers come first in the specified order,
 * followed by other manufacturers sorted alphabetically
 */
fun sortManufacturersWithPriority(manufacturers: List<String>): List<String> {
    val prioritySet = MANUFACTURER_PRIORITY.map { it.lowercase() }.toSet()

    // Separate priority and non-priority manufacturers
    val priorityManufacturers = mutableListOf<String>()
    val otherManufacturers = mutableListOf<String>()

    manufacturers.forEach { manufacturer ->
        if (prioritySet.contains(manufacturer.lowercase())) {
            priorityManufacturers.add(manufacturer)
        } else {
            otherManufacturers.add(manufacturer)
        }
    }

    // Sort priority manufacturers by their position in the priority list
    val sortedPriority = priorityManufacturers.sortedBy { manufacturer ->
        MANUFACTURER_PRIORITY.indexOfFirst { it.equals(manufacturer, ignoreCase = true) }
    }

    // Sort other manufacturers alphabetically
    val sortedOthers = otherManufacturers.sorted()

    return sortedPriority + sortedOthers
}

/**
 * Generate a formatted price list text for a specific manufacturer.
 * Used when long-pressing a manufacturer filter button to copy to clipboard.
 * Format A: Grouped by model with RAM/Storage and price per variant.
 */
fun generatePriceListText(
    manufacturer: String,
    deviceType: String,
    filters: DisplayFilters
): String {
    val phones = PhoneListHolder.allDevices
        .filter { it.deviceType.equals(deviceType, ignoreCase = true) }
        .filter { if (manufacturer != "All") it.manufacturer.equals(manufacturer, ignoreCase = true) else true }
        .filter { !it.manufacturer.equals("techcity", ignoreCase = true) }
        .filter { matchesPriceFilter(it, filters) }
        .filter {
            if (deviceType == "phone") {
                val isRefurbished = it.model.contains("refurbished", ignoreCase = true)
                if (isRefurbished) filters.showPhonesRefurbished else filters.showPhonesBrandNew
            } else true
        }

    if (phones.isEmpty()) return ""

    val typeLabel = when (deviceType.lowercase()) {
        "phone" -> "Phones"
        "tablet" -> "Tablets"
        "laptop" -> "Laptops"
        else -> "Devices"
    }

    val sb = StringBuilder()
    val header = when {
        manufacturer == "All" -> "All $typeLabel"
        manufacturer.equals("Apple", ignoreCase = true) && typeLabel == "Phones" -> "iPhone"
        else -> "$manufacturer $typeLabel"
    }
    sb.appendLine(header)

    // Group by manufacturer+model (case-insensitive), sort groups by lowest price
    val grouped = phones.groupBy { "${it.manufacturer.lowercase().trim()}|${it.model.lowercase().trim()}" }
        .map { (_, variants) -> variants.sortedBy { it.retailPrice } }
        .sortedBy { it.first().retailPrice }

    val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
        maximumFractionDigits = 0
    }

    grouped.forEach { variants ->
        sb.appendLine()
        val firstPhone = variants.first()
        val displayName = if (manufacturer == "All" && !firstPhone.manufacturer.equals("Apple", ignoreCase = true)) {
            "${firstPhone.manufacturer} ${formatModelName(firstPhone.model)}"
        } else {
            formatModelName(firstPhone.model)
        }
        sb.appendLine(displayName)
        variants.forEach { phone ->
            val ramClean = phone.ram.replace(Regex("(?i)\\s*gb\\s*"), "").trim()
            val storageText = phone.storage.trim()
            val priceFormatted = "\u20B1${formatter.format(phone.retailPrice)}"
            sb.appendLine("\u2022 $ramClean/$storageText \u2014 $priceFormatted")
        }
    }

    return sb.toString().trimEnd()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    deviceType: String = "phone",
    initialBrand: String? = null,
    onBackPress: () -> Unit = {}
) {
    val context = LocalContext.current
    var showMenu by remember { mutableStateOf(false) }

    // Filter state - persisted across recompositions
    var filters by remember { mutableStateOf(DisplayFilters()) }

    // Price filter input fields (as strings for text input)
    var minPriceInput by remember { mutableStateOf("") }
    var maxPriceInput by remember { mutableStateOf("") }

    // Manufacturer filter state (seeded from the home screen's brand selection;
    // validated against the loaded chip list in onManufacturersLoaded)
    var selectedManufacturer by remember { mutableStateOf(initialBrand ?: "All") }

    // Dynamic manufacturer list based on device type (will be populated from data)
    var manufacturerFilters by remember { mutableStateOf(listOf("All")) }

    // View mode: false = expanded (individual cards), true = merged (grouped cards)
    var useMergedView by remember { mutableStateOf(true) }

    // Compact Mode: hides the card image column. Persisted per device.
    var useCompactMode by remember { mutableStateOf(ViewModePrefs.isCompactMode(context)) }

    // Store location picker (opened from the kebab menu)
    var showLocationDialog by remember { mutableStateOf(false) }

    if (showLocationDialog) {
        // Refresh the list on open; persisted/cached values show instantly
        LaunchedEffect(Unit) {
            withContext(Dispatchers.IO) {
                LocationManager.loadLocations(context)
            }
        }
        AlertDialog(
            onDismissRequest = { showLocationDialog = false },
            containerColor = Color(0xFFFCF9F5),
            title = {
                Text("Select Location", color = Color(0xFF333333), fontWeight = FontWeight.Bold)
            },
            text = {
                val locations = LocationManager.locations
                val current = LocationManager.selectedLocation
                if (locations.isEmpty()) {
                    Text("No locations available", color = Color(0xFF555555))
                } else {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        locations.forEach { name ->
                            val isSelected = name.equals(current, ignoreCase = true)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val changed = !isSelected
                                        LocationManager.select(context, name)
                                        showLocationDialog = false
                                        val message = if (changed) {
                                            "Location changed to ${name.uppercase()}"
                                        } else {
                                            "Location is already ${name.uppercase()}"
                                        }
                                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = null,
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = Color.Black,
                                        unselectedColor = Color.Black
                                    )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(name, color = Color(0xFF333333))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLocationDialog = false }) {
                    Text("Close", color = Color(0xFF333333))
                }
            }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                navigationIcon = {
                    // Back to the home screen; sits before the "All" chip
                    IconButton(onClick = onBackPress) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF333333),
                            modifier = Modifier.size(30.dp)
                        )
                    }
                },
                title = {
                    // Horizontal scrollable row of manufacturer filter buttons
                    Row(
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .padding(end = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        manufacturerFilters.forEach { manufacturer ->
                            FilterChip(
                                selected = selectedManufacturer == manufacturer,
                                onClick = { selectedManufacturer = manufacturer },
                                label = {
                                    Text(
                                        text = manufacturer,
                                        fontSize = 13.sp,
                                        fontWeight = if (selectedManufacturer == manufacturer) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF666666),
                                    selectedLabelColor = Color.White,
                                    containerColor = Color.White,
                                    labelColor = Color(0xFF333333)
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    borderColor = Color(0xFFDDDDDD),
                                    selectedBorderColor = Color(0xFF666666),
                                    enabled = true,
                                    selected = selectedManufacturer == manufacturer
                                )
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFFCF9F5),
                    titleContentColor = Color(0xFF333333),
                    actionIconContentColor = Color(0xFF333333)
                ),
                actions = {
                    // Copy price list button
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .offset(x = 12.dp)
                            .clickable {
                                val priceListText = generatePriceListText(
                                    manufacturer = selectedManufacturer,
                                    deviceType = deviceType,
                                    filters = filters
                                )
                                val toastLabel = if (selectedManufacturer == "All") "All" else selectedManufacturer
                                if (priceListText.isNotEmpty()) {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = ClipData.newPlainText("price_list", priceListText)
                                    clipboard.setPrimaryClip(clip)
                                    Toast.makeText(context, "$toastLabel price list copied!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "No $toastLabel devices found", Toast.LENGTH_SHORT).show()
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy price list",
                            modifier = Modifier.size(18.dp),
                            tint = Color(0xFF333333)
                        )
                    }

                    // Kebab menu (three dots)
                    IconButton(onClick = { showMenu = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Menu"
                        )
                    }

                    // Dropdown menu
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        containerColor = Color(0xFFFCF9F5)
                    ) {
                        // Only show phone filters when viewing phones
                        if (deviceType == "phone") {
                            // Filter Header
                            Text(
                                text = "Display Filters",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF555555),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )

                            // Phones (Brand New) checkbox
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = filters.showPhonesBrandNew,
                                            onCheckedChange = null,  // Let DropdownMenuItem handle clicks
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = Color(0xFFFCF9F5),
                                                checkmarkColor = Color.Black,
                                                uncheckedColor = Color.Black
                                            )
                                        )
                                        Text("Phones (Brand New)", color = Color.Black)
                                    }
                                },
                                onClick = {
                                    filters = filters.copy(showPhonesBrandNew = !filters.showPhonesBrandNew)
                                }
                            )

                            // Phones (Refurbished) checkbox
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = filters.showPhonesRefurbished,
                                            onCheckedChange = null,
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = Color(0xFFFCF9F5),
                                                checkmarkColor = Color.Black,
                                                uncheckedColor = Color.Black
                                            )
                                        )
                                        Text("Phones (Refurbished)", color = Color.Black)
                                    }
                                },
                                onClick = {
                                    filters = filters.copy(showPhonesRefurbished = !filters.showPhonesRefurbished)
                                }
                            )

                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        }

                        // Price Filter Section - visible for all device types
                        Text(
                            text = "Price Filter",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF555555),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )

                        // Min Price input with checkbox
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = filters.enableMinPrice,
                                onCheckedChange = { checked ->
                                    filters = filters.copy(
                                        enableMinPrice = checked,
                                        minPrice = if (checked) minPriceInput.toDoubleOrNull() else null
                                    )
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = Color(0xFFFCF9F5),
                                    checkmarkColor = Color.Black,
                                    uncheckedColor = Color.Black
                                )
                            )
                            OutlinedTextField(
                                value = minPriceInput,
                                onValueChange = { value ->
                                    // Only allow digits and decimal point
                                    val filtered = value.filter { it.isDigit() || it == '.' }
                                    minPriceInput = filtered
                                    if (filters.enableMinPrice) {
                                        filters = filters.copy(minPrice = filtered.toDoubleOrNull())
                                    }
                                },
                                label = { Text("Min Price", fontSize = 12.sp, color = Color.Black) },
                                placeholder = { Text("0", fontSize = 12.sp, color = Color.Black) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp),
                                singleLine = true,
                                enabled = filters.enableMinPrice,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, color = Color.Black),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedBorderColor = Color.Black,
                                    focusedBorderColor = Color.Black,
                                    disabledBorderColor = Color.Black
                                )
                            )
                        }

                        // Max Price input with checkbox
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = filters.enableMaxPrice,
                                onCheckedChange = { checked ->
                                    filters = filters.copy(
                                        enableMaxPrice = checked,
                                        maxPrice = if (checked) maxPriceInput.toDoubleOrNull() else null
                                    )
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = Color(0xFFFCF9F5),
                                    checkmarkColor = Color.Black,
                                    uncheckedColor = Color.Black
                                )
                            )
                            OutlinedTextField(
                                value = maxPriceInput,
                                onValueChange = { value ->
                                    // Only allow digits and decimal point
                                    val filtered = value.filter { it.isDigit() || it == '.' }
                                    maxPriceInput = filtered
                                    if (filters.enableMaxPrice) {
                                        filters = filters.copy(maxPrice = filtered.toDoubleOrNull())
                                    }
                                },
                                label = { Text("Max Price", fontSize = 12.sp, color = Color.Black) },
                                placeholder = { Text("999999", fontSize = 12.sp, color = Color.Black) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp),
                                singleLine = true,
                                enabled = filters.enableMaxPrice,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, color = Color.Black),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedBorderColor = Color.Black,
                                    focusedBorderColor = Color.Black,
                                    disabledBorderColor = Color.Black
                                )
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                        // Store location the app is set to (all device types)
                        Text(
                            text = "Location",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF555555),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                        DropdownMenuItem(
                            text = { Text(LocationManager.displayLabel(), color = Color.Black) },
                            onClick = {
                                showMenu = false
                                showLocationDialog = true
                            }
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                        DropdownMenuItem(
                            text = { Text("Image Management", color = Color(0xFF555555)) },
                            onClick = {
                                showMenu = false
                                val intent = Intent(context, ImageManagementActivity::class.java)
                                context.startActivity(intent)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Clear Image Cache (${ImageCacheManager.getCacheSizeFormatted(context)})", color = Color(0xFF555555)) },
                            onClick = {
                                showMenu = false
                                ImageCacheManager.clearCache(context)
                            }
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                        // View Mode Section
                        Text(
                            text = "View Mode",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF555555),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )

                        // Toggle between Expanded and Merged view
                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = useMergedView,
                                        onCheckedChange = null,
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = Color(0xFFFCF9F5),
                                            checkmarkColor = Color.Black,
                                            uncheckedColor = Color.Black
                                        )
                                    )
                                    Text("Merge Variants", color = Color.Black)
                                }
                            },
                            onClick = {
                                useMergedView = !useMergedView
                            }
                        )

                        // Compact Mode: hide card images so specs fit on phones
                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = useCompactMode,
                                        onCheckedChange = null,
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = Color(0xFFFCF9F5),
                                            checkmarkColor = Color.Black,
                                            uncheckedColor = Color.Black
                                        )
                                    )
                                    Text("Compact Mode", color = Color.Black)
                                }
                            },
                            onClick = {
                                useCompactMode = !useCompactMode
                                ViewModePrefs.setCompactMode(context, useCompactMode)
                            }
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                        // Sign out: clears cached data and returns to the login
                        // screen. Lives here, inside the menu, so it cannot be
                        // tapped by accident next to SYNC on the home screen.
                        DropdownMenuItem(
                            text = { Text("Sign out", color = Color(0xFF555555)) },
                            onClick = {
                                showMenu = false
                                Authmanager.forceSignOut(context, accessRemoved = false)
                            }
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        PhoneListScreen(
            modifier = Modifier.padding(innerPadding),
            filters = filters,
            selectedManufacturer = selectedManufacturer,
            deviceType = deviceType,
            onManufacturersLoaded = { manufacturers ->
                // Sort with priority ordering, then prepend "All"
                manufacturerFilters = listOf("All") + sortManufacturersWithPriority(manufacturers)
                // A pre-selected brand must match a chip exactly for highlighting
                // (chips compare with ==): normalize its casing to the loaded
                // list, or fall back to "All" if it no longer exists. The callback
                // first fires with an empty list before the data loads — skip it,
                // or the pre-selection would be wiped before it can match.
                if (manufacturers.isNotEmpty() && selectedManufacturer !in manufacturerFilters) {
                    selectedManufacturer = manufacturerFilters.firstOrNull {
                        it.equals(selectedManufacturer, ignoreCase = true)
                    } ?: "All"
                }
            },
            useMergedView = useMergedView,
            useCompactMode = useCompactMode
        )
    }
}

data class DeviceSpecs(
    val docId: String = "",
    val chipset: String = "",
    val frontCamera: String = "",
    val rearCamera: String = "",
    val battery: Int = 0,
    val os: String = "",
    val network: String = "",
    val display: String = "",
    val displaySize: String = "",
    val resolution: String = "",
    val refreshRate: Int = 0,
    val wiredCharging: Int = 0,
    val deviceType: String = "",
    val gpu: String = "",
    val cpu: String = ""
)

// ColorImageData is now defined in PhoneListHolder.kt

/**
 * Check if a phone should be displayed based on current filters
 */
fun shouldDisplayPhone(phone: Phone, filters: DisplayFilters): Boolean {
    val isRefurbished = phone.model.contains("refurbished", ignoreCase = true)
    val deviceType = phone.deviceType.lowercase().trim()

    return when {
        // If deviceType is empty/unknown, show based on all relevant filters
        deviceType.isEmpty() -> {
            // Show if any filter is enabled (don't hide items with unknown type)
            filters.showPhonesBrandNew || filters.showPhonesRefurbished ||
                    filters.showTablets || filters.showLaptops
        }
        // Check for Phones
        deviceType == "phone" -> {
            if (isRefurbished) {
                filters.showPhonesRefurbished
            } else {
                filters.showPhonesBrandNew
            }
        }
        // Check for Tablets
        deviceType == "tablet" -> filters.showTablets
        // Check for Laptops
        deviceType == "laptop" -> filters.showLaptops
        // Default: show if it's not explicitly filtered out
        else -> true
    }
}

/**
 * Check if a phone matches the selected manufacturer filter
 */
fun matchesManufacturerFilter(phone: Phone, selectedManufacturer: String): Boolean {
    if (selectedManufacturer == "All") return true
    return phone.manufacturer.equals(selectedManufacturer, ignoreCase = true)
}

/**
 * Check if a phone matches the price filter
 */
fun matchesPriceFilter(phone: Phone, filters: DisplayFilters): Boolean {
    // Check min price only if enabled
    val minOk = if (filters.enableMinPrice && filters.minPrice != null) {
        phone.retailPrice >= filters.minPrice
    } else {
        true
    }

    // Check max price only if enabled
    val maxOk = if (filters.enableMaxPrice && filters.maxPrice != null) {
        phone.retailPrice <= filters.maxPrice
    } else {
        true
    }

    return minOk && maxOk
}

/**
 * Navigate to Phone Detail Activity
 */
fun navigateToPhoneDetail(context: android.content.Context, phone: Phone, phoneIndex: Int = 0, selectedColor: String = "") {
    val intent = Intent(context, PhoneDetailActivity::class.java).apply {
        putExtra(PhoneDetailActivity.EXTRA_PHONE_INDEX, phoneIndex)
        putExtra(PhoneDetailActivity.EXTRA_PHONE_DOC_ID, phone.phoneDocId)
        putExtra(PhoneDetailActivity.EXTRA_MANUFACTURER, phone.manufacturer)
        putExtra(PhoneDetailActivity.EXTRA_MODEL, phone.model)
        putExtra(PhoneDetailActivity.EXTRA_RAM, phone.ram)
        putExtra(PhoneDetailActivity.EXTRA_STORAGE, phone.storage)
        putExtra(PhoneDetailActivity.EXTRA_RETAIL_PRICE, phone.retailPrice)
        putStringArrayListExtra(PhoneDetailActivity.EXTRA_COLORS, ArrayList(phone.colors))
        putExtra(PhoneDetailActivity.EXTRA_STOCK_COUNT, phone.stockCount)
        putExtra(PhoneDetailActivity.EXTRA_CHIPSET, phone.chipset)
        putExtra(PhoneDetailActivity.EXTRA_FRONT_CAMERA, phone.frontCamera)
        putExtra(PhoneDetailActivity.EXTRA_REAR_CAMERA, phone.rearCamera)
        putExtra(PhoneDetailActivity.EXTRA_BATTERY, phone.batteryCapacity)
        putExtra(PhoneDetailActivity.EXTRA_DISPLAY_TYPE, phone.displayType)
        putExtra(PhoneDetailActivity.EXTRA_DISPLAY_SIZE, phone.displaySize)
        putExtra(PhoneDetailActivity.EXTRA_OS, phone.os)
        putExtra(PhoneDetailActivity.EXTRA_NETWORK, phone.network)
        putExtra(PhoneDetailActivity.EXTRA_RESOLUTION, phone.resolution)
        putExtra(PhoneDetailActivity.EXTRA_REFRESH_RATE, phone.refreshRate)
        putExtra(PhoneDetailActivity.EXTRA_WIRED_CHARGING, phone.wiredCharging)
        putExtra(PhoneDetailActivity.EXTRA_DEVICE_TYPE, phone.deviceType)
        putExtra(PhoneDetailActivity.EXTRA_SELECTED_COLOR, selectedColor)
    }
    context.startActivity(intent)
}

/**
 * Helper function to get a display name for a phone (used in comparison dialog)
 */
fun getPhoneDisplayName(phone: Phone): String {
    return if (phone.manufacturer.equals("Apple", ignoreCase = true)) {
        formatModelName(phone.model)
    } else {
        "${phone.manufacturer} ${formatModelName(phone.model)}"
    }
}

/**
 * Builds the intent for PhoneComparisonActivity. Shared by the two-card
 * comparison dialog and the discontinued-model picker so both entry points
 * hand over identical data.
 */
fun buildComparisonIntent(
    context: Context,
    phone1: Phone,
    phone2: Phone,
    phone1Discontinued: Boolean = false,
    phone2Discontinued: Boolean = false
): Intent {
    return Intent(context, PhoneComparisonActivity::class.java).apply {
        // Phone 1 data
        putExtra(PhoneComparisonActivity.EXTRA_PHONE1_DOC_ID, phone1.phoneDocId)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE1_MANUFACTURER, phone1.manufacturer)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE1_MODEL, phone1.model)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE1_RAM, phone1.ram)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE1_STORAGE, phone1.storage)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE1_RETAIL_PRICE, phone1.retailPrice)
        putStringArrayListExtra(PhoneComparisonActivity.EXTRA_PHONE1_COLORS, ArrayList(phone1.colors))
        putExtra(PhoneComparisonActivity.EXTRA_PHONE1_CHIPSET, phone1.chipset)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE1_FRONT_CAMERA, phone1.frontCamera)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE1_REAR_CAMERA, phone1.rearCamera)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE1_BATTERY, phone1.batteryCapacity)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE1_DISPLAY_SIZE, phone1.displaySize)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE1_OS, phone1.os)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE1_NETWORK, phone1.network)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE1_RESOLUTION, phone1.resolution)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE1_REFRESH_RATE, phone1.refreshRate)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE1_WIRED_CHARGING, phone1.wiredCharging)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE1_DISCONTINUED, phone1Discontinued)

        // Phone 2 data
        putExtra(PhoneComparisonActivity.EXTRA_PHONE2_DOC_ID, phone2.phoneDocId)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE2_MANUFACTURER, phone2.manufacturer)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE2_MODEL, phone2.model)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE2_RAM, phone2.ram)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE2_STORAGE, phone2.storage)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE2_RETAIL_PRICE, phone2.retailPrice)
        putStringArrayListExtra(PhoneComparisonActivity.EXTRA_PHONE2_COLORS, ArrayList(phone2.colors))
        putExtra(PhoneComparisonActivity.EXTRA_PHONE2_CHIPSET, phone2.chipset)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE2_FRONT_CAMERA, phone2.frontCamera)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE2_REAR_CAMERA, phone2.rearCamera)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE2_BATTERY, phone2.batteryCapacity)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE2_DISPLAY_SIZE, phone2.displaySize)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE2_OS, phone2.os)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE2_NETWORK, phone2.network)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE2_RESOLUTION, phone2.resolution)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE2_REFRESH_RATE, phone2.refreshRate)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE2_WIRED_CHARGING, phone2.wiredCharging)
        putExtra(PhoneComparisonActivity.EXTRA_PHONE2_DISCONTINUED, phone2Discontinued)
    }
}

@Composable
fun PhoneListScreen(
    modifier: Modifier = Modifier,
    filters: DisplayFilters = DisplayFilters(),
    selectedManufacturer: String = "All",
    deviceType: String = "phone",
    onManufacturersLoaded: (List<String>) -> Unit = {},
    useMergedView: Boolean = false,
    useCompactMode: Boolean = false
) {
    val context = LocalContext.current
    var phones by remember { mutableStateOf<List<Phone>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // Track if we used cached data
    var usedCache by remember { mutableStateOf(false) }

    // State for showing doc IDs dialog (on long press)
    var selectedPhoneForDocIds by remember { mutableStateOf<Phone?>(null) }

    // State for comparison feature
    var markedPhoneForComparison by remember { mutableStateOf<Phone?>(null) }
    var phoneToCompareWith by remember { mutableStateOf<Phone?>(null) }
    var showComparisonDialog by remember { mutableStateOf(false) }

    // Track merged groups for variant selection in comparison dialog
    var markedMergedGroup by remember { mutableStateOf<MergedPhoneGroup?>(null) }
    var compareWithMergedGroup by remember { mutableStateOf<MergedPhoneGroup?>(null) }

    // Held card for the discontinued-model picker (extended long press).
    var phasedOutDialogPhone by remember { mutableStateOf<Phone?>(null) }
    val openPhasedOutDialog: (Phone) -> Unit = { phone ->
        // The extended hold always wins: drop any ordinary comparison in progress.
        markedPhoneForComparison = null
        markedMergedGroup = null
        phoneToCompareWith = null
        compareWithMergedGroup = null
        showComparisonDialog = false
        phasedOutDialogPhone = phone
    }

    // Store phone images for all phones (phoneDocId -> PhoneImages)
    var phoneImagesMap by remember { mutableStateOf<Map<String, PhoneImages>>(emptyMap()) }

    // Create optimized ImageLoader with larger cache
    val imageLoader = remember {
        context.imageLoader.newBuilder()
            .memoryCachePolicy(coil.request.CachePolicy.ENABLED)
            .diskCachePolicy(coil.request.CachePolicy.ENABLED)
            .crossfade(false) // Disable crossfade for smoother scrolling
            .build()
    }

    // Preload all images in background after data is loaded
    LaunchedEffect(phones, phoneImagesMap) {
        if (phones.isNotEmpty() && phoneImagesMap.isNotEmpty()) {
            phones.forEach { phone ->
                val phoneImages = phoneImagesMap[phone.phoneDocId]
                phone.colors.forEach { colorName ->
                    val images = phoneImages?.getImagesForColor(colorName)
                    val remoteUrl = images?.lowRes?.ifEmpty { images.highRes }

                    if (!remoteUrl.isNullOrEmpty()) {
                        val isHighRes = images?.lowRes.isNullOrEmpty() == true
                        // Check if already cached
                        if (!ImageCacheManager.isImageCached(context, phone.phoneDocId, colorName, isHighRes)) {
                            ImageCacheManager.downloadAndCacheImage(
                                context = context,
                                imageUrl = remoteUrl,
                                phoneDocId = phone.phoneDocId,
                                colorName = colorName,
                                isHighRes = isHighRes
                            )
                        }
                    }
                }
            }
        }
    }

    // Apply filters to the phone list and sort:
    // 1. Filter by device type first
    // 2. Exclude TechCity manufacturer
    // 3. Group by model (manufacturer + model name)
    // 4. Sort variants within each model by price (lowest to highest)
    // 5. Sort model groups by their lowest price

    // First filter by device type to get the base list - memoized
    val deviceTypeFiltered = remember(phones, deviceType) {
        phones.filter { phone ->
            phone.deviceType.equals(deviceType, ignoreCase = true)
        }
    }

    // Extract unique manufacturers for this device type and notify parent
    LaunchedEffect(deviceTypeFiltered) {
        val manufacturers = deviceTypeFiltered
            .map { it.manufacturer }
            .filter { !it.equals("techcity", ignoreCase = true) }
            .distinct()
            .sorted()
        onManufacturersLoaded(manufacturers)
    }

    // Memoized filtering - only recalculates when inputs change
    val filteredPhones = remember(deviceTypeFiltered, selectedManufacturer, filters, deviceType) {
        deviceTypeFiltered
            .filter { phone ->
                // Exclude TechCity manufacturer
                !phone.manufacturer.equals("techcity", ignoreCase = true) &&
                        matchesManufacturerFilter(phone, selectedManufacturer) &&
                        // Apply price filter
                        matchesPriceFilter(phone, filters) &&
                        // Apply brand new/refurbished filter only for phones
                        (deviceType != "phone" || run {
                            val isRefurbished = phone.model.contains("refurbished", ignoreCase = true)
                            if (isRefurbished) filters.showPhonesRefurbished else filters.showPhonesBrandNew
                        })
            }
            .sortedBy { it.retailPrice }  // Sort purely by price
    }

    // Create merged phone groups when in merged view mode
    val mergedPhoneGroups = remember(filteredPhones, phoneImagesMap, useMergedView) {
        if (useMergedView) {
            groupPhonesForMergedView(filteredPhones, phoneImagesMap)
        } else {
            emptyList()
        }
    }

    // Update PhoneListHolder whenever filteredPhones or phoneImagesMap changes
    LaunchedEffect(filteredPhones, phoneImagesMap) {
        PhoneListHolder.filteredPhones = filteredPhones
        PhoneListHolder.phoneImagesMap = phoneImagesMap
    }

    // Revalidate comparison selections when the live listener updates the
    // list: drop a marked/compared phone that sold out, refresh stale data.
    LaunchedEffect(phones, mergedPhoneGroups) {
        fun refreshOf(selection: Phone): Phone? = phones.firstOrNull {
            it.manufacturer == selection.manufacturer &&
                    it.model == selection.model &&
                    it.ram == selection.ram &&
                    it.storage == selection.storage
        }

        markedPhoneForComparison?.let { marked ->
            val refreshed = refreshOf(marked)
            if (refreshed == null) {
                markedPhoneForComparison = null
                markedMergedGroup = null
            } else {
                if (refreshed != marked) markedPhoneForComparison = refreshed
                markedMergedGroup = markedMergedGroup?.let { old ->
                    mergedPhoneGroups.firstOrNull { group ->
                        group.phoneDocId == old.phoneDocId &&
                                group.variants.any { it.ram == marked.ram && it.storage == marked.storage }
                    } ?: old
                }
            }
        }
        phoneToCompareWith?.let { compare ->
            val refreshed = refreshOf(compare)
            if (refreshed == null) {
                phoneToCompareWith = null
                compareWithMergedGroup = null
                showComparisonDialog = false
            } else if (refreshed != compare) {
                phoneToCompareWith = refreshed
            }
        }
        phasedOutDialogPhone?.let { held ->
            val refreshed = refreshOf(held)
            if (refreshed == null) {
                // The held card sold out while the picker was open.
                phasedOutDialogPhone = null
                Toast.makeText(
                    context,
                    "${getPhoneDisplayName(held)} is no longer available",
                    Toast.LENGTH_SHORT
                ).show()
            } else if (refreshed != held) {
                phasedOutDialogPhone = refreshed
            }
        }
    }

    // ============================================
    // DATA LOADING - CHECK CACHE FIRST, THEN LISTEN LIVE
    // ============================================
    DisposableEffect(Unit) {
        var inventoryListener: ListenerRegistration? = null
        var disposed = false
        // Colors seen per phoneDocId in the previous snapshot; detects newly
        // arrived colors whose image may be missing from a cached images doc.
        var knownColorsByDoc = emptyMap<String, Set<String>>()

        val db = FirebaseFirestore.getInstance()
        val cacheHit = PhoneListHolder.isSynced && PhoneListHolder.allDevices.isNotEmpty()

        // CHECK IF WE HAVE CACHED DATA
        if (cacheHit) {
            Log.d("PhoneList", "Using cached data (${PhoneListHolder.allDevices.size} devices)")
            usedCache = true

            // Use cached data - instant! The live inventory listener below
            // still attaches and silently corrects anything sold or restocked
            // since the last sync.
            phones = PhoneListHolder.allDevices
            phoneImagesMap = PhoneListHolder.allPhoneImages
            isLoading = false
        } else {
            Log.d("PhoneList", "No cached data, fetching from Firebase...")
            usedCache = false
        }

        // Live listener: a sale flips an inventory doc's status to "Sold",
        // which drops it from this query and re-triggers the snapshot. Also
        // fires for restocks/new arrivals.
        fun attachInventoryListener(specsMap: Map<String, DeviceSpecs>) {
            if (disposed) return
            inventoryListener = db.collection("inventory")
                .whereIn("status", AVAILABLE_INVENTORY_STATUSES)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        // Access revoked (token expired after console delete):
                        // sign out and return to the login screen.
                        if (Authmanager.handleFirestoreError(context, error)) {
                            return@addSnapshotListener
                        }
                        // Keep the last known list on screen; Firestore
                        // resumes the listener when connectivity returns.
                        Log.e("Firestore", "Inventory listener error", error)
                        isLoading = false
                        return@addSnapshotListener
                    }
                    if (snapshot == null) return@addSnapshotListener

                    // Cache-served snapshots can be empty or partial (offline,
                    // cold local cache); only server snapshots may replace
                    // data already on screen. A non-empty cache snapshot is
                    // still used as first paint when there is nothing to show.
                    val fromCache = snapshot.metadata.isFromCache
                    if (fromCache && phones.isNotEmpty()) return@addSnapshotListener

                    val grouped = groupInventoryDocs(snapshot.documents, specsMap)
                    if (fromCache && grouped.isEmpty()) return@addSnapshotListener

                    phones = grouped
                    if (!fromCache) {
                        // Only server-confirmed data may replace the synced cache.
                        PhoneListHolder.updateDevices(grouped)
                    }

                    // Fetch images for new devices, and refetch an existing
                    // images doc when a model gains a color it doesn't cover.
                    val colorsByDoc = mutableMapOf<String, MutableSet<String>>()
                    grouped.forEach { p ->
                        if (p.phoneDocId.isNotEmpty()) {
                            colorsByDoc.getOrPut(p.phoneDocId) { mutableSetOf() }
                                .addAll(p.colors.map { it.lowercase() })
                        }
                    }
                    val idsToFetch = colorsByDoc.mapNotNull { (docId, colors) ->
                        val images = phoneImagesMap[docId]
                        val newColors = colors - (knownColorsByDoc[docId] ?: emptySet())
                        when {
                            images == null -> docId
                            newColors.any { images.getImagesForColor(it) == null } -> docId
                            else -> null
                        }
                    }
                    knownColorsByDoc = colorsByDoc

                    if (idsToFetch.isNotEmpty()) {
                        fetchAllPhoneImages(db, idsToFetch) { imagesMap ->
                            phoneImagesMap = phoneImagesMap + imagesMap
                            PhoneListHolder.addImages(imagesMap)
                            isLoading = false
                        }
                    } else {
                        isLoading = false
                    }
                }
        }

        if (TEST_MODE && !cacheHit) {
            db.collection("phones").document(TEST_PHONE_DOC_ID)
                .get()
                .addOnSuccessListener { phoneDoc ->
                    val specs = if (phoneDoc.exists()) {
                        DeviceSpecs(
                            docId = phoneDoc.id,
                            chipset = phoneDoc.getString("chipset") ?: "",
                            frontCamera = phoneDoc.getString("frontCamera") ?: "",
                            rearCamera = phoneDoc.getString("rearCamera") ?: "",
                            battery = phoneDoc.getLong("battery")?.toInt() ?: 0,
                            os = phoneDoc.getString("os") ?: "",
                            network = phoneDoc.getString("network") ?: "",
                            display = phoneDoc.getString("display") ?: "",
                            displaySize = phoneDoc.getString("displaySize") ?: "",
                            resolution = phoneDoc.getString("resolution") ?: "",
                            refreshRate = phoneDoc.getLong("resolution_extra")?.toInt() ?: 0,
                            wiredCharging = phoneDoc.getLong("wiredCharging")?.toInt() ?: 0,
                            deviceType = phoneDoc.getString("deviceType") ?: "",
                            gpu = phoneDoc.getString("gpu") ?: "",
                            cpu = phoneDoc.getString("cpu") ?: ""
                        )
                    } else {
                        DeviceSpecs()
                    }

                    val inventoryItems = mutableListOf<Map<String, Any>>()
                    var fetchedCount = 0

                    TEST_INVENTORY_DOC_IDS.forEach { docId ->
                        db.collection("inventory").document(docId)
                            .get()
                            .addOnSuccessListener { invDoc ->
                                fetchedCount++

                                if (invDoc.exists()) {
                                    inventoryItems.add(mapOf(
                                        "docId" to invDoc.id,
                                        "manufacturer" to (invDoc.getString("manufacturer") ?: ""),
                                        "model" to (invDoc.getString("model") ?: ""),
                                        "ram" to (invDoc.getString("ram") ?: ""),
                                        "storage" to (invDoc.getString("storage") ?: ""),
                                        "color" to (invDoc.getString("color") ?: ""),
                                        "retailPrice" to (invDoc.getDouble("retailPrice") ?: 0.0),
                                        "dealersPrice" to (invDoc.getDouble("dealersPrice") ?: 0.0)
                                    ))
                                }

                                if (fetchedCount == TEST_INVENTORY_DOC_IDS.size) {
                                    if (inventoryItems.isNotEmpty()) {
                                        val phoneList = inventoryItems
                                            .groupBy { "${it["ram"]}|${it["storage"]}" }
                                            .map { (_, variantItems) ->
                                                val firstItem = variantItems.first()
                                                val colors = variantItems
                                                    .map { it["color"] as String }
                                                    .distinct()
                                                    .filter { it.isNotEmpty() }

                                                Phone(
                                                    manufacturer = firstItem["manufacturer"] as String,
                                                    model = firstItem["model"] as String,
                                                    ram = firstItem["ram"] as String,
                                                    storage = firstItem["storage"] as String,
                                                    retailPrice = firstItem["retailPrice"] as Double,
                                                    colors = colors,
                                                    stockCount = variantItems.size,
                                                    chipset = specs.chipset,
                                                    frontCamera = specs.frontCamera,
                                                    rearCamera = specs.rearCamera,
                                                    batteryCapacity = specs.battery,
                                                    displayType = specs.display,
                                                    displaySize = specs.displaySize,
                                                    os = specs.os,
                                                    network = specs.network,
                                                    resolution = specs.resolution,
                                                    refreshRate = specs.refreshRate,
                                                    wiredCharging = specs.wiredCharging,
                                                    inventoryDocIds = variantItems.map { it["docId"] as String },
                                                    phoneDocId = specs.docId,
                                                    variants = emptyList(),
                                                    deviceType = specs.deviceType,
                                                    gpu = specs.gpu,
                                                    cpu = specs.cpu
                                                )
                                            }
                                            .sortedBy { it.retailPrice }

                                        phones = phoneList

                                        // Fetch phone_images for this phone
                                        fetchPhoneImages(db, specs.docId) { images ->
                                            if (images != null) {
                                                phoneImagesMap = mapOf(specs.docId to images)
                                            }
                                            isLoading = false
                                        }
                                    } else {
                                        isLoading = false
                                    }
                                }
                            }
                            .addOnFailureListener { e ->
                                fetchedCount++
                                Log.e("Firestore", "Error getting inventory doc: $docId", e)
                                if (fetchedCount == TEST_INVENTORY_DOC_IDS.size) {
                                    isLoading = false
                                }
                            }
                    }
                }
                .addOnFailureListener { e ->
                    Log.e("Firestore", "Error getting test phone", e)
                    isLoading = false
                }
        } else if (TEST_MODE) {
            // Warm cache + TEST_MODE: keep showing the cached data untouched
            // (matches the pre-listener early-return behavior).
        } else if (cacheHit) {
            // The cached Phone objects embed every spec field, so the specs
            // map can be rebuilt locally — no phones-collection read, and the
            // listener attaches immediately.
            attachInventoryListener(specsMapFromDevices(PhoneListHolder.allDevices))
        } else {
            db.collection("phones")
                .get()
                .addOnSuccessListener { phonesResult ->
                    if (disposed) return@addOnSuccessListener

                    val specsMap = phonesResult.documents.associate { doc ->
                        val key = "${doc.getString("manufacturer") ?: ""}|${doc.getString("model") ?: ""}"
                        key to DeviceSpecs(
                            docId = doc.id,
                            chipset = doc.getString("chipset") ?: "",
                            frontCamera = doc.getString("frontCamera") ?: "",
                            rearCamera = doc.getString("rearCamera") ?: "",
                            battery = doc.getLong("battery")?.toInt() ?: 0,
                            os = doc.getString("os") ?: "",
                            network = doc.getString("network") ?: "",
                            display = doc.getString("display") ?: "",
                            displaySize = doc.getString("displaySize") ?: "",
                            resolution = doc.getString("resolution") ?: "",
                            refreshRate = doc.getLong("resolution_extra")?.toInt() ?: 0,
                            wiredCharging = doc.getLong("wiredCharging")?.toInt() ?: 0,
                            deviceType = doc.getString("deviceType") ?: "",
                            gpu = doc.getString("gpu") ?: "",
                            cpu = doc.getString("cpu") ?: ""
                        )
                    }

                    attachInventoryListener(specsMap)
                }
                .addOnFailureListener { exception ->
                    Log.e("Firestore", "Error getting phones specs", exception)
                    isLoading = false
                }
        }

        onDispose {
            disposed = true
            inventoryListener?.remove()
            Log.d("PhoneList", "Inventory listener detached")
        }
    }

    // Dialog for showing document IDs (on long press)
    if (selectedPhoneForDocIds != null) {
        AlertDialog(
            onDismissRequest = { selectedPhoneForDocIds = null },
            title = { Text("Document IDs") },
            text = {
                SelectionContainer {
                    Column {
                        Text(
                            text = "${selectedPhoneForDocIds!!.manufacturer} ${selectedPhoneForDocIds!!.model}",
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(text = "Phones Collection (specs):", fontWeight = FontWeight.Medium)
                        Text(
                            text = selectedPhoneForDocIds!!.phoneDocId.ifEmpty { "Not found" },
                            fontSize = 12.sp,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(text = "Inventory Collection:", fontWeight = FontWeight.Medium)
                        selectedPhoneForDocIds!!.inventoryDocIds.forEach { docId ->
                            Text(
                                text = docId,
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(text = "Device Type:", fontWeight = FontWeight.Medium)
                        Text(
                            text = selectedPhoneForDocIds!!.deviceType.ifEmpty { "Phone" },
                            fontSize = 12.sp,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(text = "Data Source:", fontWeight = FontWeight.Medium)
                        Text(
                            text = if (usedCache) "Cached (fast)" else "Firebase (live)",
                            fontSize = 12.sp,
                            color = if (usedCache) Color(0xFF4CAF50) else Color(0xFFFF9800)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedPhoneForDocIds = null }) {
                    Text("Close")
                }
            }
        )
    }

    // Comparison confirmation dialog
    // Discontinued-model picker (extended long press on a card)
    phasedOutDialogPhone?.let { held ->
        // Every model with available inventory, any variant, any location.
        val availableModelKeys = remember(phones) {
            (phones + PhoneListHolder.allDevices)
                .map { modelKey(it.manufacturer, it.model) }
                .toHashSet()
        }
        PhasedOutComparisonDialog(
            heldPhone = held,
            deviceType = deviceType,
            availableModelKeys = availableModelKeys,
            imageLoader = imageLoader,
            onDismiss = { phasedOutDialogPhone = null },
            onModelSelected = { model ->
                context.startActivity(
                    buildComparisonIntent(
                        context = context,
                        phone1 = held,
                        phone2 = model.toComparisonPhone(),
                        phone2Discontinued = true
                    )
                )
                phasedOutDialogPhone = null
            }
        )
    }

    if (showComparisonDialog && markedPhoneForComparison != null && phoneToCompareWith != null) {
        AlertDialog(
            onDismissRequest = {
                showComparisonDialog = false
                phoneToCompareWith = null
                compareWithMergedGroup = null
            },
            title = {
                Text(
                    text = "Compare Devices",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = "Do you want to compare these two devices?",
                        fontSize = 14.sp,
                        color = Color(0xFF666666)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Phone 1
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = COMPARISON_MARKED_COLOR
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = "Device 1",
                                fontSize = 11.sp,
                                color = Color(0xFF666666)
                            )
                            Text(
                                text = getPhoneDisplayName(markedPhoneForComparison!!),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )

                            // If merged card with 2 variants, show variant selector
                            if (markedMergedGroup != null && markedMergedGroup!!.variants.size > 1) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Select variant:",
                                    fontSize = 12.sp,
                                    color = Color(0xFF666666)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    markedMergedGroup!!.variants.forEach { variant ->
                                        val isSelected = markedPhoneForComparison!!.ram == variant.ram &&
                                                markedPhoneForComparison!!.storage == variant.storage
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                markedPhoneForComparison = mergedVariantToPhone(markedMergedGroup!!, variant)
                                            },
                                            label = {
                                                Text(
                                                    text = "${variant.ram}/${variant.storage}",
                                                    fontSize = 12.sp
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = Color(0xFF2196F3),
                                                selectedLabelColor = Color.White
                                            )
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = "${markedPhoneForComparison!!.ram}GB / ${markedPhoneForComparison!!.storage}GB",
                                    fontSize = 13.sp,
                                    color = Color(0xFF888888)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // VS text
                    Text(
                        text = "VS",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF2196F3)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Phone 2
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF5F5F5)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = "Device 2",
                                fontSize = 11.sp,
                                color = Color(0xFF666666)
                            )
                            Text(
                                text = getPhoneDisplayName(phoneToCompareWith!!),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )

                            // If merged card with 2 variants, show variant selector
                            if (compareWithMergedGroup != null && compareWithMergedGroup!!.variants.size > 1) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Select variant:",
                                    fontSize = 12.sp,
                                    color = Color(0xFF666666)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    compareWithMergedGroup!!.variants.forEach { variant ->
                                        val isSelected = phoneToCompareWith!!.ram == variant.ram &&
                                                phoneToCompareWith!!.storage == variant.storage
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                phoneToCompareWith = mergedVariantToPhone(compareWithMergedGroup!!, variant)
                                            },
                                            label = {
                                                Text(
                                                    text = "${variant.ram}/${variant.storage}",
                                                    fontSize = 12.sp
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = Color(0xFF2196F3),
                                                selectedLabelColor = Color.White
                                            )
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = "${phoneToCompareWith!!.ram}GB / ${phoneToCompareWith!!.storage}GB",
                                    fontSize = 13.sp,
                                    color = Color(0xFF888888)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        // Navigate to comparison activity
                        context.startActivity(
                            buildComparisonIntent(
                                context = context,
                                phone1 = markedPhoneForComparison!!,
                                phone2 = phoneToCompareWith!!
                            )
                        )

                        showComparisonDialog = false
                        markedPhoneForComparison = null
                        phoneToCompareWith = null
                        markedMergedGroup = null
                        compareWithMergedGroup = null
                    }
                ) {
                    Text("Compare", color = Color(0xFF2196F3))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showComparisonDialog = false
                        phoneToCompareWith = null
                        compareWithMergedGroup = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // OPTIMIZATION #8: Compute layout config ONCE here, pass to all PhoneCards
    // This eliminates 2 LocalConfiguration reads + 15 calculations PER CARD during scroll
    val configuration = LocalConfiguration.current
    val screenWidthDp = configuration.screenWidthDp.dp
    // Tier is derived from the screen dimensions (see Screensizeclass.kt);
    // computed once per configuration here, never per card.
    val tabletTier = rememberTabletTier()

    val cardLayoutConfig = remember(screenWidthDp, tabletTier, useCompactMode) {
        // First set of calculations (was at top of PhoneCard)
        val useVerticalSpecLayout = screenWidthDp < 800.dp
        val cardHeight = if (useVerticalSpecLayout) 330.dp else 300.dp
        val specRowStartPadding = if (useVerticalSpecLayout) 16.dp else 48.dp

        // Second set of calculations (was in RAM/Storage section of PhoneCard)
        val useSmallLayout = screenWidthDp < 800.dp
        val startPadding = if (useSmallLayout) 24.dp else 48.dp

        // MEDIUM tier: image ~15% smaller (0.9 * 0.95); SMALL tier (9" or
        // less): 15% smaller. Keeps the edges inside the column. Other tiers
        // keep the original full-height image.
        val imageHeightFraction = when (tabletTier) {
            TabletTier.MEDIUM -> 0.855f
            TabletTier.SMALL -> 0.85f
            else -> 1f
        }

        // Estimate the available width for RAM/Storage/Price section.
        // The image column (140dp + 8dp padding) is absent in Compact Mode.
        val imageColumnWidth = if (useCompactMode) 0.dp else 148.dp
        val estimatedContentWidth = screenWidthDp - 32.dp - 40.dp - imageColumnWidth - startPadding

        // Calculate font scale based on estimated width
        val scaleFactor = (estimatedContentWidth / 600.dp).coerceAtMost(1f)
        val ramStorageFontSize = (13 * scaleFactor).coerceAtLeast(11f).sp
        val priceFontSize = (24 * scaleFactor).coerceAtLeast(20f).sp
        val chipPaddingH = (14 * scaleFactor).coerceAtLeast(8f).dp
        val chipPaddingV = (8 * scaleFactor).coerceAtLeast(4f).dp

        // Spacing adjustments for smaller screens
        val useVerticalSpecLayoutBottom = estimatedContentWidth < 340.dp
        val storagePriceSpacing = if (useVerticalSpecLayoutBottom) 0.dp else 20.dp
        val ramStorageWeight = if (useVerticalSpecLayoutBottom) 1f else 3f
        val priceWeight = if (useVerticalSpecLayoutBottom) 3f else 1.5f

        CardLayoutConfig(
            useVerticalSpecLayout = useVerticalSpecLayout,
            cardHeight = cardHeight,
            specRowStartPadding = specRowStartPadding,
            startPadding = startPadding,
            estimatedContentWidth = estimatedContentWidth,
            ramStorageFontSize = ramStorageFontSize,
            priceFontSize = priceFontSize,
            chipPaddingH = chipPaddingH,
            chipPaddingV = chipPaddingV,
            storagePriceSpacing = storagePriceSpacing,
            ramStorageWeight = ramStorageWeight,
            priceWeight = priceWeight,
            imageHeightFraction = imageHeightFraction,
            hideImageColumn = useCompactMode
        )
    }

    if (isLoading) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xFFFCF9F5)),  // Warm off-white background
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Loading ${deviceType}s...",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                if (!PhoneListHolder.isSynced) {
                    Text(
                        text = "Tip: Use SYNC on home screen for faster loading",
                        fontSize = 12.sp,
                        color = Color(0xFF999999)
                    )
                }
            }
        }
    } else if (filteredPhones.isEmpty() || (useMergedView && mergedPhoneGroups.isEmpty())) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xFFFCF9F5)),  // Warm off-white background
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("No ${deviceType}s found")
                Text(
                    text = if (filters.enableMinPrice || filters.enableMaxPrice) "Try adjusting your price filter or manufacturer" else "Try selecting a different manufacturer",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }
    } else {
        Box(modifier = modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFFCF9F5))  // Warm off-white background
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (useMergedView) {
                    // MERGED VIEW - Show grouped cards
                    itemsIndexed(
                        items = mergedPhoneGroups,
                        key = { _, group -> "${group.phoneDocId}_${group.groupIndex}_merged" }
                    ) { index, group ->
                        MergedPhoneCard(
                            group = group,
                            phoneImages = phoneImagesMap[group.phoneDocId],
                            imageLoader = imageLoader,
                            layoutConfig = cardLayoutConfig,
                            isMarkedForComparison = markedPhoneForComparison?.let { marked ->
                                group.variants.any { variant ->
                                    marked.phoneDocId == group.phoneDocId &&
                                            marked.ram == variant.ram &&
                                            marked.storage == variant.storage
                                }
                            } ?: false,
                            onClick = { variant, selectedColor ->
                                // Navigate to detail activity with the selected variant
                                val phone = mergedVariantToPhone(group, variant)
                                val uniqueIndex = PhoneListHolder.getUniqueModelIndex(phone)
                                navigateToPhoneDetail(context, phone, uniqueIndex, selectedColor)
                            },
                            onLongClick = { variant ->
                                val phone = mergedVariantToPhone(group, variant)
                                val isThisMarked = markedPhoneForComparison?.let { marked ->
                                    group.variants.any { v ->
                                        marked.phoneDocId == group.phoneDocId &&
                                                marked.ram == v.ram &&
                                                marked.storage == v.storage
                                    }
                                } ?: false

                                if (markedPhoneForComparison == null) {
                                    // No phone marked yet - mark this one
                                    markedPhoneForComparison = phone
                                    markedMergedGroup = group
                                } else if (isThisMarked) {
                                    // User long-pressed the same card - unmark it
                                    markedPhoneForComparison = null
                                    markedMergedGroup = null
                                } else {
                                    // A different card is already marked - show comparison dialog
                                    compareWithMergedGroup = group
                                    phoneToCompareWith = mergedVariantToPhone(group, group.variants.first())
                                    showComparisonDialog = true
                                }
                            },
                            onExtendedLongClick = { variant ->
                                openPhasedOutDialog(mergedVariantToPhone(group, variant))
                            },
                            isAlternate = index % 2 == 1,
                            initialColorIndex = index % 2
                        )
                    }
                } else {
                    // EXPANDED VIEW - Show individual cards (existing behavior)
                    itemsIndexed(
                        items = filteredPhones,
                        key = { _, phone -> "${phone.phoneDocId}_${phone.ram}_${phone.storage}" }
                    ) { index, phone ->
                        // Check if this phone is marked for comparison
                        val isMarkedForComparison = markedPhoneForComparison?.let { marked ->
                            marked.phoneDocId == phone.phoneDocId &&
                                    marked.ram == phone.ram &&
                                    marked.storage == phone.storage
                        } ?: false

                        PhoneCard(
                            phone = phone,
                            phoneImages = phoneImagesMap[phone.phoneDocId],
                            imageLoader = imageLoader,
                            layoutConfig = cardLayoutConfig,
                            isMarkedForComparison = isMarkedForComparison,
                            onClick = { selectedColor ->
                                // Navigate to detail activity with unique model index and selected color
                                val uniqueIndex = PhoneListHolder.getUniqueModelIndex(phone)
                                navigateToPhoneDetail(context, phone, uniqueIndex, selectedColor)
                            },
                            onLongClick = {
                                // Handle comparison marking
                                if (markedPhoneForComparison == null) {
                                    // No phone marked yet - mark this one
                                    markedPhoneForComparison = phone
                                } else if (isMarkedForComparison) {
                                    // User long-pressed the same phone - unmark it
                                    markedPhoneForComparison = null
                                } else {
                                    // A different phone is already marked - show comparison dialog
                                    phoneToCompareWith = phone
                                    showComparisonDialog = true
                                }
                            },
                            onExtendedLongClick = { openPhasedOutDialog(phone) },
                            isAlternate = index % 2 == 1,
                            initialColorIndex = index % 2  // Alternate starting color
                        )
                    }
                }
            }

            // Floating indicator when a phone is marked for comparison
            if (markedPhoneForComparison != null) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF2196F3),
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Comparing: ${getPhoneDisplayName(markedPhoneForComparison!!)}",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            modifier = Modifier
                                .size(24.dp)
                                .clickable {
                                    markedPhoneForComparison = null
                                    markedMergedGroup = null
                                },
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.2f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cancel comparison",
                                tint = Color.White,
                                modifier = Modifier
                                    .padding(4.dp)
                                    .size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================
// Fetch Phone Images Functions
// ============================================

fun fetchPhoneImages(
    db: FirebaseFirestore,
    phoneDocId: String,
    onComplete: (PhoneImages?) -> Unit
) {
    db.collection("phone_images").document(phoneDocId)
        .get()
        .addOnSuccessListener { document ->
            if (document.exists()) {
                val phoneImages = parsePhoneImagesDocument(document.id, document.data)
                onComplete(phoneImages)
            } else {
                onComplete(null)
            }
        }
        .addOnFailureListener { e ->
            Log.e("PhoneImages", "Error fetching images for: $phoneDocId", e)
            onComplete(null)
        }
}

fun fetchAllPhoneImages(
    db: FirebaseFirestore,
    phoneDocIds: List<String>,
    onComplete: (Map<String, PhoneImages>) -> Unit
) {
    val result = mutableMapOf<String, PhoneImages>()
    var completedCount = 0

    if (phoneDocIds.isEmpty()) {
        onComplete(emptyMap())
        return
    }

    phoneDocIds.forEach { docId ->
        db.collection("phone_images").document(docId)
            .get()
            .addOnSuccessListener { document ->
                completedCount++
                if (document.exists()) {
                    val phoneImages = parsePhoneImagesDocument(document.id, document.data)
                    if (phoneImages != null) {
                        result[docId] = phoneImages
                    }
                }
                if (completedCount == phoneDocIds.size) {
                    onComplete(result)
                }
            }
            .addOnFailureListener { e ->
                completedCount++
                Log.e("PhoneImages", "Error fetching images for: $docId", e)
                if (completedCount == phoneDocIds.size) {
                    onComplete(result)
                }
            }
    }
}

@Suppress("UNCHECKED_CAST")
fun parsePhoneImagesDocument(docId: String, data: Map<String, Any>?): PhoneImages? {
    if (data == null) return null

    return try {
        val colorsMap = mutableMapOf<String, ColorImages>()

        val colorsData = data["colors"] as? Map<String, Map<String, String>>
        colorsData?.forEach { (colorName, imageUrls) ->
            colorsMap[colorName] = ColorImages(
                highRes = imageUrls["highRes"] ?: "",
                lowRes = imageUrls["lowRes"] ?: "",
                hexColor = imageUrls["hexColor"] ?: ""
            )
        }

        PhoneImages(
            phoneDocId = data["phoneDocId"] as? String ?: docId,
            manufacturer = data["manufacturer"] as? String ?: "",
            model = data["model"] as? String ?: "",
            colors = colorsMap
        )
    } catch (e: Exception) {
        Log.e("PhoneImages", "Error parsing phone images document: $docId", e)
        null
    }
}

// ============================================
// Phone Card with Swipeable Images
// ============================================

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PhoneCard(
    phone: Phone,
    phoneImages: PhoneImages? = null,
    imageLoader: ImageLoader,
    layoutConfig: CardLayoutConfig,
    isMarkedForComparison: Boolean = false,
    onClick: (selectedColorName: String) -> Unit,
    onLongClick: () -> Unit = {},
    onExtendedLongClick: () -> Unit = {},
    isAlternate: Boolean = false,
    initialColorIndex: Int = 0
) {
    val formatter = remember { NumberFormat.getNumberInstance(Locale.US) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Memoize the formatted price
    val formattedPrice = remember(phone.retailPrice) {
        "\u20B1${String.format("%,.2f", phone.retailPrice)}"
    }

    // Memoize display name
    val displayName = remember(phone.manufacturer, phone.model) {
        if (phone.manufacturer.equals("Apple", ignoreCase = true)) {
            formatModelName(phone.model)
        } else {
            "${phone.manufacturer} ${formatModelName(phone.model)}"
        }
    }

    // Use precomputed color data from sync (avoids filesystem I/O during scroll)
    // Falls back to computing on-the-fly if precomputed data not available
    val precomputedKey = PhoneListHolder.getColorDataKey(phone)
    var colorsWithImages by remember(phone.phoneDocId, phone.ram, phone.storage, phone.colors, phoneImages) {
        mutableStateOf(
            // Precomputed data is from sync time; use it only while it still
            // covers every current color (live updates can add colors or
            // devices it doesn't know about).
            PhoneListHolder.precomputedColorData[precomputedKey]
                ?.takeIf { data ->
                    phone.colors.all { c -> data.any { it.colorName.equals(c, ignoreCase = true) } }
                }
                ?: phone.colors.map { colorName ->
                    val images = phoneImages?.getImagesForColor(colorName)
                    val remoteUrl = images?.lowRes?.ifEmpty { images.highRes }
                    ColorImageData(
                        colorName = colorName,
                        imageUrl = remoteUrl,
                        hexColor = images?.hexColor ?: "",
                        remoteUrl = remoteUrl,
                        isCached = false
                    )
                }
        )
    }

    // Pager state for swiping between images
    // Use initialColorIndex to alternate starting colors between adjacent cards
    // Use large page count for infinite loop effect
    val actualColorCount = colorsWithImages.size
    val infinitePageCount = if (actualColorCount > 1) 10000 else 1
    val startPage = if (actualColorCount > 1) {
        // Start in the middle, adjusted for initialColorIndex
        (infinitePageCount / 2) - ((infinitePageCount / 2) % actualColorCount) + initialColorIndex.coerceIn(0, actualColorCount - 1)
    } else {
        0
    }

    val pagerState = rememberPagerState(
        initialPage = startPage,
        pageCount = { infinitePageCount }
    )

    // Get actual color index from page (for infinite scroll)
    fun getActualColorIndex(page: Int): Int {
        return if (actualColorCount > 0) page % actualColorCount else 0
    }

    // Note: LaunchedEffect for image caching removed - images are now preloaded during sync
    // (see MainActivity.syncAllData and PhoneListHolder.precomputedColorData)
    // This eliminates coroutine launches and list operations during scroll

    // State for re-download dialog
    var showRedownloadDialog by remember { mutableStateOf(false) }
    var isRedownloading by remember { mutableStateOf(false) }
    var redownloadProgress by remember { mutableStateOf("") }

    // Re-download dialog
    if (showRedownloadDialog) {
        // Check if we have any remote URLs to download
        val hasRemoteUrls = colorsWithImages.any { !it.remoteUrl.isNullOrEmpty() }
        val colorsWithoutUrls = colorsWithImages.filter { it.remoteUrl.isNullOrEmpty() }.map { it.colorName }
        val availableImageColors = phoneImages?.getAvailableColors() ?: emptyList()

        AlertDialog(
            onDismissRequest = {
                if (!isRedownloading) showRedownloadDialog = false
            },
            title = { Text("Refresh Images") },
            text = {
                Column {
                    Text("${phone.manufacturer} ${phone.model}")
                    Text("Phone Doc ID: ${phone.phoneDocId.ifEmpty { "MISSING!" }}", fontSize = 10.sp, color = if (phone.phoneDocId.isEmpty()) Color.Red else Color.Gray)
                    Text("Phone Images: ${if (phoneImages != null) "Found" else "NOT FOUND"}", fontSize = 10.sp, color = if (phoneImages == null) Color.Red else Color.Gray)
                    if (availableImageColors.isNotEmpty()) {
                        Text("Image colors: ${availableImageColors.joinToString(", ")}", fontSize = 10.sp, color = Color.Gray)
                    }
                    Text("Inventory colors: ${phone.colors.joinToString(", ")}", fontSize = 10.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    if (isRedownloading) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                            Text(redownloadProgress, fontSize = 14.sp, color = Color.Gray)
                        }
                    } else if (!hasRemoteUrls) {
                        Text(
                            "No image URLs found for this phone. Make sure images are uploaded in Image Management.",
                            fontSize = 14.sp,
                            color = Color(0xFFE65100)
                        )
                        if (colorsWithoutUrls.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Colors without URLs: ${colorsWithoutUrls.joinToString(", ")}",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    } else {
                        Text(
                            "This will delete cached images and re-download them from the server.",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                        if (colorsWithoutUrls.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Note: No URLs for: ${colorsWithoutUrls.joinToString(", ")}",
                                fontSize = 11.sp,
                                color = Color(0xFFFF9800)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            isRedownloading = true

                            redownloadProgress = "Clearing cache..."

                            // Clear Coil's memory cache for these images
                            colorsWithImages.forEach { colorData ->
                                val cacheKey = "${phone.phoneDocId}_${colorData.colorName}_${colorData.cacheVersion}"
                                imageLoader.memoryCache?.remove(MemoryCache.Key(cacheKey))
                            }

                            // Delete local cached files
                            colorsWithImages.forEach { colorData ->
                                val isHighRes = phoneImages?.getImagesForColor(colorData.colorName)?.lowRes.isNullOrEmpty() == true
                                val file = ImageCacheManager.getLocalFilePath(
                                    context,
                                    phone.phoneDocId,
                                    colorData.colorName,
                                    isHighRes
                                )
                                if (file.exists()) file.delete()

                                val otherFile = ImageCacheManager.getLocalFilePath(
                                    context,
                                    phone.phoneDocId,
                                    colorData.colorName,
                                    !isHighRes
                                )
                                if (otherFile.exists()) otherFile.delete()
                            }

                            val total = colorsWithImages.size
                            val updatedColors = colorsWithImages.toMutableList()
                            val newCacheVersion = System.currentTimeMillis()

                            colorsWithImages.forEachIndexed { index, colorData ->
                                if (!colorData.remoteUrl.isNullOrEmpty()) {
                                    redownloadProgress = "Downloading ${index + 1}/$total..."

                                    val isHighRes = phoneImages?.getImagesForColor(colorData.colorName)?.lowRes.isNullOrEmpty() == true
                                    val cachedPath = ImageCacheManager.downloadAndCacheImage(
                                        context = context,
                                        imageUrl = colorData.remoteUrl,
                                        phoneDocId = phone.phoneDocId,
                                        colorName = colorData.colorName,
                                        isHighRes = isHighRes ?: false
                                    )

                                    // Update the color data with new cached path and cache version
                                    if (cachedPath != null) {
                                        updatedColors[index] = colorData.copy(
                                            imageUrl = cachedPath,
                                            isCached = true,
                                            cacheVersion = newCacheVersion
                                        )
                                    }
                                }
                            }

                            // Update the state with all the new cached paths
                            colorsWithImages = updatedColors

                            redownloadProgress = "Complete!"
                            delay(500)
                            isRedownloading = false
                            showRedownloadDialog = false
                        }
                    },
                    enabled = !isRedownloading
                ) {
                    Text("Refresh")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showRedownloadDialog = false },
                    enabled = !isRedownloading
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Card background color - changes when marked for comparison
    val cardBackgroundColor = if (isMarkedForComparison) COMPARISON_MARKED_COLOR else Color.White

    // OPTIMIZATION #10: Use pre-allocated constants instead of creating new Dp objects
    val cardElevation = if (isAlternate) CARD_ELEVATION_ODD else CARD_ELEVATION_EVEN

    // OPTIMIZATION #8: Use pre-computed layout values from parent (no LocalConfiguration read here)
    // Values come from layoutConfig which was computed once in PhoneListScreen

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (layoutConfig.hideImageColumn) {
                    // Compact Mode: fixed height becomes a minimum so content on
                    // narrow screens grows the card instead of being clipped.
                    Modifier.heightIn(min = layoutConfig.cardHeight).height(IntrinsicSize.Min)
                } else {
                    Modifier.height(layoutConfig.cardHeight)
                }
            )
            .then(
                if (isMarkedForComparison) {
                    Modifier.border(2.dp, COMPARISON_BORDER_COLOR, RoundedCornerShape(16.dp))
                } else {
                    Modifier
                }
            )
            .extendedCombinedClickable(
                onClick = {
                    // No pager in Compact Mode, so the first colour stands in
                    // for "the colour currently shown" (spec FR 10).
                    val currentColorName = if (layoutConfig.hideImageColumn) {
                        colorsWithImages.firstOrNull()?.colorName ?: ""
                    } else {
                        colorsWithImages.getOrNull(getActualColorIndex(pagerState.currentPage))?.colorName ?: ""
                    }
                    onClick(currentColorName)
                },
                onLongClick = { onLongClick() },
                onExtendedLongClick = { onExtendedLongClick() }
            ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = cardElevation),
        colors = CardDefaults.cardColors(containerColor = cardBackgroundColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            // Left side - All info
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top section - Model name with optional Apple logo
                Row(
                    modifier = Modifier.padding(start = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (phone.manufacturer.equals("Apple", ignoreCase = true)) {
                        Image(
                            painter = painterResource(id = R.drawable.apple_logo),
                            contentDescription = "Apple logo",
                            modifier = Modifier.size(42.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                    }
                    AutoSizeText(
                        text = displayName,
                        maxFontSize = 28.sp,
                        minFontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1A1A),
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Check if device is a laptop
                val isLaptop = phone.deviceType.equals("laptop", ignoreCase = true)

                if (isLaptop) {
                    // LAPTOP LAYOUT - Checkerboard pattern
                    // First row: OS, Display Size, Resolution (3 items)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = layoutConfig.specRowStartPadding, end = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(32.dp)
                    ) {
                        LaptopSpecItem(label = "OS", value = phone.os.ifEmpty { "N/A" }, iconRes = R.raw.os_icon, modifier = Modifier.weight(1f))
                        LaptopSpecItem(label = "Display Size", value = if (phone.displaySize.isNotEmpty()) "${phone.displaySize} Inches" else "N/A", iconRes = R.raw.screen_size_icon, modifier = Modifier.weight(1f))
                        LaptopSpecItem(label = "Resolution", value = phone.resolution.ifEmpty { "N/A" }, iconRes = R.raw.resolution_icon, modifier = Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Second row: CPU, GPU (2 items centered in checkerboard pattern)
                    // GPU gets more width since GPU names tend to be longer
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = layoutConfig.specRowStartPadding, end = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        // Minimal spacer
                        Spacer(modifier = Modifier.weight(0.15f))
                        LaptopSpecItemLarge(label = "CPU", value = phone.cpu.ifEmpty { "N/A" }, iconRes = R.raw.chipset_icon, modifier = Modifier.weight(0.9f))
                        LaptopSpecItemLarge(label = "GPU", value = phone.gpu.ifEmpty { "N/A" }, iconRes = R.raw.gpu_icon, modifier = Modifier.weight(1.2f))
                        // Minimal spacer to balance
                        Spacer(modifier = Modifier.weight(0.15f))
                    }
                } else {
                    // PHONE/TABLET LAYOUT - 4 specs per row
                    // First row: OS, Battery, Front Cam, Rear Cam
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = layoutConfig.specRowStartPadding, end = 0.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        SpecItem(label = "OS", value = phone.os.ifEmpty { "N/A" }, iconRes = R.raw.os_icon, useVerticalLayout = layoutConfig.useVerticalSpecLayout, modifier = Modifier.weight(1f))
                        SpecItem(label = "Battery", value = if (phone.batteryCapacity > 0) "${formatter.format(phone.batteryCapacity)} mAh" else "N/A", iconRes = R.raw.battery_icon, useVerticalLayout = layoutConfig.useVerticalSpecLayout, modifier = Modifier.weight(1f))
                        SpecItem(label = "Front Cam", value = phone.frontCamera.ifEmpty { "N/A" }, iconRes = R.raw.camera_icon, useVerticalLayout = layoutConfig.useVerticalSpecLayout, modifier = Modifier.weight(1f))
                        SpecItem(label = "Rear Cam", value = if (layoutConfig.useVerticalSpecLayout) phone.rearCamera.replace(" ", "").ifEmpty { "N/A" } else phone.rearCamera.ifEmpty { "N/A" }, iconRes = R.raw.rear_camera_icon, useVerticalLayout = layoutConfig.useVerticalSpecLayout, modifier = Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Second row: Display Size, Refresh Rate, Charging, Network
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = layoutConfig.specRowStartPadding, end = 0.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        SpecItem(label = "Display Size", value = if (phone.displaySize.isNotEmpty()) "${phone.displaySize} Inches" else "N/A", iconRes = R.raw.screen_size_icon, useVerticalLayout = layoutConfig.useVerticalSpecLayout, modifier = Modifier.weight(1f))
                        SpecItem(label = "Refresh Rate", value = if (phone.refreshRate > 0) "${phone.refreshRate} Hz" else "N/A", iconRes = R.raw.refresh_rate_icon, useVerticalLayout = layoutConfig.useVerticalSpecLayout, modifier = Modifier.weight(1f))
                        SpecItem(label = "Charging", value = if (phone.wiredCharging > 0) "${phone.wiredCharging}W" else "N/A", iconRes = R.raw.charging_icon, useVerticalLayout = layoutConfig.useVerticalSpecLayout, modifier = Modifier.weight(1f))
                        SpecItem(label = "Network", value = phone.network.ifEmpty { "N/A" }, iconRes = R.raw.network_icon, useVerticalLayout = layoutConfig.useVerticalSpecLayout, modifier = Modifier.weight(1f))
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Bottom section - RAM, Storage, Price
                // OPTIMIZATION #8: All values come from layoutConfig (computed once in PhoneListScreen)
                // This eliminates LocalConfiguration read + 15 calculations per card during scroll

                // Compact Mode: chips take their natural width and the price
                // gets the remainder, shrinking to fit on narrow screens.
                val compact = layoutConfig.hideImageColumn
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = layoutConfig.startPadding, end = 0.dp),
                    horizontalArrangement = Arrangement.spacedBy(
                        if (compact) 12.dp else layoutConfig.storagePriceSpacing
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // First 3 columns worth of space for RAM and Storage
                    Row(
                        modifier = if (compact) Modifier else Modifier.weight(layoutConfig.ramStorageWeight),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isMarkedForComparison) Color.White else Color.White,
                            modifier = Modifier.border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(6.dp))
                        ) {
                            Text(
                                text = if (compact) "${phone.ram}GB" else "${phone.ram}GB RAM",
                                modifier = Modifier.padding(horizontal = layoutConfig.chipPaddingH, vertical = layoutConfig.chipPaddingV),
                                fontSize = layoutConfig.ramStorageFontSize,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF555555)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isMarkedForComparison) Color.White else Color.White,
                            modifier = Modifier.border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(6.dp))
                        ) {
                            Text(
                                text = if (compact) "${phone.storage}GB" else "${phone.storage}GB Storage",
                                modifier = Modifier.padding(horizontal = layoutConfig.chipPaddingH, vertical = layoutConfig.chipPaddingV),
                                fontSize = layoutConfig.ramStorageFontSize,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF555555)
                            )
                        }
                    }

                    if (compact) {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            AutoSizeTextDetail(
                                text = formattedPrice,
                                maxFontSize = layoutConfig.priceFontSize,
                                minFontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFDB2E2E)
                            )
                        }
                    } else {
                        // Price aligned with 4th column (Charging/Rear Cam)
                        Text(
                            text = formattedPrice,
                            modifier = Modifier.weight(layoutConfig.priceWeight),
                            fontSize = layoutConfig.priceFontSize,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFDB2E2E),
                            maxLines = 1,
                            softWrap = false,
                            textAlign = TextAlign.End
                        )
                    }
                }
            }

            // Right side - Phone image and colors (hidden in Compact Mode)
            if (!layoutConfig.hideImageColumn) Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Phone image with swipe - using fixed width container to prevent card rearranging
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .width(140.dp)
                        .padding(start = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (colorsWithImages.isNotEmpty()) {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize(),
                            beyondViewportPageCount = 1
                        ) { page ->
                            val actualIndex = getActualColorIndex(page)
                            val colorData = colorsWithImages[actualIndex]
                            PhoneImageItem(
                                colorData = colorData,
                                phone = phone,
                                context = context,
                                imageLoader = imageLoader,
                                imageHeightFraction = layoutConfig.imageHeightFraction
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No Image",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Current color name - updates when swiping
                val currentColorName = colorsWithImages.getOrNull(getActualColorIndex(pagerState.currentPage))?.colorName ?: ""
                if (currentColorName.isNotEmpty()) {
                    Text(
                        text = currentColorName,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF555555)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                // Color dots below image
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    colorsWithImages.forEach { colorData ->
                        ColorDot(
                            colorName = colorData.colorName,
                            hexColor = colorData.hexColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PhoneImageItem(
    colorData: ColorImageData,
    phone: Phone,
    context: android.content.Context,
    imageLoader: ImageLoader,
    imageHeightFraction: Float = 1f
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (colorData.imageUrl != null) {
            val imageModel = remember(colorData.imageUrl, colorData.isCached, colorData.cacheVersion) {
                if (colorData.isCached) {
                    java.io.File(colorData.imageUrl)
                } else {
                    colorData.imageUrl
                }
            }

            // Memoize ImageRequest to avoid recreation on every recomposition
            val imageRequest = remember(
                imageModel,
                phone.phoneDocId,
                colorData.colorName,
                colorData.cacheVersion
            ) {
                ImageRequest.Builder(context)
                    .data(imageModel)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .memoryCacheKey("${phone.phoneDocId}_${colorData.colorName}_${colorData.cacheVersion}")
                    .build()
            }

            AsyncImage(
                model = imageRequest,
                imageLoader = imageLoader,
                contentDescription = "${phone.manufacturer} ${phone.model} in ${colorData.colorName}",
                // MEDIUM tier: 10% shorter (and therefore narrower) so the edges stay in the column
                modifier = if (imageHeightFraction < 1f) Modifier.fillMaxHeight(imageHeightFraction) else Modifier.fillMaxHeight(),
                contentScale = ContentScale.FillHeight
            )
        } else {
            Text(
                text = "No Image",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}

/**
 * SpecItem - Optimized to accept layout mode from parent instead of using BoxWithConstraints
 * This eliminates 8 BoxWithConstraints measurements per card (major performance improvement)
 */
@Composable
fun SpecItem(
    label: String,
    value: String,
    iconRes: Int? = null,
    useVerticalLayout: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Memoize the image request with caching
    val imageRequest = remember(iconRes) {
        iconRes?.let {
            ImageRequest.Builder(context)
                .data(it)
                .decoderFactory(SvgDecoder.Factory())
                .memoryCachePolicy(CachePolicy.ENABLED)
                .memoryCacheKey("spec_icon_$it")
                .build()
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (useVerticalLayout) {
            // Vertical layout: Icon -> Label -> Value (for smaller screens)
            if (imageRequest != null) {
                AsyncImage(
                    model = imageRequest,
                    contentDescription = null,
                    modifier = Modifier.size(36.dp)
                )
            }

            Text(
                text = label,
                fontSize = 10.sp,
                color = Color(0xFF888888),
                maxLines = 1,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = value,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF333333),
                maxLines = 1,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            // Horizontal layout: Icon + Label side by side, Value below (for larger screens)
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (imageRequest != null) {
                    AsyncImage(
                        model = imageRequest,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }

                Text(
                    text = label,
                    fontSize = 11.sp,
                    color = Color(0xFF888888),
                    maxLines = 2,
                    lineHeight = 13.sp
                )
            }

            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF333333),
                maxLines = 1,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ColorDot(
    colorName: String,
    hexColor: String = ""
) {
    // Memoize the color calculation
    val backgroundColor = remember(hexColor, colorName) {
        if (hexColor.isNotEmpty()) {
            hexToColor(hexColor)
        } else {
            getColorFromName(colorName)
        }
    }

    Surface(
        modifier = Modifier
            .size(18.dp)
            .border(
                width = 1.dp,
                color = Color(0xFFDDDDDD),
                shape = CircleShape
            ),
        shape = CircleShape,
        color = backgroundColor
    ) {}
}

/**
 * Spec item specifically designed for laptops with longer values (CPU, GPU names)
 * Uses auto-sizing text for the value to fit without clipping
 */
@Composable
fun LaptopSpecItem(
    label: String,
    value: String,
    iconRes: Int? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val imageRequest = remember(iconRes) {
        iconRes?.let {
            ImageRequest.Builder(context)
                .data(it)
                .decoderFactory(SvgDecoder.Factory())
                .memoryCachePolicy(CachePolicy.ENABLED)
                .memoryCacheKey("spec_icon_$it")
                .build()
        }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Icon and label row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (imageRequest != null) {
                AsyncImage(
                    model = imageRequest,
                    contentDescription = null,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }

            Text(
                text = label,
                fontSize = 9.sp,
                color = Color(0xFF888888),
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Auto-sizing value text
        AutoSizeText(
            text = value,
            maxFontSize = 13.sp,
            minFontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF333333),
            modifier = Modifier.fillMaxWidth(),
            maxLines = 1
        )
    }
}

/**
 * Larger spec item for laptop CPU/GPU when there are only 2 items in the row
 * Has more space so can use larger font
 */
@Composable
fun LaptopSpecItemLarge(
    label: String,
    value: String,
    iconRes: Int? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val imageRequest = remember(iconRes) {
        iconRes?.let {
            ImageRequest.Builder(context)
                .data(it)
                .decoderFactory(SvgDecoder.Factory())
                .memoryCachePolicy(CachePolicy.ENABLED)
                .memoryCacheKey("spec_icon_$it")
                .build()
        }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Icon and label row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (imageRequest != null) {
                AsyncImage(
                    model = imageRequest,
                    contentDescription = null,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }

            Text(
                text = label,
                fontSize = 12.sp,
                color = Color(0xFF888888),
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Auto-sizing value text - larger font range with smaller minimum to fit long GPU names
        AutoSizeText(
            text = value,
            maxFontSize = 15.sp,
            minFontSize = 7.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF333333),
            modifier = Modifier.fillMaxWidth(),
            maxLines = 1
        )
    }
}

/**
 * CHANGE #2: Auto-sizing text with CACHING optimization
 * First render: Iteratively shrinks font until it fits (same as before)
 * Subsequent renders: Uses cached size instantly (no repeated layout passes)
 */
@Composable
fun AutoSizeText(
    text: String,
    modifier: Modifier = Modifier,
    maxFontSize: TextUnit,
    minFontSize: TextUnit = 12.sp,
    fontWeight: FontWeight = FontWeight.Normal,
    color: Color = Color.Black,
    maxLines: Int = 1,
    textAlign: TextAlign = TextAlign.Center
) {
    // Cache key includes text and maxFontSize since same text might need different sizes in different contexts
    val cacheKey = "$text|${maxFontSize.value}"
    val cachedSize = autoSizeTextCache[cacheKey]

    var fontSize by remember(text, maxFontSize) { mutableStateOf(cachedSize ?: maxFontSize) }
    var readyToDraw by remember(text, maxFontSize) { mutableStateOf(cachedSize != null) }

    Text(
        text = text,
        modifier = modifier.drawWithContent {
            if (readyToDraw) drawContent()
        },
        fontSize = fontSize,
        fontWeight = fontWeight,
        color = color,
        maxLines = maxLines,
        softWrap = false,
        overflow = TextOverflow.Clip,
        textAlign = textAlign,
        onTextLayout = { textLayoutResult ->
            if (textLayoutResult.didOverflowWidth && fontSize > minFontSize) {
                // Reduce font size by 1sp and try again
                fontSize = (fontSize.value - 1f).sp
            } else {
                // Cache the computed size for future use
                if (cachedSize == null) {
                    autoSizeTextCache[cacheKey] = fontSize
                }
                readyToDraw = true
            }
        }
    )
}

/**
 * Parse hex color string to Compose Color (renamed to avoid conflict with ImageManagementActivity)
 */
private fun hexToColor(hex: String): Color {
    return try {
        val cleanHex = hex.removePrefix("#")
        val colorLong = cleanHex.toLong(16)

        if (cleanHex.length == 6) {
            Color(
                red = ((colorLong shr 16) and 0xFF) / 255f,
                green = ((colorLong shr 8) and 0xFF) / 255f,
                blue = (colorLong and 0xFF) / 255f
            )
        } else if (cleanHex.length == 3) {
            // Short form: #RGB -> #RRGGBB
            val r = ((colorLong shr 8) and 0xF) * 17
            val g = ((colorLong shr 4) and 0xF) * 17
            val b = (colorLong and 0xF) * 17
            Color(r / 255f, g / 255f, b / 255f)
        } else {
            Color.Gray
        }
    } catch (e: Exception) {
        Color.Gray
    }
}

fun getColorFromName(colorName: String): Color {
    return when (colorName.lowercase()) {
        "black" -> Color.Black
        "white" -> Color.White
        "blue" -> Color(0xFF4A90D9)
        "red" -> Color.Red
        "green" -> Color.Green
        "gold" -> Color(0xFFFFD700)
        "silver" -> Color(0xFFC0C0C0)
        "purple" -> Color(0xFF800080)
        "pink" -> Color(0xFFFFC0CB)
        "orange" -> Color(0xFFFFA500)
        "yellow" -> Color.Yellow
        "gray", "grey" -> Color.Gray
        "brown" -> Color(0xFF8B4513)
        "midnight" -> Color(0xFF191970)
        "starlight" -> Color(0xFFFAF0E6)
        "light silver" -> Color(0xFFD3D3D3)
        "titanium blue" -> Color(0xFF4A90D9)
        "titanium black" -> Color(0xFF333333)
        else -> Color.Gray
    }
}

fun formatModelName(model: String): String {
    return model
        .replace("Iphone", "iPhone", ignoreCase = true)
        .replace("Ipad", "iPad", ignoreCase = true)
        .replace("(refurbished)", "*", ignoreCase = true)
}