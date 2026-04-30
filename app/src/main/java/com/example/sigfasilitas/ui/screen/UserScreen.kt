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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.sigfasilitas.BuildConfig
import com.example.sigfasilitas.data.model.Fasilitas
import com.example.sigfasilitas.data.model.User
import com.example.sigfasilitas.ui.viewmodel.LocationUiState
import com.example.sigfasilitas.ui.viewmodel.MainViewModel
import java.net.URLEncoder
import kotlin.math.*

// ─────────────────────────────────────────────
// MODERN COLOR PALETTE (sama dengan MainActivity)
// ─────────────────────────────────────────────
private val BgDarkest    = Color(0xFF050B14)
private val BgSurface    = Color(0xFF0E1625)
private val GlassWhite   = Color(0x1AFFFFFF)   // transparan 10%
private val GlassStrong  = Color(0x2DFFFFFF)   // 18%
private val GlassBorder  = Color(0x33FFFFFF)   // 20%
private val CyanGlow     = Color(0xFF00E5FF)
private val GreenNeon    = Color(0xFF39FF6E)
private val OrangeFire   = Color(0xFFFF6B35)
private val RedAccent    = Color(0xFFFF4444)
private val TextPrimary  = Color(0xFFF0F3FA)
private val TextSecondary= Color(0xFF9AA9C1)
private val TextMuted    = Color(0xFF5C6F8C)

