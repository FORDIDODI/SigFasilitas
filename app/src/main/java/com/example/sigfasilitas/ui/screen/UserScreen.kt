package com.example.sigfasilitas.ui.screen

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.airbnb.lottie.compose.*
import com.example.sigfasilitas.BuildConfig
import com.example.sigfasilitas.data.model.Fasilitas
import com.example.sigfasilitas.data.model.User
import com.example.sigfasilitas.ui.viewmodel.LocationUiState
import com.example.sigfasilitas.ui.viewmodel.MainViewModel
import java.net.URLEncoder
import kotlin.math.*

// ─────────────────────────────────────────────
// MODERN COLOR PALETTE (Light Theme - Web Style)
// ─────────────────────────────────────────────
private val BgDarkest    = Color(0xFFFEFCF5)
private val BgSurface    = Color(0xFFFFFFFF)
private val GlassWhite   = Color(0xCCFFFFFF)
private val GlassStrong  = Color(0xFFF0F2F5)
private val GlassBorder  = Color(0xFFE2E4E8)
private val CyanGlow     = Color(0xFF2B7A4B)
private val GreenNeon    = Color(0xFF2E7D32)
private val OrangeFire   = Color(0xFFD68C3C)
private val RedAccent    = Color(0xFFC44536)
private val TextPrimary  = Color(0xFF1E2A2F)
private val TextSecondary= Color(0xFF5B6E6B)
private val TextMuted    = Color(0xFF8B9E9B)

// ─────────────────────────────────────────────
// Utility Functions
// ─────────────────────────────────────────────
fun hitungJarak(
    lat1: Double, lng1: Double,
    lat2: Double, lng2: Double,
): Double {
    val R    = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLng = Math.toRadians(lng2 - lng1)
    val a    = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLng / 2).pow(2)
    return R * 2 * atan2(sqrt(a), sqrt(1 - a))
}

fun formatJarak(km: Double): String = when {
    km < 1.0  -> "${(km * 1000).toInt()} m"
    km < 10.0 -> String.format("%.1f km", km)
    else      -> "${km.toInt()} km"
}

