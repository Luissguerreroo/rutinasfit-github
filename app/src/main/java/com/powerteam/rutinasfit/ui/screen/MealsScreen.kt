package com.powerteam.rutinasfit.ui.screen

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.rememberCameraPositionState
import com.powerteam.rutinasfit.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

/* ─── Paleta elegante ─── */
private val GradientTop = Color(0xFFDFF7E6)
private val GradientBottom = Color(0xFFBFECC0)
private val CardBg = Color.White
private val Accent = Color(0xFF0EA5A4)
private val HeaderDark = Color(0xFF1B3A2D)
private val HeaderMid = Color(0xFF2D6A4F)
private val TextPrimary = Color(0xFF222222)
private val TextSecondary = Color(0xFF555555)
private val PlinColor = Color(0xFF00BFA5)
private val YapeColor = Color(0xFF6A1B9A)
private val SuccessGreen = Color(0xFF2E7D32)

/* ─── Modelo de producto ─── */
private data class FoodItem(
    val id: Int,
    val name: String,
    val emoji: String,
    val price: Double,
    val calories: String,
    val protein: String = "",
    val fat: String = "",
    val carbs: String = "",
    val fiber: String = "",
    val sugar: String = "",
    val category: String, // "platos", "carnes", "vegetales", "bebidas"
    val imageRes: Int? = null // drawable resource ID (si tiene imagen real)
)

/* ─── Modelo de carrito ─── */
private data class CartItem(
    val food: FoodItem,
    val quantity: Int
)

/* ─── Datos de ejemplo ─── */
private val allFoodItems = listOf(
    // Platos hechos
    FoodItem(1, "Ensalada Proteica", "🍳", 20.00, "600 Calorías", category = "platos", imageRes = R.drawable.ensalada_proteica),
    FoodItem(2, "Ensalada de Verduras", "🥗", 9.00, "300 Calorías", category = "platos", imageRes = R.drawable.ensalada_verduras),
    FoodItem(3, "Hierba Luisa", "☕", 3.50, "2 Calorías", category = "platos", imageRes = R.drawable.hieva_luisa),
    FoodItem(4, "Té Verde", "🍵", 4.50, "3 Calorías", category = "platos", imageRes = R.drawable.te_verde),
    FoodItem(5, "Flan Dietético", "🍮", 8.50, "10 Calorías", category = "platos", imageRes = R.drawable.flan_dietetico),
    FoodItem(6, "Panqueques", "🥞", 7.50, "10 Calorías", category = "platos", imageRes = R.drawable.pankekes),

    // Carnes
    FoodItem(10, "Carne roja 100g", "🥩", 0.0, "", protein = "22.2 g", fat = "4.1 g", category = "carnes", imageRes = R.drawable.carne_rojas),
    FoodItem(11, "Pollo 100g", "🍗", 0.0, "", protein = "21.8 g", fat = "2.8 g", category = "carnes", imageRes = R.drawable.pollo),
    FoodItem(12, "Atún 140g", "🐟", 0.0, "", protein = "39.2 g", fat = "3.5 g", category = "carnes", imageRes = R.drawable.atun),
    FoodItem(13, "Pavita 100g", "🦃", 0.0, "", protein = "25 g", fat = "5.5 g", category = "carnes", imageRes = R.drawable.pavita),
    FoodItem(14, "Salmón 50g", "🐟", 0.0, "", protein = "10.1 g", fat = "3.3 g", category = "carnes", imageRes = R.drawable.salmon),

    // Vegetales
    FoodItem(20, "Brócoli 100g", "🥦", 0.0, "", protein = "2.8 g", fat = "0.4 g", category = "vegetales", imageRes = R.drawable.bocoli),
    FoodItem(21, "Pepino", "🥒", 0.0, "", protein = "0.6 g", fat = "0.2 g", category = "vegetales", imageRes = R.drawable.pepino),
    FoodItem(22, "Aguacate", "🥑", 0.0, "", carbs = "12.5 g", fiber = "10.6 g", category = "vegetales", imageRes = R.drawable.aguacate),
    FoodItem(23, "Zanahoria 50g", "🥕", 0.0, "", protein = "0.93 g", carbs = "4.7 g", category = "vegetales", imageRes = R.drawable.zanahoria),
    FoodItem(24, "Lechuga", "🥬", 0.0, "", protein = "1.4 g", fiber = "1.3 g", category = "vegetales", imageRes = R.drawable.lechuga),
    FoodItem(25, "Tomate", "🍅", 0.0, "", protein = "0.9 g", carbs = "3.9 g", category = "vegetales", imageRes = R.drawable.tomate),

    // Carbohidratos
    FoodItem(40, "Arroz blanco", "🍚", 0.0, "", protein = "6.67 g", carbs = "81.6 g", category = "carbohidratos", imageRes = R.drawable.arroz_blanco),
    FoodItem(41, "Choclo", "🌽", 0.0, "", protein = "3.47 g", carbs = "20.98 g", category = "carbohidratos", imageRes = R.drawable.cholo),
    FoodItem(42, "Fideos 100g", "🍝", 0.0, "", protein = "12.10 g", carbs = "70.90 g", category = "carbohidratos", imageRes = R.drawable.fideos),
    FoodItem(43, "Papa", "🥔", 0.0, "", protein = "2.24 g", carbs = "17.2 g", category = "carbohidratos", imageRes = R.drawable.papa),
    FoodItem(44, "Camote", "🍠", 0.0, "", protein = "1.6 g", carbs = "20.1 g", category = "carbohidratos", imageRes = R.drawable.camote),
    FoodItem(45, "Yuca", "🥔", 0.0, "", protein = "1.4 g", carbs = "38.1 g", category = "carbohidratos", imageRes = R.drawable.yuca),

    // Bebidas
    FoodItem(30, "Té verde", "🍵", 0.0, "", protein = "0.54 g", sugar = "0 g", category = "bebidas", imageRes = R.drawable.te_verde),
    FoodItem(31, "Jugo verde", "🥤", 0.0, "", protein = "0.8 g", sugar = "0 g", category = "bebidas", imageRes = R.drawable.jugo_verde),
    FoodItem(32, "Batido de verduras", "🥬", 0.0, "", fiber = "10 g", sugar = "0 g", category = "bebidas", imageRes = R.drawable.batido_verduras),
    FoodItem(33, "Jugo de remolacha", "🧃", 0.0, "", protein = "0.5 g", sugar = "0 g", category = "bebidas", imageRes = R.drawable.jugo_de_remolacha),
    FoodItem(34, "Batido amarillo", "🍌", 0.0, "", protein = "2 g", sugar = "1.5 g", category = "bebidas", imageRes = R.drawable.batido_amarillo)
)

private const val DELIVERY_FEE = 4.00
private const val PLATE_PRICE = 18.50

// Límites por categoría para armar el plato
private val CATEGORY_LIMITS = mapOf(
    "carnes" to 1,
    "vegetales" to 2,
    "carbohidratos" to 2,
    "bebidas" to 1
)