// ─────────────────────────────────────────────
// Hitung jarak (Haversine formula) → km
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
// USER SCREEN (Modern, konsisten dengan MainActivity)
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

    LaunchedEffect(Unit) { viewModel.loadFasilitas() }

    if (navigateUrl != null) {
        BackHandler { navigateUrl = null }
        NavigasiWebView(
            url     = navigateUrl!!,
            onClose = { navigateUrl = null },
        )
        return
    }

    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbar.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    val sorted by remember(uiState.fasilitasList, locationState.latitude, locationState.longitude) {
        derivedStateOf {
            val lat = locationState.latitude
            val lng = locationState.longitude
            if (lat != null && lng != null) {
                uiState.fasilitasList.sortedBy {
                    hitungJarak(lat, lng, it.latitude, it.longitude)
                }
            } else {
                uiState.fasilitasList
            }
        }
    }

    Scaffold(
        snackbarHost   = { SnackbarHost(snackbar) },
        containerColor = BgDarkest,
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(BgDarkest)
        ) {
            LazyColumn(
                modifier        = Modifier.fillMaxSize(),
                contentPadding  = PaddingValues(bottom = 32.dp),
            ) {
                // Header
                item {
                    UserHeaderModern(user = user, onLogout = onLogout)
                }

                // GPS Banner
                item {
                    GpsBannerModern(
                        locationState = locationState,
                        onRequestGps  = onRequestGps,
                    )
                }

                // Judul daftar
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "Fasilitas Terdekat",
                            fontSize   = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color      = TextPrimary,
                            modifier   = Modifier.weight(1f),
                        )
                        if (uiState.fasilitasList.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = GlassWhite,
                                border = BorderStroke(1.dp, GlassBorder),
                            ) {
                                Text(
                                    "${uiState.fasilitasList.size} lokasi",
                                    fontSize = 11.sp,
                                    color    = TextSecondary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }

                if (uiState.isLoading) {
                    item {
                        Box(
                            modifier            = Modifier.fillMaxWidth().padding(40.dp),
                            contentAlignment    = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = CyanGlow)
                        }
                    }
                }

                if (!uiState.isLoading && uiState.fasilitasList.isEmpty()) {
                    item {
                        Box(
                            modifier            = Modifier.fillMaxWidth().padding(40.dp),
                            contentAlignment    = Alignment.Center,
                        ) {
                            Text("Belum ada data fasilitas.", color = TextSecondary)
                        }
                    }
                }

                items(sorted, key = { it.id }) { fasilitas ->
                    FasilitasUserCardModern(
                        fasilitas     = fasilitas,
                        locationState = locationState,
                        onClick       = {
                            val loc = locationState
                            if (loc.latitude == null || loc.longitude == null) return@FasilitasUserCardModern
                            val base = BuildConfig.BASE_URL
                            val nama = URLEncoder.encode(fasilitas.nama, "UTF-8")
                            navigateUrl = "${base}navigate?" +
                                    "fromLat=${loc.latitude}&fromLng=${loc.longitude}" +
                                    "&toLat=${fasilitas.latitude}&toLng=${fasilitas.longitude}" +
                                    "&toNama=$nama"
                        },
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────
// HEADER MODERN (tanpa emoji)
// ─────────────────────────────────────────────
@Composable
fun UserHeaderModern(user: User, onLogout: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = BgSurface.copy(alpha = 0.9f),
        shadowElevation = 4.dp,
        shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(CyanGlow.copy(0.2f), CircleShape)
                    .border(1.dp, CyanGlow.copy(0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Map, contentDescription = "Logo", tint = CyanGlow, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "ELERA User",
                    fontSize   = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color      = TextPrimary,
                )
                Text(
                    user.namaLengkap ?: user.username,
                    fontSize = 12.sp,
                    color    = TextSecondary,
                )
            }
            IconButton(onClick = onLogout) {
                Icon(
                    Icons.Default.ExitToApp,
                    contentDescription = "Logout",
                    tint               = TextSecondary,
                )
            }
        }
    }
}

// ─────────────────────────────────────────────
// GPS BANNER MODERN (konsisten gaya glass)
// ─────────────────────────────────────────────
@Composable
fun GpsBannerModern(
    locationState : LocationUiState,
    onRequestGps  : () -> Unit,
) {
    val hasGps   = locationState.latitude != null
    val isLoading = locationState.isLoadingGps

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue  = 1f,
        targetValue   = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "scale",
    )

    AnimatedContent(
        targetState  = hasGps,
        transitionSpec = { fadeIn(tween(400)) togetherWith fadeOut(tween(400)) },
        label        = "gps_banner",
    ) { gpsOn ->
        if (gpsOn) {
            // GPS AKTIF
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(GlassStrong)
                    .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(GreenNeon.copy(0.2f), CircleShape)
                        .border(1.dp, GreenNeon.copy(0.5f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Default.GpsFixed,
                        contentDescription = null,
                        tint               = GreenNeon,
                        modifier           = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(GreenNeon, CircleShape)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "GPS Aktif",
                            fontSize   = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color      = GreenNeon,
                        )
                    }
                    Text(
                        "Lat: ${String.format("%.5f", locationState.latitude)}",
                        fontSize = 11.sp,
                        color    = TextSecondary,
                    )
                    Text(
                        "Lng: ${String.format("%.5f", locationState.longitude)}",
                        fontSize = 11.sp,
                        color    = TextSecondary,
                    )
                }
                OutlinedButton(
                    onClick  = onRequestGps,
                    colors   = ButtonDefaults.outlinedButtonColors(
                        contentColor = GreenNeon,
                    ),
                    border   = BorderStroke(1.dp, GreenNeon.copy(0.6f)),
                    shape    = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(36.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                ) {
                    Icon(Icons.Default.Refresh, null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Perbarui", fontSize = 11.sp)
                }
            }
        } else {
            // GPS BELUM AKTIF
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(GlassWhite)
                    .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = CyanGlow, modifier = Modifier.size(40.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Mengambil lokasi GPS...", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = CyanGlow)
                    Text("Mohon tunggu sebentar", fontSize = 11.sp, color = TextSecondary)
                } else {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .scale(scale)
                            .background(OrangeFire.copy(0.15f), CircleShape)
                            .border(2.dp, OrangeFire.copy(0.6f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.GpsOff, null, tint = OrangeFire, modifier = Modifier.size(28.dp))
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("GPS Belum Aktif", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Aktifkan GPS untuk melihat jarak ke fasilitas dan menggunakan fitur navigasi rute",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        lineHeight = 18.sp,
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = onRequestGps,
                        colors = ButtonDefaults.buttonColors(containerColor = OrangeFire),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Icon(Icons.Default.MyLocation, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Aktifkan GPS", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                    }
                    if (locationState.errorMessage != null) {
                        Spacer(Modifier.height(8.dp))
                        Text("⚠️ ${locationState.errorMessage}", fontSize = 11.sp, color = RedAccent)
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────
// KARTU FASILITAS USER MODERN
// ─────────────────────────────────────────────
@Composable
fun FasilitasUserCardModern(
    fasilitas     : Fasilitas,
    locationState : LocationUiState,
    onClick       : () -> Unit,
) {
    val (accentColor, emoji, jenisLabel) = when (fasilitas.jenis) {
        "puskesmas" -> Triple(CyanGlow,   "🏥", "Puskesmas")
        "damkar"    -> Triple(OrangeFire, "🚒", "Pemadam Kebakaran")
        "taman"     -> Triple(GreenNeon,  "🌳", "Taman Kota")
        else        -> Triple(TextSecondary, "📍", fasilitas.jenis)
    }

    val hasGps = locationState.latitude != null
    val jarak: Double? = if (hasGps) {
        hitungJarak(
            locationState.latitude!!,
            locationState.longitude!!,
            fasilitas.latitude,
            fasilitas.longitude,
        )
    } else null

    Card(
        onClick   = onClick,
        enabled   = hasGps,
        modifier  = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp),
        shape     = RoundedCornerShape(18.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.Transparent),
        border    = BorderStroke(1.dp, if (hasGps) GlassBorder else GlassBorder.copy(0.5f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (hasGps) GlassWhite else GlassWhite.copy(0.5f), RoundedCornerShape(18.dp))
                .padding(14.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(accentColor.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .border(1.dp, accentColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(emoji, fontSize = 22.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            fasilitas.nama,
                            fontSize   = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color      = if (hasGps) TextPrimary else TextPrimary.copy(0.5f),
                            maxLines   = 1,
                            overflow   = TextOverflow.Ellipsis,
                        )
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = accentColor.copy(alpha = 0.12f),
                        ) {
                            Text(
                                jenisLabel,
                                fontSize   = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color      = accentColor,
                                modifier   = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                        if (!fasilitas.alamat.isNullOrBlank()) {
                            Text(
                                fasilitas.alamat,
                                fontSize = 11.sp,
                                color    = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    if (jarak != null) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = accentColor.copy(alpha = 0.15f),
                            ) {
                                Text(
                                    formatJarak(jarak),
                                    fontSize   = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color      = accentColor,
                                    modifier   = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                            Text("dari sini", fontSize = 9.sp, color = TextMuted, modifier = Modifier.padding(top = 2.dp))
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = GlassBorder)
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${String.format("%.5f", fasilitas.latitude)}, ${String.format("%.5f", fasilitas.longitude)}",
                        fontSize = 10.sp,
                        color    = TextMuted,
                        modifier = Modifier.weight(1f),
                    )
                    if (hasGps) {
                        Surface(
                            shape    = RoundedCornerShape(10.dp),
                            color    = accentColor.copy(alpha = 0.15f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onClick() }
                                .border(1.dp, accentColor.copy(0.3f), RoundedCornerShape(10.dp)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Default.Navigation, null, tint = accentColor, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Lihat Rute", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = accentColor)
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = GlassWhite,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Default.GpsOff, null, tint = TextMuted, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Aktifkan GPS", fontSize = 12.sp, color = TextMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────
// WEBVIEW NAVIGASI (tetap sama, background konsisten)
// ─────────────────────────────────────────────
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun NavigasiWebView(url: String, onClose: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDarkest)
    ) {
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.apply {
                        javaScriptEnabled   = true
                        domStorageEnabled   = true
                        setSupportZoom(true)
                        builtInZoomControls = true
                        displayZoomControls = false
                        @Suppress("DEPRECATION")
                        mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                        allowFileAccess    = true
                        allowContentAccess = true
                        cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
                        userAgentString = "Mozilla/5.0 (Linux; Android 12) AppleWebKit/537.36 " +
                                "(KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
                    }
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view   : WebView,
                            request: android.webkit.WebResourceRequest,
                        ): Boolean = false
                    }
                    loadUrl(url)
                }
            },
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp)
        ) {
            Button(
                onClick   = onClose,
                colors    = ButtonDefaults.buttonColors(
                    containerColor = BgSurface.copy(alpha = 0.9f),
                ),
                shape     = RoundedCornerShape(100.dp),
                border    = BorderStroke(1.dp, GlassBorder),
                elevation = ButtonDefaults.buttonElevation(8.dp),
            ) {
                Icon(Icons.Default.ArrowBack, null, tint = TextPrimary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("Kembali ke Daftar", color = TextPrimary, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}