// ─────────────────────────────────────────────
// USER SCREEN
// ─────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserScreen(
    viewModel    : MainViewModel,
    user         : User,
    onRequestGps : () -> Unit,
    onLogout     : () -> Unit,
) {
    val uiState       by viewModel.uiState.collectAsState()
    val locationState by viewModel.locationState.collectAsState()

    var navigateUrl by remember { mutableStateOf<String?>(null) }
    var selectedFasilitas by remember { mutableStateOf<Fasilitas?>(null) }
    var showRatingDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { 
        viewModel.loadFasilitas() 
        viewModel.loadKecamatan()
    }

    if (navigateUrl != null) {
        BackHandler { navigateUrl = null }
        NavigasiWebView(url = navigateUrl!!, onClose = { navigateUrl = null })
        return
    }

    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let { snackbar.showSnackbar(it); viewModel.clearMessages() }
        uiState.successMessage?.let { snackbar.showSnackbar(it); viewModel.clearMessages() }
    }

    val filteredList by remember(uiState.fasilitasList, uiState.searchQuery, uiState.selectedKecamatanFilter, uiState.selectedRadiusFilter, locationState.latitude, locationState.longitude) {
        derivedStateOf {
            val query = uiState.searchQuery.lowercase()
            val kecFilter = uiState.selectedKecamatanFilter
            val radFilter = uiState.selectedRadiusFilter
            val lat = locationState.latitude
            val lng = locationState.longitude

            var filtered = uiState.fasilitasList.filter {
                it.nama.lowercase().contains(query) &&
                (kecFilter == null || it.kecamatanId == kecFilter)
            }

            if (lat != null && lng != null) {
                if (radFilter != null) {
                    filtered = filtered.filter { hitungJarak(lat, lng, it.latitude, it.longitude) <= radFilter }
                }
                filtered.sortedBy { hitungJarak(lat, lng, it.latitude, it.longitude) }
            } else {
                filtered
            }
        }
    }

    Scaffold(
        snackbarHost   = { SnackbarHost(snackbar) },
        containerColor = BgDarkest,
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).background(BgDarkest)
        ) {
            UserTopHeader(user, onLogout)
            GpsBannerModern(locationState, onRequestGps)

            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.onSearchQueryChanged(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Cari fasilitas...", color = TextMuted) },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = CyanGlow) },
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanGlow,
                        unfocusedBorderColor = GlassBorder,
                        focusedContainerColor = BgSurface,
                        unfocusedContainerColor = BgSurface,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                
                Spacer(Modifier.height(8.dp))
                
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = uiState.selectedKecamatanFilter == null,
                            onClick = { viewModel.onKecamatanFilterChanged(null) },
                            label = { Text("Semua") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyanGlow.copy(0.1f), selectedLabelColor = CyanGlow),
                            border = FilterChipDefaults.filterChipBorder(enabled = true, selected = uiState.selectedKecamatanFilter == null, borderColor = GlassBorder)
                        )
                    }
                    items(uiState.kecamatanList) { kec ->
                        FilterChip(
                            selected = uiState.selectedKecamatanFilter == kec.id,
                            onClick = { viewModel.onKecamatanFilterChanged(kec.id) },
                            label = { Text(kec.nama) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyanGlow.copy(0.1f), selectedLabelColor = CyanGlow),
                            border = FilterChipDefaults.filterChipBorder(enabled = true, selected = uiState.selectedKecamatanFilter == kec.id, borderColor = GlassBorder)
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))
                
                // RADIUS FILTER (Hanya muncul jika GPS aktif)
                if (locationState.latitude != null) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = uiState.selectedRadiusFilter == null,
                                onClick = { viewModel.onRadiusFilterChanged(null) },
                                label = { Text("Semua Jarak", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = OrangeFire.copy(0.1f), selectedLabelColor = OrangeFire),
                                border = FilterChipDefaults.filterChipBorder(enabled = true, selected = uiState.selectedRadiusFilter == null, borderColor = OrangeFire.copy(0.3f))
                            )
                        }
                        listOf(1.0f, 2.0f, 5.0f, 10.0f).forEach { radius ->
                            item {
                                FilterChip(
                                    selected = uiState.selectedRadiusFilter == radius,
                                    onClick = { viewModel.onRadiusFilterChanged(radius) },
                                    label = { Text("${radius.toInt()} km", fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = OrangeFire.copy(0.1f), selectedLabelColor = OrangeFire),
                                    border = FilterChipDefaults.filterChipBorder(enabled = true, selected = uiState.selectedRadiusFilter == radius, borderColor = OrangeFire.copy(0.3f))
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.isLoading && uiState.fasilitasList.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = CyanGlow)
                }
            } else {
                LazyColumn(
                    modifier        = Modifier.fillMaxSize(),
                    contentPadding  = PaddingValues(bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (filteredList.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(top = 80.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.LocationOff, null, tint = TextMuted, modifier = Modifier.size(64.dp))
                                Spacer(Modifier.height(16.dp))
                                Text("Tidak ada fasilitas ditemukan", color = TextSecondary, fontWeight = FontWeight.Medium)
                                Text("Coba ubah filter atau pencarian Anda", color = TextMuted, fontSize = 12.sp)
                            }
                        }
                    } else {
                        items(filteredList, key = { it.id }) { fas ->
                            FasilitasUserCardModern(
                                fasilitas     = fas,
                                locationState = locationState,
                                onClick       = { selectedFasilitas = fas }
                            )
                        }
                    }
                }
            }
        }
    }

    if (selectedFasilitas != null) {
        val sheetState = rememberModalBottomSheetState()
        ModalBottomSheet(
            onDismissRequest = { selectedFasilitas = null },
            sheetState = sheetState,
            containerColor = BgSurface,
            dragHandle = { BottomSheetDefaults.DragHandle(color = GlassBorder) }
        ) {
            FasilitasDetailSheet(
                fasilitas = selectedFasilitas!!,
                viewModel = viewModel,
                locationState = locationState,
                onNavigate = {
                    val loc = locationState
                    if (loc.latitude != null && loc.longitude != null) {
                        val base = BuildConfig.BASE_URL
                        val nama = URLEncoder.encode(selectedFasilitas!!.nama, "UTF-8")
                        navigateUrl = "${base}navigate?" +
                                "fromLat=${loc.latitude}&fromLng=${loc.longitude}" +
                                "&toLat=${selectedFasilitas!!.latitude}&toLng=${selectedFasilitas!!.longitude}" +
                                "&toNama=$nama"
                    }
                },
                onAddReview = { showRatingDialog = true }
            )
        }
    }

    if (showRatingDialog && selectedFasilitas != null) {
        RatingDialog(
            onDismiss = { showRatingDialog = false },
            onSubmit = { rating, ulasan ->
                viewModel.submitRating(selectedFasilitas!!.id, user.namaLengkap ?: user.username, rating, ulasan) {
                    showRatingDialog = false
                    viewModel.loadFasilitas()
                }
            }
        )
    }
}