/* ─── Colores para Promociones ─── */
private val PromoOrange = Color(0xFFFFA726)
private val PromoOrangeDark = Color(0xFFEF6C00)
private val PromoYellow = Color(0xFFFFD54F)
private val DiscountBg = Color(0xFFFFEB3B)

/* ─── Modelo de restaurante con promo ─── */
private data class PromoRestaurant(
    val id: Int,
    val name: String,
    val images: List<Int>,
    val calories: String,
    val rating: Int,
    val deliveryTime: String,
    val discount: String = "",
    val promoTag: String = "",
    val address: String = "",
    val lat: Double = -6.7714,
    val lng: Double = -79.8409,
    val dishes: List<FoodItem> = emptyList()
)

/* ─── Datos de restaurantes REALES en Chiclayo ─── */
private val promoRestaurants = listOf(
    // ── 2x1 ──
    PromoRestaurant(
        1, "Amaranta Cocina Saludable",
        listOf(R.drawable.pollo_verdura_palta, R.drawable.pan_kekes),
        "350-450 kcal", 96, "30-40min",
        promoTag = "2x1",
        address = "Algarrobos 115, Chiclayo",
        lat = -6.7805597, lng = -79.8403403,
        dishes = listOf(
            FoodItem(101, "Bowl de Pollo y Palta", "\uD83E\uDD57", 22.00, "420 kcal", category = "platos", imageRes = R.drawable.pollo_verdura_palta),
            FoodItem(102, "Panqueques Fitness", "\uD83E\uDD5E", 15.00, "280 kcal", category = "platos", imageRes = R.drawable.pan_kekes)
        )
    ),
    PromoRestaurant(
        2, "Fresh Me",
        listOf(R.drawable.fideos_verduras_pollo, R.drawable.biscocho_zanaoria),
        "300-420 kcal", 92, "20-30min",
        promoTag = "2x1",
        address = "Los Naranjos 110, Chiclayo",
        lat = -6.7701231, lng = -79.8590173,
        dishes = listOf(
            FoodItem(104, "Fideos con Verduras y Pollo", "\uD83C\uDF5D", 19.00, "410 kcal", category = "platos", imageRes = R.drawable.fideos_verduras_pollo),
            FoodItem(105, "Bizcocho de Zanahoria", "\uD83E\uDD55", 12.00, "180 kcal", category = "platos", imageRes = R.drawable.biscocho_zanaoria)
        )
    ),
    PromoRestaurant(
        3, "ORGANICO 609 CAFE",
        listOf(R.drawable.huevo_carne_palta, R.drawable.brownies_saludables),
        "280-400 kcal", 94, "25-35min",
        promoTag = "2x1",
        address = "Ca. Los Pinos 156, Chiclayo",
        lat = -6.7810014, lng = -79.8420133,
        dishes = listOf(
            FoodItem(107, "Plato Huevo, Carne y Palta", "\uD83C\uDF73", 24.00, "480 kcal", category = "platos", imageRes = R.drawable.huevo_carne_palta),
            FoodItem(108, "Brownies Saludables", "\uD83C\uDF6B", 10.00, "150 kcal", category = "platos", imageRes = R.drawable.brownies_saludables)
        )
    ),

    // ── % de descuento ──
    PromoRestaurant(
        4, "ILLANKHA RESTAURANTE",
        listOf(R.drawable.salmon_arroz_palta, R.drawable.camote_huevo_pollo),
        "400-520 kcal", 99, "30-40min",
        discount = "-15%", promoTag = "% de descuento",
        address = "Av. Luis Gonzales 927, Chiclayo",
        lat = -6.7698634, lng = -79.8421994,
        dishes = listOf(
            FoodItem(110, "Salmon con Arroz y Palta", "\uD83D\uDC1F", 28.00, "490 kcal", category = "platos", imageRes = R.drawable.salmon_arroz_palta),
            FoodItem(111, "Camote con Huevo y Pollo", "\uD83C\uDF60", 20.00, "420 kcal", category = "platos", imageRes = R.drawable.camote_huevo_pollo)
        )
    ),
    PromoRestaurant(
        5, "Restaurante Paprika",
        listOf(R.drawable.pankekes_yogurgriego, R.drawable.bagels_huevos),
        "350-480 kcal", 88, "20-30min",
        discount = "-20%", promoTag = "% de descuento",
        address = "Av. Jose Balta 399, Chiclayo",
        lat = -6.7743245, lng = -79.838975,
        dishes = listOf(
            FoodItem(113, "Panqueques con Yogur Griego", "\uD83E\uDD5E", 17.00, "320 kcal", category = "platos", imageRes = R.drawable.pankekes_yogurgriego),
            FoodItem(114, "Bagels con Huevos", "\uD83E\uDD6F", 15.00, "350 kcal", category = "platos", imageRes = R.drawable.bagels_huevos)
        )
    ),
    PromoRestaurant(
        6, "Manos Piuranas",
        listOf(R.drawable.tacos_saludables, R.drawable.torta_de_zanahoria),
        "300-450 kcal", 82, "35-45min",
        discount = "-30%", promoTag = "% de descuento",
        address = "Av. Salaverry 953, Chiclayo",
        lat = -6.7703602, lng = -79.8551814,
        dishes = listOf(
            FoodItem(116, "Tacos Saludables", "\uD83C\uDF2E", 18.00, "380 kcal", category = "platos", imageRes = R.drawable.tacos_saludables),
            FoodItem(117, "Torta de Zanahoria", "\uD83E\uDD55", 12.00, "200 kcal", category = "platos", imageRes = R.drawable.torta_de_zanahoria)
        )
    ),

    // ── Entrega gratis ──
    PromoRestaurant(
        7, "La Plaza Bar & Grill",
        listOf(R.drawable.salmon_arroz_palta, R.drawable.arroz_palta_carne_verduras),
        "380-500 kcal", 88, "30-40min",
        promoTag = "Entrega gratis",
        address = "Federico Villarreal 115, Chiclayo",
        lat = -6.7718636, lng = -79.8463058,
        dishes = listOf(
            FoodItem(119, "Salmon con Arroz Integral", "\uD83D\uDC1F", 26.00, "470 kcal", category = "platos", imageRes = R.drawable.salmon_arroz_palta),
            FoodItem(120, "Bowl Carne y Verduras", "\uD83E\uDD69", 22.00, "450 kcal", category = "platos", imageRes = R.drawable.arroz_palta_carne_verduras)
        )
    ),
    PromoRestaurant(
        8, "Ose Lounge",
        listOf(R.drawable.huevos_verduras_frutos_secos, R.drawable.postre),
        "320-450 kcal", 92, "20-30min",
        promoTag = "Entrega gratis",
        address = "Av. Sta. Victoria 535, Chiclayo",
        lat = -6.7827842, lng = -79.8429553,
        dishes = listOf(
            FoodItem(122, "Huevos con Verduras y Frutos", "\uD83C\uDF73", 19.00, "380 kcal", category = "platos", imageRes = R.drawable.huevos_verduras_frutos_secos),
            FoodItem(123, "Postre Saludable", "\uD83C\uDF70", 11.00, "120 kcal", category = "platos", imageRes = R.drawable.postre)
        )
    ),
    PromoRestaurant(
        9, "R Balta 512",
        listOf(R.drawable.carne_verduras, R.drawable.pollo_papa_verduras),
        "350-480 kcal", 84, "25-35min",
        promoTag = "Entrega gratis",
        address = "Av. Jose Balta 512, Chiclayo",
        lat = -6.7734482, lng = -79.8385105,
        dishes = listOf(
            FoodItem(125, "Carne con Verduras", "\uD83E\uDD69", 21.00, "430 kcal", category = "platos", imageRes = R.drawable.carne_verduras),
            FoodItem(126, "Pollo con Papa y Verduras", "\uD83C\uDF57", 18.00, "400 kcal", category = "platos", imageRes = R.drawable.pollo_papa_verduras)
        )
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealsScreen() {
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // Estado principal
    var currentTab by remember { mutableStateOf(0) }
    var orderConfirmed by remember { mutableStateOf(false) }

    // Estado del diálogo de ubicación (declarado antes del launcher que lo referencia)
    var showLocationDialog by remember { mutableStateOf(false) }
    var locationText by remember { mutableStateOf("Perú") }
    var radiusKm by remember { mutableFloatStateOf(20f) }

    // Permisos de ubicación
    var locationPermissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }
    var waitingForPermission by remember { mutableStateOf(false) }
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        locationPermissionGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (locationPermissionGranted && waitingForPermission) {
            showLocationDialog = true
        }
        waitingForPermission = false
    }

    // Categoría seleccionada en Promociones
    var selectedPromoCategory by remember { mutableStateOf("2x1") }
    var selectedRestaurantId by remember { mutableIntStateOf(-1) }

    // Selección del plato (reemplaza el carrito para la sección "Arma tu plato")
    var plateSelections by remember { mutableStateOf(mapOf<String, List<FoodItem>>()) }
    // Carrito de platos hechos (tab Platos hechos original)
    var cartItems by remember { mutableStateOf(listOf<CartItem>()) }

    // Notificación de producto agregado
    var addedItemName by remember { mutableStateOf<String?>(null) }
    var showAddedBanner by remember { mutableStateOf(false) }

    // Categoría seleccionada en Platos
    var selectedCategory by remember { mutableStateOf("carnes") }

    // Días
    val today = remember { LocalDate.now() }
    val nextDays = remember {
        (0..3).map { today.plusDays(it.toLong()) }
    }
    var selectedDay by remember { mutableIntStateOf(0) }

    // Método de pago
    var paymentMethod by remember { mutableStateOf("tarjeta") }
    var phoneNumber by remember { mutableStateOf("") }

    // Funciones del plato
    fun addToPlate(item: FoodItem) {
        val cat = item.category
        val limit = CATEGORY_LIMITS[cat] ?: 1
        val current = plateSelections[cat] ?: emptyList()
        if (current.size >= limit) {
            // Ya alcanzó el límite, no agregar
            addedItemName = "¡Ya elegiste ${limit} de ${cat}!"
            showAddedBanner = true
            scope.launch { delay(2000); showAddedBanner = false }
            return
        }
        if (current.any { it.id == item.id }) {
            addedItemName = "${item.name} ya está seleccionado"
            showAddedBanner = true
            scope.launch { delay(2000); showAddedBanner = false }
            return
        }
        plateSelections = plateSelections + (cat to current + item)
        addedItemName = "${item.name} agregado ✓"
        showAddedBanner = true
        scope.launch { delay(2000); showAddedBanner = false }
    }
    fun removeFromPlate(item: FoodItem) {
        val cat = item.category
        val current = plateSelections[cat] ?: emptyList()
        plateSelections = plateSelections + (cat to current.filter { it.id != item.id })
    }
    fun isItemSelected(item: FoodItem): Boolean {
        return (plateSelections[item.category] ?: emptyList()).any { it.id == item.id }
    }
    fun clearPlate() {
        plateSelections = emptyMap()
    }
    // Funciones del carrito (platos hechos)
    fun addToCart(item: FoodItem) {
        val existing = cartItems.find { it.food.id == item.id }
        cartItems = if (existing != null) {
            cartItems.map { if (it.food.id == item.id) it.copy(quantity = it.quantity + 1) else it }
        } else {
            cartItems + CartItem(item, 1)
        }
        addedItemName = item.name
        showAddedBanner = true
        scope.launch {
            delay(2200)
            showAddedBanner = false
        }
    }
    fun removeFromCart(id: Int) {
        val existing = cartItems.find { it.food.id == id }
        if (existing != null && existing.quantity > 1) {
            cartItems = cartItems.map { if (it.food.id == id) it.copy(quantity = it.quantity - 1) else it }
        } else {
            cartItems = cartItems.filter { it.food.id != id }
        }
    }
    fun deleteFromCart(id: Int) {
        cartItems = cartItems.filter { it.food.id != id }
    }

    val subtotal = cartItems.sumOf { it.food.price * it.quantity }
    val totalPlateSelections = plateSelections.values.sumOf { it.size }
    val hasPlate = totalPlateSelections > 0
    val plateComplete = CATEGORY_LIMITS.all { (cat, limit) ->
        (plateSelections[cat]?.size ?: 0) >= limit
    }
    val plateTotal = if (hasPlate) PLATE_PRICE else 0.0
    val total = subtotal + plateTotal + (if (cartItems.isNotEmpty() || hasPlate) DELIVERY_FEE else 0.0)

    // Tabs dinámicos
    val visibleTabs = buildList {
        add(0 to "Promociones")
        add(1 to "Plato Hecho")
        add(2 to "Arma tu Plato")
        if (plateComplete || cartItems.isNotEmpty() || currentTab == 3) add(3 to "Carrito De Compras")
        if (orderConfirmed || currentTab == 4) add(4 to "Método de pago")
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(GradientTop, GradientBottom)))
        ) {
            /* ══════════════ HEADER ELEGANTE ══════════════ */
            val headerGradient = when (currentTab) {
                0 -> Brush.horizontalGradient(listOf(PromoOrangeDark, PromoOrange))
                1 -> Brush.horizontalGradient(listOf(Color(0xFF2E7D32), Color(0xFF66BB6A)))
                else -> Brush.horizontalGradient(listOf(HeaderDark, HeaderMid))
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp))
                    .background(
                        headerGradient,
                        RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp)
                    )
                    .padding(top = 14.dp, bottom = 14.dp, start = 16.dp, end = 16.dp)
            ) {
                Column {
                    when {
                        currentTab == 0 -> {
                            Text("Promociones", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("Descubre ofertas saludables cerca de ti", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                        }
                        currentTab == 1 -> {
                            Text("Platos Hechos", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("Platos saludables listos para pedir", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                        }
                        currentTab == 2 -> {
                            Text("Arma tu Plato", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("S/ 18.50 · Elige tus ingredientes", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                        }
                        else -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Volver",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clickable {
                                            when (currentTab) {
                                                4 -> currentTab = 3
                                                else -> currentTab = 2
                                            }
                                        }
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    when (currentTab) {
                                        3 -> "Carrito de Compras"
                                        4 -> "Método de Pago"
                                        else -> "Arma tu plato saludable"
                                    },
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Tabs dinámicos
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        visibleTabs.forEach { (index, tab) ->
                            val isSelected = index == currentTab
                            Surface(
                                modifier = Modifier.clickable { currentTab = index },
                                shape = RoundedCornerShape(20.dp),
                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    tab,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                    color = if (isSelected) HeaderDark else Color.White.copy(alpha = 0.9f),
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            /* ══════════════ CONTENIDO ══════════════ */
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scroll)
                    .padding(horizontal = 16.dp)
            ) {
                when (currentTab) {
                    0 -> {
                        /* ═══ PROMOCIONES ═══ */
                        Spacer(modifier = Modifier.height(14.dp))

                        // Barra de búsqueda + filtros
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Lupa
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                shadowElevation = 2.dp,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                    Icon(Icons.Default.Search, contentDescription = "Buscar", tint = TextPrimary, modifier = Modifier.size(20.dp))
                                }
                            }

                            // Chips de filtro
                            val promoFilters = listOf("2x1", "% de descuento", "Entrega gratis")
                            promoFilters.forEach { filter ->
                                val isSelected = filter == selectedPromoCategory
                                Surface(
                                    modifier = Modifier.clickable { selectedPromoCategory = filter },
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (isSelected) Color(0xFF333333) else Color.White,
                                    shadowElevation = 2.dp
                                ) {
                                    Text(
                                        filter,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        color = if (isSelected) Color.White else TextPrimary,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Lista de restaurantes filtrados por categoría de promo
                        val filteredRestaurants = promoRestaurants.filter { it.promoTag == selectedPromoCategory }

                        filteredRestaurants.forEach { restaurant ->
                            PromoRestaurantCard(
                                restaurant = restaurant,
                                isExpanded = selectedRestaurantId == restaurant.id,
                                onToggleExpand = {
                                    selectedRestaurantId = if (selectedRestaurantId == restaurant.id) -1 else restaurant.id
                                },
                                onGoToLocation = {
                                    val gmmIntentUri = android.net.Uri.parse(
                                        "geo:${restaurant.lat},${restaurant.lng}?q=${restaurant.lat},${restaurant.lng}(${android.net.Uri.encode(restaurant.name)})"
                                    )
                                    val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                                    mapIntent.setPackage("com.google.android.apps.maps")
                                    try {
                                        context.startActivity(mapIntent)
                                    } catch (_: Exception) {
                                        val browserIntent = Intent(
                                            Intent.ACTION_VIEW,
                                            android.net.Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${restaurant.lat},${restaurant.lng}")
                                        )
                                        context.startActivity(browserIntent)
                                    }
                                },
                                onAddDishToCart = { dish ->
                                    if (restaurant.promoTag == "2x1") {
                                        // 2x1: agregar los 2 platos del restaurante al carrito
                                        restaurant.dishes.forEach { d -> addToCart(d) }
                                        addedItemName = "2x1 \u2014 ${restaurant.dishes.joinToString(" + ") { it.name }}"
                                        showAddedBanner = true
                                        scope.launch { delay(2500); showAddedBanner = false }
                                    } else {
                                        addToCart(dish)
                                    }
                                }
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        // Botón flotante para ir al carrito si hay items
                        if (cartItems.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { currentTab = 3 },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PromoOrangeDark)
                            ) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Ver Carrito (${cartItems.sumOf { it.quantity }}) · S/ ${String.format("%.2f", subtotal)}",
                                    color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                    }

                    1 -> {
                        /* ═══ PLATOS HECHOS ═══ */
                        Spacer(modifier = Modifier.height(14.dp))

                        val platosHechos = allFoodItems.filter { it.category == "platos" }
                        platosHechos.forEach { plato ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = CardBg),
                                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp)
                                ) {
                                    /* Foto del plato */
                                    plato.imageRes?.let { imgRes ->
                                        Image(
                                            painter = painterResource(id = imgRes),
                                            contentDescription = plato.name,
                                            modifier = Modifier
                                                .width(120.dp)
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                    }

                                    /* Info del plato */
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            plato.name,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (plato.calories.isNotBlank()) {
                                            Text(
                                                plato.calories,
                                                color = TextSecondary,
                                                fontSize = 12.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.weight(1f))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                "S/ ${String.format("%.2f", plato.price)}",
                                                color = Color(0xFF2E7D32),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFF2E7D32),
                                                modifier = Modifier.clickable { addToCart(plato) }
                                            ) {
                                                Text(
                                                    "Agregar",
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                    }

                    2 -> {
                        /* ═══ ARMA TU PLATO — S/ 18.50 ═══ */
                        Spacer(modifier = Modifier.height(16.dp))

                        /* ── Banner de precio fijo ── */
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "🍽️ Arma tu Plato Saludable",
                                    color = Color(0xFF2E7D32),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    "S/ 18.50",
                                    color = Color(0xFF388E3C),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 22.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        /* ── Ubicación ── */
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Elige un restaurante cercano", color = TextPrimary, fontSize = 14.sp)
                            OutlinedButton(
                                onClick = {
                                    if (!locationPermissionGranted) {
                                        waitingForPermission = true
                                        locationPermissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    } else {
                                        showLocationDialog = true
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("Buscar", fontSize = 13.sp, color = TextPrimary)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(16.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        /* ── Tabs Categorías ── */
                        val plateCategories = listOf(
                            "carnes" to "🥩 Carnes" to 1,
                            "vegetales" to "🥦 Vegetales" to 2,
                            "carbohidratos" to "🍚 Carbohidratos" to 2,
                            "bebidas" to "🥤 Bebidas" to 1
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            plateCategories.forEach { (pair, maxCount) ->
                                val (key, label) = pair
                                val isSelected = key == selectedCategory
                                val count = plateSelections[key]?.size ?: 0
                                val isFull = count >= maxCount
                                Surface(
                                    modifier = Modifier.clickable { selectedCategory = key },
                                    color = when {
                                        isSelected -> Accent
                                        isFull -> Color(0xFF81C784)
                                        else -> CardBg
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    shadowElevation = if (isSelected) 3.dp else 1.dp
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        /* Número de selección (ej. "1", "2") */
                                        Surface(
                                            shape = CircleShape,
                                            color = if (isSelected || isFull) Color.White.copy(alpha = 0.3f) else Accent.copy(alpha = 0.12f),
                                            modifier = Modifier.size(22.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                                Text(
                                                    "$maxCount",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSelected || isFull) Color.White else Accent
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            label,
                                            color = if (isSelected || isFull) Color.White else TextPrimary,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        /* ── Indicador de selección ── */
                        val currentLimit = CATEGORY_LIMITS[selectedCategory] ?: 1
                        val currentCount = plateSelections[selectedCategory]?.size ?: 0
                        val catLabel = when (selectedCategory) {
                            "carnes" -> "carne"
                            "vegetales" -> "vegetales"
                            "carbohidratos" -> "carbohidratos"
                            "bebidas" -> "bebida"
                            else -> ""
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (currentCount >= currentLimit) Color(0xFF81C784).copy(alpha = 0.15f)
                                    else Accent.copy(alpha = 0.1f),
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (currentCount >= currentLimit) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(18.dp))
                            } else {
                                Icon(Icons.Default.Star, contentDescription = null, tint = Accent, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (currentCount >= currentLimit) "✅ Completado: $currentCount/$currentLimit $catLabel"
                                else "Elige $currentLimit $catLabel ($currentCount/$currentLimit)",
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        /* ── Grid de productos ── */
                        val items = allFoodItems.filter { it.category == selectedCategory }
                        val chunked = items.chunked(2)
                        chunked.forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                row.forEach { food ->
                                    PlateItemCard(
                                        food = food,
                                        isSelected = isItemSelected(food),
                                        onToggle = {
                                            if (isItemSelected(food)) removeFromPlate(food)
                                            else addToPlate(food)
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        /* ── Resumen de selecciones ── */
                        if (totalPlateSelections > 0) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = CardBg),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("Tu plato:", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    plateSelections.forEach { (cat, selections) ->
                                        if (selections.isNotEmpty()) {
                                            val emoji = when (cat) {
                                                "carnes" -> "🥩"
                                                "vegetales" -> "🥦"
                                                "carbohidratos" -> "🍚"
                                                "bebidas" -> "🥤"
                                                else -> ""
                                            }
                                            Text(
                                                "$emoji ${cat.replaceFirstChar { it.uppercase() }}: ${selections.joinToString(", ") { it.name }}",
                                                color = TextSecondary,
                                                fontSize = 13.sp
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                        }
                                    }
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFE0E0E0))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Total del plato", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text("S/ 18.50", color = HeaderDark, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { clearPlate() },
                                    modifier = Modifier.weight(1f).height(50.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("Limpiar", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = { currentTab = 3 },
                                    modifier = Modifier.weight(2f).height(50.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = if (plateComplete) HeaderDark else Color.Gray),
                                    enabled = plateComplete
                                ) {
                                    Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        if (plateComplete) "Ver Carrito" else "Completa tu plato",
                                        color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                    }

                    3 -> {
                        /* ═══ CARRITO DE COMPRAS ═══ */
                        Spacer(modifier = Modifier.height(16.dp))

                        if (!hasPlate && cartItems.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("🛒", fontSize = 48.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Tu carrito está vacío", color = TextSecondary, fontSize = 16.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    TextButton(onClick = { currentTab = 2 }) {
                                        Text("Arma tu plato", color = Accent)
                                    }
                                }
                            }
                        } else {
                            /* ── Plato armado ── */
                            if (hasPlate) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = CardBg),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("🍽️ Tu Plato Armado", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                            IconButton(
                                                onClick = { clearPlate() },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(Icons.Default.Cancel, contentDescription = "Eliminar plato", tint = Color(0xFFDC2626), modifier = Modifier.size(22.dp))
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))

                                        plateSelections.forEach { (cat, selections) ->
                                            if (selections.isNotEmpty()) {
                                                val emoji = when (cat) {
                                                    "carnes" -> "🥩"
                                                    "vegetales" -> "🥦"
                                                    "carbohidratos" -> "🍚"
                                                    "bebidas" -> "🥤"
                                                    else -> ""
                                                }
                                                val catName = cat.replaceFirstChar { it.uppercase() }
                                                Text(
                                                    "$emoji $catName",
                                                    color = TextPrimary,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 13.sp
                                                )
                                                selections.forEach { item ->
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(start = 12.dp, top = 4.dp, bottom = 4.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        if (item.imageRes != null) {
                                                            Image(
                                                                painter = painterResource(id = item.imageRes),
                                                                contentDescription = item.name,
                                                                modifier = Modifier
                                                                    .size(36.dp)
                                                                    .clip(RoundedCornerShape(6.dp)),
                                                                contentScale = ContentScale.Crop
                                                            )
                                                            Spacer(modifier = Modifier.width(8.dp))
                                                        } else {
                                                            Text(item.emoji, fontSize = 18.sp)
                                                            Spacer(modifier = Modifier.width(8.dp))
                                                        }
                                                        Text(item.name, color = TextSecondary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                                        Icon(
                                                            Icons.Default.Close,
                                                            contentDescription = "Quitar",
                                                            tint = Color(0xFFDC2626).copy(alpha = 0.6f),
                                                            modifier = Modifier
                                                                .size(18.dp)
                                                                .clickable { removeFromPlate(item) }
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(6.dp))
                                            }
                                        }

                                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFE0E0E0))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Plato armado", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                            Text("S/ 18.50", color = HeaderDark, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                            }

                            /* ── Platos hechos del carrito ── */
                            if (cartItems.isNotEmpty()) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = CardBg),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            "🍲 Platos Hechos",
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))

                                        cartItems.forEach { cartItem ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                // Foto mini o emoji
                                                if (cartItem.food.imageRes != null) {
                                                    Image(
                                                        painter = painterResource(id = cartItem.food.imageRes),
                                                        contentDescription = cartItem.food.name,
                                                        modifier = Modifier
                                                            .size(48.dp)
                                                            .clip(RoundedCornerShape(8.dp)),
                                                        contentScale = ContentScale.Crop
                                                    )
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                } else {
                                                    Text(cartItem.food.emoji, fontSize = 30.sp)
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                }

                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        cartItem.food.name,
                                                        color = TextPrimary,
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 14.sp,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        "S/ ${String.format("%.2f", cartItem.food.price)}",
                                                        color = Color(0xFF2E7D32),
                                                        fontSize = 13.sp
                                                    )
                                                }

                                                // Controles de cantidad
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    IconButton(
                                                        onClick = { removeFromCart(cartItem.food.id) },
                                                        modifier = Modifier.size(30.dp)
                                                    ) {
                                                        Icon(
                                                            Icons.Default.Remove,
                                                            contentDescription = "Menos",
                                                            tint = Color(0xFFDC2626),
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                    Text(
                                                        "${cartItem.quantity}",
                                                        color = TextPrimary,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 15.sp,
                                                        modifier = Modifier.padding(horizontal = 6.dp)
                                                    )
                                                    IconButton(
                                                        onClick = { addToCart(cartItem.food) },
                                                        modifier = Modifier.size(30.dp)
                                                    ) {
                                                        Icon(
                                                            Icons.Default.Add,
                                                            contentDescription = "Más",
                                                            tint = Color(0xFF2E7D32),
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    IconButton(
                                                        onClick = { deleteFromCart(cartItem.food.id) },
                                                        modifier = Modifier.size(26.dp)
                                                    ) {
                                                        Icon(
                                                            Icons.Default.Close,
                                                            contentDescription = "Eliminar",
                                                            tint = Color(0xFFDC2626).copy(alpha = 0.7f),
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFE0E0E0))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Subtotal platos", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                            Text("S/ ${String.format("%.2f", subtotal)}", color = HeaderDark, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                            }

                            // Delivery
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Accent.copy(alpha = 0.08f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.LocalShipping, contentDescription = null, tint = Accent, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Delivery", color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                                    }
                                    Text("S/${String.format("%.2f", DELIVERY_FEE)}", color = Accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            HorizontalDivider(color = Color(0xFFE0E0E0))

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                Text("S/${String.format("%.2f", total)}", color = HeaderDark, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Button(
                                onClick = {
                                    orderConfirmed = true
                                    currentTab = 4
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = HeaderDark)
                            ) {
                                Text("Confirmar pedido", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                    }

                    4 -> {
                        /* ═══ MÉTODO DE PAGO — MODERNO ═══ */
                        Spacer(modifier = Modifier.height(20.dp))

                        Text("Selecciona tu método de pago", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Spacer(modifier = Modifier.height(14.dp))

                        // Tarjetas de selección de pago
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            PaymentMethodCard(
                                icon = Icons.Default.CreditCard,
                                title = "Tarjeta de débito / crédito",
                                subtitle = "Visa, Mastercard, etc.",
                                selected = paymentMethod == "tarjeta",
                                accentColor = Accent,
                                onClick = { paymentMethod = "tarjeta" }
                            )
                            PaymentMethodCard(
                                icon = Icons.Default.PhoneAndroid,
                                title = "Plin",
                                subtitle = "Transferencia desde tu banco",
                                selected = paymentMethod == "plin",
                                accentColor = PlinColor,
                                onClick = { paymentMethod = "plin" }
                            )
                            PaymentMethodCard(
                                icon = Icons.Default.Payment,
                                title = "Yape",
                                subtitle = "Pago rápido con tu celular",
                                selected = paymentMethod == "yape",
                                accentColor = YapeColor,
                                onClick = { paymentMethod = "yape" }
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Card contenedora del formulario
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = CardBg),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                when (paymentMethod) {
                                    "plin" -> {
                                        // Logo Plin
                                        Box(
                                            modifier = Modifier.fillMaxWidth(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(16.dp),
                                                color = PlinColor.copy(alpha = 0.1f),
                                                modifier = Modifier.padding(8.dp)
                                            ) {
                                                Text(
                                                    "plin",
                                                    color = PlinColor,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 28.sp,
                                                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(20.dp))

                                        Text("Número destinado", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        OutlinedTextField(
                                            value = phoneNumber,
                                            onValueChange = { if (it.length <= 9) phoneNumber = it },
                                            modifier = Modifier.fillMaxWidth(),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            leadingIcon = { Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = PlinColor) },
                                            placeholder = { Text("987 654 321", color = TextSecondary.copy(0.4f)) }
                                        )

                                        Spacer(modifier = Modifier.height(20.dp))

                                        Button(
                                            onClick = { },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(52.dp),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = PlinColor)
                                        ) {
                                            Text("Transferir", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                            Spacer(modifier = Modifier.weight(1f))
                                            Text("S/ ${String.format("%.2f", total)}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        }

                                        Spacer(modifier = Modifier.height(20.dp))

                                        Text("Ingresar clave dinámica", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                        Spacer(modifier = Modifier.height(10.dp))
                                        CodeInputRow(6, PlinColor)

                                        Spacer(modifier = Modifier.height(12.dp))
                                        Row {
                                            Text("¿No recibiste la clave? ", color = TextSecondary, fontSize = 13.sp)
                                            Text(
                                                "Volver a enviar",
                                                color = PlinColor,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                modifier = Modifier.clickable { }
                                            )
                                        }
                                    }

                                    "yape" -> {
                                        // Logo Yape
                                        Box(
                                            modifier = Modifier.fillMaxWidth(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(16.dp),
                                                color = YapeColor.copy(alpha = 0.08f),
                                                modifier = Modifier.padding(8.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Surface(shape = CircleShape, color = Color(0xFF00BFA5), modifier = Modifier.size(28.dp)) {
                                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                                            Text("S/", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                                        }
                                                    }
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("yape", color = YapeColor, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp)
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(20.dp))

                                        Text("Ingresa tu celular Yape", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        OutlinedTextField(
                                            value = phoneNumber,
                                            onValueChange = { if (it.length <= 9) phoneNumber = it },
                                            modifier = Modifier.fillMaxWidth(),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            leadingIcon = { Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = YapeColor) },
                                            placeholder = { Text("987 654 321", color = TextSecondary.copy(0.4f)) }
                                        )

                                        Spacer(modifier = Modifier.height(20.dp))

                                        Text("Código de aprobación", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                        Spacer(modifier = Modifier.height(10.dp))
                                        CodeInputRow(6, YapeColor)

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Encuéntralo en el menú de Yape", color = TextSecondary, fontSize = 12.sp)

                                        Spacer(modifier = Modifier.height(24.dp))

                                        Button(
                                            onClick = { },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(52.dp),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = YapeColor)
                                        ) {
                                            Text("Pagar", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                            Spacer(modifier = Modifier.weight(1f))
                                            Text("S/ ${String.format("%.2f", total)}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        }
                                    }

                                    "tarjeta" -> {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.CreditCard, contentDescription = null, tint = Accent, modifier = Modifier.size(24.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Datos de la tarjeta", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        }

                                        Spacer(modifier = Modifier.height(18.dp))

                                        var cardNumber by remember { mutableStateOf("") }
                                        var cardExpiry by remember { mutableStateOf("") }
                                        var cardCvv by remember { mutableStateOf("") }
                                        var cardName by remember { mutableStateOf("") }

                                        Text("Nombre del titular", color = TextSecondary, fontSize = 13.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        OutlinedTextField(
                                            value = cardName,
                                            onValueChange = { cardName = it },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            placeholder = { Text("Juan Pérez", color = TextSecondary.copy(0.4f)) }
                                        )

                                        Spacer(modifier = Modifier.height(14.dp))

                                        Text("Número de tarjeta", color = TextSecondary, fontSize = 13.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        OutlinedTextField(
                                            value = cardNumber,
                                            onValueChange = { if (it.length <= 16) cardNumber = it },
                                            modifier = Modifier.fillMaxWidth(),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            leadingIcon = { Icon(Icons.Default.CreditCard, contentDescription = null, tint = Accent) },
                                            placeholder = { Text("0000 0000 0000 0000", color = TextSecondary.copy(0.4f)) }
                                        )

                                        Spacer(modifier = Modifier.height(14.dp))

                                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Vencimiento", color = TextSecondary, fontSize = 13.sp)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                OutlinedTextField(
                                                    value = cardExpiry,
                                                    onValueChange = { if (it.length <= 5) cardExpiry = it },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    singleLine = true,
                                                    shape = RoundedCornerShape(12.dp),
                                                    placeholder = { Text("MM/AA", color = TextSecondary.copy(0.4f)) }
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("CVV", color = TextSecondary, fontSize = 13.sp)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                OutlinedTextField(
                                                    value = cardCvv,
                                                    onValueChange = { if (it.length <= 4) cardCvv = it },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    singleLine = true,
                                                    shape = RoundedCornerShape(12.dp),
                                                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Accent, modifier = Modifier.size(18.dp)) },
                                                    placeholder = { Text("***", color = TextSecondary.copy(0.4f)) }
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(24.dp))

                                        Button(
                                            onClick = { },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(52.dp),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Accent)
                                        ) {
                                            Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Pagar  S/ ${String.format("%.2f", total)}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Lock, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Pago seguro y encriptado", color = TextSecondary, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(30.dp))
                    }
                }
            }
        }

        /* ══════════════ BANNER DE NOTIFICACIÓN ══════════════ */
        AnimatedVisibility(
            visible = showAddedBanner,
            enter = slideInVertically(animationSpec = tween(350)) { -it } + fadeIn(tween(350)),
            exit = slideOutVertically(animationSpec = tween(350)) { -it } + fadeOut(tween(350)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 4.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SuccessGreen,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .padding(horizontal = 24.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            "Agregado al carrito",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        addedItemName?.let {
                            Text(
                                it,
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }

    /* ══════════════ DIÁLOGO DE UBICACIÓN CON MAPA ══════════════ */
    if (showLocationDialog) {
        LocationSearchDialog(
            locationText = locationText,
            radiusKm = radiusKm,
            onLocationChange = { locationText = it },
            onRadiusChange = { radiusKm = it },
            onDismiss = { showLocationDialog = false },
            onApply = { showLocationDialog = false }
        )
    }
}

/* ══════════════════════════════════════════════════════ */
/* ═══════════════ DIÁLOGO DE UBICACIÓN ═══════════════ */
/* ══════════════════════════════════════════════════════ */

@Composable
private fun LocationSearchDialog(
    locationText: String,
    radiusKm: Float,
    onLocationChange: (String) -> Unit,
    onRadiusChange: (Float) -> Unit,
    onDismiss: () -> Unit,
    onApply: () -> Unit
) {
    // Coordenadas de Chiclayo, Perú (como en la imagen)
    val defaultLat = -6.7714
    val defaultLng = -79.8409

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                /* ── Cabecera ── */
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.MyLocation,
                        contentDescription = "Mi ubicación",
                        tint = Color(0xFF1565C0),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color(0xFF555555))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    "Cambiar tu ubicación",
                    color = Color(0xFF222222),
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                /* ── Campo de búsqueda ── */
                OutlinedTextField(
                    value = locationText,
                    onValueChange = onLocationChange,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = Color(0xFF1565C0),
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    placeholder = { Text("Buscar ubicación...", color = Color(0xFF999999)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF222222),
                        unfocusedTextColor = Color(0xFF222222),
                        cursorColor = Color(0xFF1565C0),
                        focusedBorderColor = Color(0xFF1565C0),
                        unfocusedBorderColor = Color(0xFFBDBDBD),
                        focusedContainerColor = Color(0xFFF5F5F5),
                        unfocusedContainerColor = Color(0xFFF5F5F5)
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                /* ── Google Maps ── */
                val latLng = remember { LatLng(defaultLat, defaultLng) }
                val cameraPositionState = rememberCameraPositionState {
                    position = CameraPosition.fromLatLngZoom(latLng, 12f)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(14.dp))
                ) {
                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = cameraPositionState
                    ) {
                        Marker(
                            state = MarkerState(position = latLng),
                            title = "Mi ubicación"
                        )
                        Circle(
                            center = latLng,
                            radius = radiusKm.toDouble() * 1000,
                            fillColor = Color(0x221565C0),
                            strokeColor = Color(0x551565C0),
                            strokeWidth = 3f
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                /* ── Slider de radio ── */
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Radio:",
                        color = Color(0xFF222222),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Text(
                        "${radiusKm.toInt()} km",
                        color = Color(0xFF222222),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                Slider(
                    value = radiusKm,
                    onValueChange = onRadiusChange,
                    valueRange = 1f..50f,
                    modifier = Modifier.fillMaxWidth(),
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF1B3A2D),
                        activeTrackColor = Color(0xFF1B3A2D),
                        inactiveTrackColor = Color(0xFFD0D0D0)
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                /* ── Botón Aplicar ── */
                Button(
                    onClick = onApply,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
                ) {
                    Text(
                        "Aplicar",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

/* ══════════════════════════════════════════════════════ */
/* ═══════════════ COMPONENTES INTERNOS ═══════════════ */
/* ══════════════════════════════════════════════════════ */

/* ── Tarjeta de restaurante con promoción, dirección, platos y Google Maps ── */
@Composable
private fun PromoRestaurantCard(
    restaurant: PromoRestaurant,
    isExpanded: Boolean = false,
    onToggleExpand: () -> Unit = {},
    onGoToLocation: () -> Unit = {},
    onAddDishToCart: (FoodItem) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleExpand() }
    ) {
        // Nombre del restaurante
        Text(
            restaurant.name,
            color = TextPrimary,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
            fontStyle = FontStyle.Italic,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        // Dirección
        if (restaurant.address.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(restaurant.address, color = TextSecondary, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Grid de imágenes reales (2 fotos lado a lado)
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                restaurant.images.take(2).forEach { imageRes ->
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = restaurant.name,
                        modifier = Modifier
                            .weight(1f)
                            .height(120.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            // Badge de descuento
            if (restaurant.discount.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = DiscountBg,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 6.dp, end = 6.dp)
                ) {
                    Text(
                        restaurant.discount,
                        color = Color(0xFF222222),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Fila inferior: rating + calorías + tiempo de entrega
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ThumbUp, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("${restaurant.rating}%", color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 13.sp)
            }
            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFE8F5E9)) {
                Text(
                    "\uD83D\uDD25 ${restaurant.calories}",
                    color = Color(0xFF2E7D32), fontWeight = FontWeight.SemiBold, fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Schedule, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(restaurant.deliveryTime, color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Botón "Ir al local" con Google Maps
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onGoToLocation() },
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF1565C0).copy(alpha = 0.1f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFF1565C0), modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("\uD83D\uDDFA\uFE0F Ir al local con Google Maps", color = Color(0xFF1565C0), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Texto indicador para expandir platos
        Text(
            if (isExpanded) "\u25B2 Ocultar platos" else "\u25BC Toca para ver platos y agregar al carrito",
            color = PromoOrangeDark,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        // Platos expandibles con animación
        AnimatedVisibility(visible = isExpanded) {
            Column(modifier = Modifier.padding(top = 8.dp)) {
                val is2x1 = restaurant.promoTag == "2x1"
                val totalPrice = restaurant.dishes.sumOf { it.price }
                Text(
                    if (is2x1) "\uD83C\uDF7D\uFE0F 2x1 \u2014 Lleva los 2 platos:"
                    else "\uD83C\uDF7D\uFE0F Platos disponibles:",
                    color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                restaurant.dishes.forEach { dish ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            dish.imageRes?.let { imgRes ->
                                Image(
                                    painter = painterResource(id = imgRes),
                                    contentDescription = dish.name,
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(dish.name, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                if (dish.calories.isNotBlank()) {
                                    Text(dish.calories, color = TextSecondary, fontSize = 11.sp)
                                }
                                Text(
                                    "S/ ${String.format("%.2f", dish.price)}",
                                    color = Color(0xFF2E7D32),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }

                            // En 2x1 no hay botón individual, se agrega todo junto abajo
                            if (!is2x1) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = PromoOrangeDark,
                                    modifier = Modifier.clickable { onAddDishToCart(dish) }
                                ) {
                                    Text(
                                        "Agregar",
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Botón 2x1: agrega ambos platos juntos
                if (is2x1) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { onAddDishToCart(restaurant.dishes.first()) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PromoOrangeDark)
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "\uD83C\uDF89 Agregar 2x1 \u2014 S/ ${String.format("%.2f", totalPrice)}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = Color(0xFFE0E0E0), thickness = 0.5.dp)
    }
}
/* ══════════════════════════════════════════════════════ */

@Composable
private fun FoodItemCard(
    food: FoodItem,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // + button y imagen/emoji
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text("+1", color = TextSecondary, fontSize = 12.sp, modifier = Modifier.clickable { onAdd() })

                if (food.imageRes != null) {
                    Image(
                        painter = painterResource(id = food.imageRes),
                        contentDescription = food.name,
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(food.emoji, fontSize = 36.sp)
                }

                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Accent)
                        .clickable { onAdd() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Precio
            if (food.price > 0) {
                Text(
                    "S/ ${String.format("%.2f", food.price)}",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            // Nombre + info nutricional
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFE8F5E9)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        food.name,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    if (food.calories.isNotEmpty()) {
                        Text(food.calories, color = TextSecondary, fontSize = 10.sp)
                    }
                    if (food.protein.isNotEmpty()) {
                        Text("Proteína", color = TextSecondary, fontSize = 10.sp)
                        Text(food.protein, color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 11.sp)
                    }
                    if (food.fat.isNotEmpty()) {
                        Text("Grasa", color = TextSecondary, fontSize = 10.sp)
                        Text(food.fat, color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 11.sp)
                    }
                    if (food.carbs.isNotEmpty()) {
                        Text("Carbohidratos", color = TextSecondary, fontSize = 10.sp)
                        Text(food.carbs, color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 11.sp)
                    }
                    if (food.fiber.isNotEmpty()) {
                        Text("Fibra", color = TextSecondary, fontSize = 10.sp)
                        Text(food.fiber, color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 11.sp)
                    }
                    if (food.sugar.isNotEmpty()) {
                        Text("Azúcar", color = TextSecondary, fontSize = 10.sp)
                        Text(food.sugar, color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentMethodCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (selected) Modifier.border(2.dp, accentColor, RoundedCornerShape(14.dp))
                else Modifier
            )
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) accentColor.copy(alpha = 0.06f) else CardBg
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 3.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accentColor.copy(alpha = 0.12f),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(subtitle, color = TextSecondary, fontSize = 11.sp)
            }
            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = accentColor, unselectedColor = TextSecondary)
            )
        }
    }
}

@Composable
private fun CodeInputRow(count: Int, accentColor: Color = Accent) {
    var codes by remember { mutableStateOf(List(count) { "" }) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        codes.forEachIndexed { index, code ->
            OutlinedTextField(
                value = code,
                onValueChange = { value ->
                    if (value.length <= 1) {
                        codes = codes.toMutableList().also { it[index] = value }
                    }
                },
                modifier = Modifier
                    .width(44.dp)
                    .height(52.dp),
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(
                    textAlign = TextAlign.Center,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor,
                    cursorColor = accentColor
                )
            )
        }
    }
}

/* ═══════════════════════════════════════════════
   COMPONENTES "ARMA TU PLATO"
   ═══════════════════════════════════════════════ */

@Composable
private fun PlateRuleBadge(label: String, current: Int, max: Int) {
    val isFull = current >= max
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isFull) Color(0xFF81C784).copy(alpha = 0.35f) else Color(0xFF388E3C).copy(alpha = 0.12f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isFull) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(3.dp))
            }
            Text(
                "$label ($current/$max)",
                color = Color(0xFF2E7D32),
                fontSize = 10.sp,
                fontWeight = if (isFull) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun PlateItemCard(
    food: FoodItem,
    isSelected: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .then(
                if (isSelected) Modifier.border(2.dp, Color(0xFF81C784), RoundedCornerShape(14.dp))
                else Modifier
            )
            .clickable { onToggle() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFFE8F5E9) else CardBg
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 3.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            /* Imagen / Emoji + check mark */
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                if (food.imageRes != null) {
                    Image(
                        painter = painterResource(id = food.imageRes),
                        contentDescription = food.name,
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(food.emoji, fontSize = 40.sp)
                }
                if (isSelected) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "Seleccionado",
                        tint = Color(0xFF16A34A),
                        modifier = Modifier
                            .size(22.dp)
                            .align(Alignment.TopEnd)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            /* Nombre + info nutricional */
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isSelected) Color(0xFFC8E6C9) else Color(0xFFF1F8E9)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        food.name,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    if (food.protein.isNotEmpty()) {
                        Text("Proteína", color = TextSecondary, fontSize = 10.sp, textAlign = TextAlign.Center)
                        Text(food.protein, color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 11.sp, textAlign = TextAlign.Center)
                    }
                    if (food.fat.isNotEmpty()) {
                        Text("Grasa", color = TextSecondary, fontSize = 10.sp, textAlign = TextAlign.Center)
                        Text(food.fat, color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 11.sp, textAlign = TextAlign.Center)
                    }
                    if (food.carbs.isNotEmpty()) {
                        Text("Carbohidratos", color = TextSecondary, fontSize = 10.sp, textAlign = TextAlign.Center)
                        Text(food.carbs, color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 11.sp, textAlign = TextAlign.Center)
                    }
                    if (food.fiber.isNotEmpty()) {
                        Text("Fibra", color = TextSecondary, fontSize = 10.sp, textAlign = TextAlign.Center)
                        Text(food.fiber, color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 11.sp, textAlign = TextAlign.Center)
                    }
                    if (food.sugar.isNotEmpty()) {
                        Text("Azúcar", color = TextSecondary, fontSize = 10.sp, textAlign = TextAlign.Center)
                        Text(food.sugar, color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 11.sp, textAlign = TextAlign.Center)
                    }
                }
            }

            if (isSelected) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("✓ Seleccionado", color = Color(0xFF16A34A), fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
            }
        }
    }
}