@Composable
fun UserTopHeader(user: User?, onLogout: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(shape = CircleShape, color = CyanGlow.copy(0.1f), modifier = Modifier.size(50.dp)) {
            Icon(Icons.Default.Map, null, tint = CyanGlow, modifier = Modifier.padding(12.dp))
        }
        
        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Medan GIS Hybrid", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPrimary, textAlign = TextAlign.Center)
            Text("Halo, ${user?.namaLengkap ?: user?.username ?: "Pengguna"}", fontSize = 12.sp, color = TextSecondary, textAlign = TextAlign.Center)
        }
        
        IconButton(onClick = onLogout) {
            Icon(Icons.Default.ExitToApp, null, tint = TextSecondary)
        }
    }
}

@Composable
fun FasilitasDetailSheet(
    fasilitas: Fasilitas,
    viewModel: MainViewModel,
    locationState: LocationUiState,
    onNavigate: () -> Unit,
    onAddReview: () -> Unit
) {
    var ratings by remember { mutableStateOf<List<com.example.sigfasilitas.data.model.Rating>>(emptyList()) }
    var isLoadingRatings by remember { mutableStateOf(true) }

    LaunchedEffect(fasilitas.id) {
        viewModel.getRatings(fasilitas.id) { res ->
            if (res != null) ratings = res.data
            isLoadingRatings = false
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(80.dp).clip(RoundedCornerShape(16.dp)).background(GlassStrong)) {
                if (!fasilitas.fotoUrl.isNullOrBlank()) {
                    AsyncImage(model = fasilitas.fotoUrl, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    val emoji = when(fasilitas.jenis.lowercase()) { "puskesmas" -> "🏥"; "damkar" -> "🚒"; "taman" -> "🌳"; else -> "📍" }
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(emoji, fontSize = 32.sp) }
                }
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(fasilitas.nama, style = MaterialTheme.typography.titleLarge, color = TextPrimary, fontWeight = FontWeight.Bold)
                Text(fasilitas.jenis.replaceFirstChar { it.uppercase() }, color = CyanGlow, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, null, tint = Color(0xFFFFD700), modifier = Modifier.size(16.dp))
                    Text(" ${if(fasilitas.avgRating != null) String.format("%.1f", fasilitas.avgRating) else "0.0"} (${fasilitas.totalUlasan} ulasan)", color = TextSecondary, fontSize = 12.sp)
                }
            }
        }

        HorizontalDivider(color = GlassBorder.copy(0.5f))
        Text(fasilitas.alamat ?: "Alamat tidak tersedia", color = TextSecondary, fontSize = 14.sp)

        Button(
            onClick = onNavigate,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CyanGlow),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Directions, null)
            Spacer(Modifier.width(8.dp))
            Text("Mulai Navigasi Rute")
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Ulasan Pengguna", fontWeight = FontWeight.Bold, color = TextPrimary)
            TextButton(onClick = onAddReview) {
                Text("+ Beri Ulasan", color = CyanGlow)
            }
        }

        if (isLoadingRatings) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally), color = CyanGlow)
        } else if (ratings.isEmpty()) {
            Text("Belum ada ulasan untuk tempat ini.", color = TextMuted, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        } else {
            ratings.forEach { rating ->
                Column(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(rating.namaPengguna, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp)
                        Spacer(Modifier.width(8.dp))
                        repeat(rating.rating) { Icon(Icons.Default.Star, null, tint = Color(0xFFFFD700), modifier = Modifier.size(10.dp)) }
                    }
                    Text(rating.ulasan ?: "", color = TextSecondary, fontSize = 12.sp)
                    Text(rating.createdAt, color = TextMuted, fontSize = 10.sp)
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = GlassBorder.copy(0.2f))
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun RatingDialog(onDismiss: () -> Unit, onSubmit: (Int, String) -> Unit) {
    var rating by remember { mutableIntStateOf(5) }
    var ulasan by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgSurface,
        title = { Text("Beri Ulasan", color = TextPrimary) },
        text = {
            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    repeat(5) { index ->
                        IconButton(onClick = { rating = index + 1 }) {
                            Icon(
                                imageVector = if (index < rating) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = null,
                                tint = if (index < rating) Color(0xFFFFD700) else TextMuted
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = ulasan,
                    onValueChange = { ulasan = it },
                    placeholder = { Text("Tulis pendapatmu...") },
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyanGlow, unfocusedTextColor = TextPrimary, focusedTextColor = TextPrimary)
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSubmit(rating, ulasan) }, colors = ButtonDefaults.buttonColors(containerColor = CyanGlow)) {
                Text("Kirim")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = TextSecondary) }
        }
    )
}

@Composable
fun GpsBannerModern(locationState: LocationUiState, onRequestGps: () -> Unit) {
    val hasGps = locationState.latitude != null
    val isLoading = locationState.isLoadingGps
    
    if (!hasGps) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = OrangeFire.copy(0.1f)),
            border = BorderStroke(1.dp, OrangeFire.copy(0.3f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(24.dp), 
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                val composition by rememberLottieComposition(LottieCompositionSpec.Url("https://assets10.lottiefiles.com/packages/lf20_m6cuL6.json"))
                LottieAnimation(
                    composition = composition,
                    iterations = LottieConstants.IterateForever,
                    modifier = Modifier.size(100.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text("GPS Belum Aktif", fontWeight = FontWeight.ExtraBold, color = OrangeFire, fontSize = 18.sp, textAlign = TextAlign.Center)
                Text("Aktifkan GPS untuk melihat jarak dan rute ke fasilitas terdekat", fontSize = 13.sp, textAlign = TextAlign.Center, color = TextSecondary)
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onRequestGps, 
                    colors = ButtonDefaults.buttonColors(containerColor = OrangeFire),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    if (isLoading) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    else Text("Aktifkan Sekarang", fontWeight = FontWeight.Bold)
                }
            }
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(14.dp)).background(GreenNeon.copy(0.08f)).border(1.dp, GreenNeon.copy(0.3f), RoundedCornerShape(14.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.GpsFixed, null, tint = GreenNeon, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("GPS Aktif", color = GreenNeon, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("${String.format("%.5f", locationState.latitude)}, ${String.format("%.5f", locationState.longitude)}", color = TextSecondary, fontSize = 10.sp)
            }
        }
    }
}

@Composable
fun FasilitasUserCardModern(fasilitas: Fasilitas, locationState: LocationUiState, onClick: () -> Unit) {
    val accentColor = when (fasilitas.jenis.lowercase()) {
        "puskesmas" -> CyanGlow
        "damkar" -> OrangeFire
        "taman" -> GreenNeon
        else -> CyanGlow
    }
    
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = BgSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(54.dp).clip(RoundedCornerShape(12.dp)).background(accentColor.copy(0.1f))) {
                if (!fasilitas.fotoUrl.isNullOrBlank()) {
                    AsyncImage(model = fasilitas.fotoUrl, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    val emoji = when(fasilitas.jenis.lowercase()) { "puskesmas" -> "🏥"; "damkar" -> "🚒"; "taman" -> "🌳"; else -> "📍" }
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(emoji, fontSize = 24.sp) }
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(fasilitas.nama, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(fasilitas.jenis.replaceFirstChar { it.uppercase() }, fontSize = 11.sp, color = accentColor)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Default.Star, null, tint = Color(0xFFFFD700), modifier = Modifier.size(12.dp))
                    Text(" ${if(fasilitas.avgRating != null) String.format("%.1f", fasilitas.avgRating) else "0.0"}", fontSize = 11.sp, color = TextSecondary)
                }
                if (locationState.latitude != null && locationState.longitude != null) {
                    val d = hitungJarak(locationState.latitude!!, locationState.longitude!!, fasilitas.latitude, fasilitas.longitude)
                    Text(formatJarak(d), fontSize = 10.sp, color = TextMuted)
                }
            }
            Icon(Icons.Default.ChevronRight, null, tint = GlassBorder)
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun NavigasiWebView(url: String, onClose: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(BgDarkest)) {
        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    webViewClient = WebViewClient()
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    loadUrl(url)
                }
            },
            modifier = Modifier.fillMaxSize()
        )
        IconButton(
            onClick = onClose,
            modifier = Modifier.padding(16.dp).align(Alignment.TopEnd).background(Color.Black.copy(alpha = 0.5f), CircleShape)
        ) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
        }
    }
}