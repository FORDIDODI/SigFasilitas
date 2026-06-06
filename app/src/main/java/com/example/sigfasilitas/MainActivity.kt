package com.example.sigfasilitas

import android.Manifest
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.sigfasilitas.data.model.Fasilitas
import com.example.sigfasilitas.ui.screen.UserScreen
import com.example.sigfasilitas.ui.viewmodel.LocationUiState
import com.example.sigfasilitas.ui.viewmodel.MainViewModel

// ─────────────────────────────────────────────
// MODERN COLOR PALETTE (Light Theme - Web Style)
// ─────────────────────────────────────────────
val BgDarkest    = Color(0xFFFEFCF5)
val BgSurface    = Color(0xFFFFFFFF)
val BgElevated   = Color(0xFFF7F8FA)
val GlassWhite   = Color(0xCCFFFFFF)
val GlassStrong  = Color(0xFFF0F2F5)
val GlassBorder  = Color(0xFFE2E4E8)
val CyanGlow     = Color(0xFF2B7A4B)
val CyanSoft     = Color(0xFF4CAF50)
val GreenNeon    = Color(0xFF2E7D32)
val OrangeFire   = Color(0xFFD68C3C)
val PurpleAccent = Color(0xFFC44536)
val TextPrimary  = Color(0xFF1E2A2F)
val TextSecondary= Color(0xFF5B6E6B)
val TextMuted    = Color(0xFF8B9E9B)

// ─────────────────────────────────────────────
// MAIN ACTIVITY
// ─────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) viewModel.fetchLocation()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SigModernTheme {
                val authState by viewModel.authState.collectAsState()
                AnimatedContent(
                    targetState = authState.user,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(200))
                    },
                    label = "screen_transition"
                ) { user ->
                    if (user == null) {
                        LoginScreenModern(
                            viewModel    = viewModel,
                            onLoginClick = { u, p -> viewModel.login(u, p) }
                        )
                    } else {
                        if (user.role == "admin") {
                            AdminScreenModern(
                                viewModel    = viewModel,
                                user         = user,
                                onRequestGps = { requestLocationPermission() },
                                onLogout     = { viewModel.logout() },
                            )
                        } else {
                            UserScreen(
                                viewModel = viewModel,
                                user      = user,
                                onRequestGps = { requestLocationPermission() },
                                onLogout  = { viewModel.logout() },
                            )
                        }
                    }
                }
            }
        }
    }

    private fun requestLocationPermission() {
        permissionLauncher.launch(arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ))
    }
}

// ─────────────────────────────────────────────
// MODERN THEME
// ─────────────────────────────────────────────
@Composable
fun SigModernTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary      = CyanGlow,
            secondary    = GreenNeon,
            tertiary     = OrangeFire,
            background   = BgDarkest,
            surface      = BgSurface,
            onBackground = TextPrimary,
            onSurface    = TextPrimary,
            outline      = GlassBorder
        )
    } else {
        lightColorScheme(
            primary      = CyanGlow,
            secondary    = GreenNeon,
            tertiary     = OrangeFire,
            background   = Color(0xFFFEFCF5),
            surface      = Color.White,
            onBackground = Color(0xFF1E2A2F),
            onSurface    = Color(0xFF1E2A2F),
            outline      = Color(0xFFE9E4DC)
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(
            headlineLarge = androidx.compose.ui.text.TextStyle(
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp
            ),
            titleLarge = androidx.compose.ui.text.TextStyle(
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.sp
            ),
            bodyMedium = androidx.compose.ui.text.TextStyle(
                fontSize = 13.sp,
                letterSpacing = 0.2.sp
            )
        ),
        content = content
    )
}

// ─────────────────────────────────────────────
// GLASS CARD WITH GRADIENT BORDER
// ─────────────────────────────────────────────
@Composable
fun ModernGlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    gradientBorder: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderBrush = if (gradientBorder) {
        Brush.horizontalGradient(listOf(CyanGlow.copy(0.6f), GreenNeon.copy(0.6f)))
    } else {
        Brush.verticalGradient(listOf(GlassBorder, GlassBorder.copy(0.3f)))
    }

    val baseModifier = modifier
        .clip(RoundedCornerShape(20.dp))
        .background(GlassWhite, RoundedCornerShape(20.dp))
        .border(width = 1.dp, brush = borderBrush, shape = RoundedCornerShape(20.dp))

    val finalModifier = if (onClick != null) baseModifier.clickable { onClick() } else baseModifier

    Column(modifier = finalModifier.padding(20.dp)) {
        content()
    }
}

// ─────────────────────────────────────────────
// LOGIN SCREEN MODERN (dengan nama ELERA)
// ─────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreenModern(viewModel: MainViewModel, onLoginClick: (String, String) -> Unit) {
    val authState by viewModel.authState.collectAsState()
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(authState.errorMessage) {
        authState.errorMessage?.let {
            snackbar.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = BgDarkest
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF1A2A4A), BgDarkest),
                        radius = 1200f,
                        center = Offset(300f, 200f)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            // Animated background circles
            val infiniteTransition = rememberInfiniteTransition()
            val offsetX by infiniteTransition.animateFloat(
                initialValue = -100f, targetValue = 100f,
                animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing))
            )
            val offsetY by infiniteTransition.animateFloat(
                initialValue = -50f, targetValue = 150f,
                animationSpec = infiniteRepeatable(tween(10000, easing = LinearEasing))
            )
            Box(
                modifier = Modifier
                    .size(400.dp)
                    .offset(x = offsetX.dp, y = offsetY.dp)
                    .background(CyanGlow.copy(0.05f), CircleShape)
                    .blur(80.dp)
            )
            Box(
                modifier = Modifier
                    .size(300.dp)
                    .offset(x = 120.dp, y = (-150).dp)
                    .background(PurpleAccent.copy(0.05f), CircleShape)
                    .blur(70.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Logo dengan ikon vektor
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .shadow(12.dp, CircleShape, spotColor = CyanGlow.copy(0.4f))
                        .background(CyanGlow.copy(0.15f), CircleShape)
                        .border(1.5.dp, CyanGlow.copy(0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Map, contentDescription = "Logo", tint = CyanGlow, modifier = Modifier.size(40.dp))
                }
                Spacer(Modifier.height(24.dp))
                Text(
                    "ELERA",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
                Text(
                    "Efisien • Location • Easy Access • Responsive • Access Layanan",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    letterSpacing = 0.4.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(Modifier.height(48.dp))

                // Login Form Card
                ModernGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    gradientBorder = true
                ) {
                    Text(
                        "Selamat Datang",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Masuk untuk melanjutkan",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(24.dp))

                    ModernTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = "Username",
                        leadingIcon = Icons.Default.Person,
                        placeholder = "admin / user1"
                    )
                    Spacer(Modifier.height(16.dp))
                    ModernTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = "Password",
                        leadingIcon = Icons.Default.Lock,
                        placeholder = "••••••••",
                        isPassword = true,
                        showPassword = showPassword,
                        onTogglePassword = { showPassword = !showPassword }
                    )
                    Spacer(Modifier.height(28.dp))

                    Button(
                        onClick = { onLoginClick(username, password) },
                        enabled = username.isNotBlank() && password.isNotBlank() && !authState.isLoading,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyanGlow,
                            disabledContainerColor = CyanGlow.copy(0.4f)
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (authState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = BgDarkest,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Masuk", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BgDarkest)
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

// ─────────────────────────────────────────────
// MODERN TEXT FIELD
// ─────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModernTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: ImageVector,
    placeholder: String = "",
    isPassword: Boolean = false,
    showPassword: Boolean = false,
    onTogglePassword: (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = TextSecondary, fontSize = 12.sp) },
        placeholder = { Text(placeholder, color = TextMuted, fontSize = 13.sp) },
        leadingIcon = { Icon(leadingIcon, null, tint = CyanGlow, modifier = Modifier.size(20.dp)) },
        trailingIcon = if (isPassword) {
            {
                IconButton(onClick = { onTogglePassword?.invoke() }) {
                    Icon(
                        if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        null, tint = TextSecondary
                    )
                }
            }
        } else null,
        visualTransformation = if (isPassword && !showPassword) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = if (isPassword) KeyboardOptions(keyboardType = KeyboardType.Password) else KeyboardOptions.Default,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CyanGlow,
            unfocusedBorderColor = GlassBorder,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = CyanGlow,
            focusedContainerColor = GlassStrong,
            unfocusedContainerColor = GlassWhite
        ),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        singleLine = true
    )
}

// ─────────────────────────────────────────────
// ADMIN SCREEN MODERN
// ─────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreenModern(
    viewModel: MainViewModel,
    user: com.example.sigfasilitas.data.model.User,
    onRequestGps: () -> Unit,
    onLogout: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val locationState by viewModel.locationState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { snackbar.showSnackbar(it); viewModel.clearMessages() }
    }
    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let { snackbar.showSnackbar(it); viewModel.clearMessages() }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = BgDarkest,
        topBar = {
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
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin", tint = CyanGlow, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Admin Dashboard", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(user.namaLengkap ?: user.username, fontSize = 12.sp, color = TextSecondary)
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, null, tint = TextSecondary)
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = BgSurface.copy(alpha = 0.95f),
                shadowElevation = 8.dp,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ModernTabItem(
                        icon = Icons.Default.Dashboard,
                        label = "Beranda",
                        selected = selectedTab == 0,
                        onClick = { 
                            selectedTab = 0
                            viewModel.fetchStats()
                        }
                    )
                    ModernTabItem(
                        icon = Icons.Default.List,
                        label = "Daftar",
                        selected = selectedTab == 1,
                        onClick = { 
                            selectedTab = 1
                            viewModel.setEditingFasilitas(null)
                            viewModel.loadFasilitas() 
                        }
                    )
                    ModernTabItem(
                        icon = if (uiState.editingFasilitas != null) Icons.Default.Edit else Icons.Default.AddCircle,
                        label = if (uiState.editingFasilitas != null) "Edit" else "Kelola",
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 }
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(BgDarkest)
        ) {
            when (selectedTab) {
                0 -> ModernDashboard(viewModel)
                1 -> AdminFasilitasList(
                    list = uiState.fasilitasList, 
                    isLoading = uiState.isLoading,
                    searchQuery = uiState.searchQuery,
                    onSearchChange = { viewModel.onSearchQueryChanged(it) },
                    onEdit = { fas ->
                        viewModel.setEditingFasilitas(fas)
                        selectedTab = 2
                    },
                    onDelete = { fas ->
                        viewModel.deleteFasilitas(fas.id)
                    }
                )
                2 -> ModernAddFasilitas(viewModel, locationState, onRequestGps)
            }
        }
    }
}

@Composable
fun ModernDashboard(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    
    LaunchedEffect(Unit) {
        viewModel.fetchStats()
    }

    if (uiState.isLoading && uiState.statsData == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = CyanGlow)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            Text("Ringkasan Data", style = MaterialTheme.typography.headlineMedium, color = TextPrimary, fontWeight = FontWeight.ExtraBold)
            Text("Pantau persebaran fasilitas di Kota Medan", fontSize = 14.sp, color = TextSecondary)
        }

        // STATS CARDS
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val stats = uiState.statsData
                val totalPuskesmas = stats?.byJenis?.find { it.jenis == "puskesmas" }?.total ?: 0
                val totalDamkar = stats?.byJenis?.find { it.jenis == "damkar" }?.total ?: 0
                val totalTaman = stats?.byJenis?.find { it.jenis == "taman" }?.total ?: 0

                StatCard(Modifier.weight(1f), "🏥", "Puskesmas", totalPuskesmas.toString(), CyanGlow)
                StatCard(Modifier.weight(1f), "🚒", "Damkar", totalDamkar.toString(), OrangeFire)
                StatCard(Modifier.weight(1f), "🌳", "Taman", totalTaman.toString(), GreenNeon)
            }
        }

        // TOP KECAMATAN
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = BgSurface),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("Top Kecamatan", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 16.sp)
                    Spacer(Modifier.height(12.dp))
                    
                    uiState.statsData?.topKecamatan?.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${index + 1}", color = CyanGlow, fontWeight = FontWeight.Bold, modifier = Modifier.width(24.dp))
                            Text(item.kecamatan, color = TextPrimary, modifier = Modifier.weight(1f))
                            Text("${item.total} Fasilitas", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // CHART SECTION
        item {
            uiState.statsData?.let {
                StatChartCard(it)
            }
        }
    }
}

@Composable
fun StatCard(modifier: Modifier, emoji: String, label: String, value: String, color: Color) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = BgSurface),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(color.copy(0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 20.sp)
            }
            Spacer(Modifier.height(8.dp))
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
            Text(label, fontSize = 10.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun AdminFasilitasList(
    list: List<Fasilitas>, 
    isLoading: Boolean, 
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onEdit: (Fasilitas) -> Unit, 
    onDelete: (Fasilitas) -> Unit
) {
    val filteredList = remember(list, searchQuery) {
        list.filter { it.nama.contains(searchQuery, ignoreCase = true) }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // SEARCH BAR
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            placeholder = { Text("Cari nama fasilitas...", color = TextMuted) },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = CyanGlow) },
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyanGlow,
                unfocusedBorderColor = GlassBorder,
                focusedContainerColor = BgSurface,
                unfocusedContainerColor = BgSurface
            )
        )

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = CyanGlow, strokeWidth = 3.dp)
            }
        } else if (filteredList.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.SearchOff, null, tint = TextMuted, modifier = Modifier.size(64.dp))
                Spacer(Modifier.height(16.dp))
                Text(
                    if (searchQuery.isBlank()) "Belum ada fasilitas" else "Tidak ada hasil pencarian", 
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filteredList, key = { it.id }) { fasilitas ->
                    AdminFasilitasCard(
                        fasilitas = fasilitas,
                        onEdit = { onEdit(fasilitas) },
                        onDelete = { onDelete(fasilitas) }
                    )
                }
            }
        }
    }
}

@Composable
fun ModernTabItem(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    val color = if (selected) CyanGlow else TextSecondary
    val bg = if (selected) CyanGlow.copy(0.15f) else Color.Transparent
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(4.dp))
        Text(label, fontSize = 12.sp, color = color, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
fun ModernFasilitasList(list: List<Fasilitas>, isLoading: Boolean) {
    if (isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = CyanGlow, strokeWidth = 3.dp)
        }
        return
    }
    if (list.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Belum ada fasilitas", color = TextSecondary)
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        items(list, key = { it.id }) { fasilitas ->
            ModernFasilitasCard(fasilitas)
        }
    }
}

@Composable
fun AdminFasilitasCard(fasilitas: Fasilitas, onEdit: () -> Unit, onDelete: () -> Unit) {
    val accentColor = when (fasilitas.jenis.lowercase()) {
        "puskesmas" -> CyanGlow
        "damkar" -> OrangeFire
        "taman" -> GreenNeon
        else -> CyanGlow
    }
    val emoji = when (fasilitas.jenis.lowercase()) {
        "puskesmas" -> "🏥"
        "damkar" -> "🚒"
        "taman" -> "🌳"
        else -> "📍"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(BgSurface)
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(accentColor.copy(0.1f)),
            contentAlignment = Alignment.Center
        ) {
            if (!fasilitas.fotoUrl.isNullOrBlank()) {
                AsyncImage(model = fasilitas.fotoUrl, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
            } else {
                Text(emoji, fontSize = 26.sp)
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(fasilitas.nama, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(fasilitas.jenis.replaceFirstChar { it.uppercase() }, fontSize = 12.sp, color = accentColor)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Default.Star, null, tint = Color(0xFFFFD700), modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(2.dp))
                Text(if (fasilitas.avgRating != null) String.format("%.1f", fasilitas.avgRating) else "0.0", fontSize = 12.sp, color = TextSecondary)
            }
            Text(fasilitas.alamat ?: "", fontSize = 11.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Row {
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, "Edit", tint = CyanGlow, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, "Hapus", tint = PurpleAccent, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun ModernFasilitasCard(fasilitas: Fasilitas) {
    val accentColor = when (fasilitas.jenis.lowercase()) {
        "puskesmas" -> CyanGlow
        "damkar" -> OrangeFire
        "taman" -> GreenNeon
        else -> CyanGlow
    }
    val emoji = when (fasilitas.jenis.lowercase()) {
        "puskesmas" -> "🏥"
        "damkar" -> "🚒"
        "taman" -> "🌳"
        else -> "📍"
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(BgSurface)
            .border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(accentColor.copy(0.1f)),
            contentAlignment = Alignment.Center
        ) {
            if (!fasilitas.fotoUrl.isNullOrBlank()) {
                AsyncImage(model = fasilitas.fotoUrl, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
            } else {
                Text(emoji, fontSize = 26.sp)
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(fasilitas.nama, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(fasilitas.jenis.replaceFirstChar { it.uppercase() }, fontSize = 12.sp, color = accentColor)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Default.Star, null, tint = Color(0xFFFFD700), modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(2.dp))
                Text(if (fasilitas.avgRating != null) String.format("%.1f", fasilitas.avgRating) else "0.0", fontSize = 12.sp, color = TextSecondary)
            }
            Text(fasilitas.alamat ?: "", fontSize = 11.sp, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

// ─────────────────────────────────────────────
// TAMBAH FASILITAS
// ─────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModernAddFasilitas(viewModel: MainViewModel, locationState: LocationUiState, onRequestGps: () -> Unit) {
    val uiState by viewModel.uiState.collectAsState()
    val editingFasilitas = uiState.editingFasilitas

    var nama by remember(editingFasilitas) { mutableStateOf(editingFasilitas?.nama ?: "") }
    var alamat by remember(editingFasilitas) { mutableStateOf(editingFasilitas?.alamat ?: "") }
    var jenis by remember(editingFasilitas) { mutableStateOf(editingFasilitas?.jenis ?: "puskesmas") }
    var selectedKecamatanId by remember(editingFasilitas) { mutableIntStateOf(editingFasilitas?.kecamatanId ?: -1) }
    
    var showDropdown by remember { mutableStateOf(false) }
    var showKecamatanDropdown by remember { mutableStateOf(false) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? -> selectedImageUri = uri }

    val jenisList = listOf("puskesmas" to "🏥 Puskesmas", "damkar" to "🚒 Pemadam Kebakaran", "taman" to "🌳 Taman")
    
    LaunchedEffect(Unit) {
        if (uiState.kecamatanList.isEmpty()) viewModel.loadKecamatan()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            Text(
                if (editingFasilitas != null) "Edit Fasilitas" else "Tambah Fasilitas", 
                style = MaterialTheme.typography.headlineLarge, 
                color = TextPrimary
            )
            Text(
                if (editingFasilitas != null) "Perbarui data fasilitas ini" else "Isi data dan tentukan lokasi GPS", 
                fontSize = 13.sp, color = TextSecondary
            )
        }
        item {
            ModernTextField(
                value = nama,
                onValueChange = { nama = it },
                label = "Nama Fasilitas",
                leadingIcon = Icons.Default.Home,
                placeholder = "Contoh: Puskesmas Melati"
            )
        }
        item {
            Column {
                Text("Jenis Fasilitas", fontSize = 12.sp, color = TextSecondary, modifier = Modifier.padding(bottom = 6.dp))
                ExposedDropdownMenuBox(
                    expanded = showDropdown,
                    onExpandedChange = { showDropdown = it }
                ) {
                    OutlinedTextField(
                        value = jenisList.find { it.first == jenis }?.second ?: "Pilih Jenis",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(showDropdown) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanGlow,
                            unfocusedBorderColor = GlassBorder,
                            focusedContainerColor = GlassStrong,
                            unfocusedContainerColor = GlassWhite
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = showDropdown,
                        onDismissRequest = { showDropdown = false },
                        modifier = Modifier.background(BgElevated)
                    ) {
                        jenisList.forEach { (v, l) ->
                            DropdownMenuItem(
                                text = { Text(l, color = TextPrimary) },
                                onClick = { jenis = v; showDropdown = false }
                            )
                        }
                    }
                }
            }
        }
        item {
            Column {
                Text("Kecamatan", fontSize = 12.sp, color = TextSecondary, modifier = Modifier.padding(bottom = 6.dp))
                ExposedDropdownMenuBox(
                    expanded = showKecamatanDropdown,
                    onExpandedChange = { showKecamatanDropdown = it }
                ) {
                    val selectedKec = uiState.kecamatanList.find { it.id == selectedKecamatanId }
                    OutlinedTextField(
                        value = selectedKec?.nama ?: "Pilih Kecamatan",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(showKecamatanDropdown) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanGlow,
                            unfocusedBorderColor = GlassBorder,
                            focusedContainerColor = GlassStrong,
                            unfocusedContainerColor = GlassWhite
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = showKecamatanDropdown,
                        onDismissRequest = { showKecamatanDropdown = false },
                        modifier = Modifier.background(BgElevated)
                    ) {
                        uiState.kecamatanList.forEach { kec ->
                            DropdownMenuItem(
                                text = { Text(kec.nama, color = TextPrimary) },
                                onClick = { 
                                    selectedKecamatanId = kec.id
                                    showKecamatanDropdown = false 
                                }
                            )
                        }
                    }
                }
            }
        }
        item {
            ModernTextField(
                value = alamat,
                onValueChange = { alamat = it },
                label = "Alamat",
                leadingIcon = Icons.Default.LocationOn,
                placeholder = "Jl. ...",
                isPassword = false
            )
        }
        item {
            // Jika sedang edit, biarkan pakai koordinat lama jika GPS card belum ditekan
            ModernGpsCard(locationState, onRequestGps)
            if (editingFasilitas != null && locationState.latitude == null) {
                Text(
                    "Koordinat lama: ${editingFasilitas.latitude}, ${editingFasilitas.longitude}", 
                    fontSize = 10.sp, color = TextMuted, modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
        item {
            Column {
                Text("Foto Fasilitas", fontSize = 12.sp, color = TextSecondary, modifier = Modifier.padding(bottom = 6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(GlassWhite)
                        .border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
                        .clickable { imagePicker.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    val displayImage = selectedImageUri ?: editingFasilitas?.fotoUrl
                    if (displayImage != null) {
                        AsyncImage(
                            model = displayImage,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                        )
                        // Overlay untuk ganti foto
                        Box(
                            Modifier.fillMaxSize().background(Color.Black.copy(0.3f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Edit, null, tint = Color.White)
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AddPhotoAlternate, null, tint = CyanGlow, modifier = Modifier.size(40.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("Klik untuk pilih foto", color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
        item {
            Button(
                onClick = {
                    val latToUse = locationState.latitude ?: editingFasilitas?.latitude ?: 0.0
                    val lngToUse = locationState.longitude ?: editingFasilitas?.longitude ?: 0.0

                    if (selectedImageUri != null) {
                        viewModel.uploadImageToSupabase(selectedImageUri!!) { url ->
                            if (url != null) {
                                if (editingFasilitas != null) {
                                    viewModel.updateFasilitas(editingFasilitas.id, nama, jenis, alamat, selectedKecamatanId, latToUse, lngToUse, url) {
                                        viewModel.setEditingFasilitas(null)
                                    }
                                } else {
                                    viewModel.createFasilitas(nama, jenis, alamat, selectedKecamatanId, url) { 
                                        nama = ""; alamat = ""; selectedKecamatanId = -1; selectedImageUri = null
                                    }
                                }
                            }
                        }
                    } else {
                        if (editingFasilitas != null) {
                            viewModel.updateFasilitas(editingFasilitas.id, nama, jenis, alamat, selectedKecamatanId, latToUse, lngToUse, editingFasilitas.fotoUrl) {
                                viewModel.setEditingFasilitas(null)
                            }
                        } else {
                            viewModel.createFasilitas(nama, jenis, alamat, selectedKecamatanId) { 
                                nama = ""; alamat = ""; selectedKecamatanId = -1 
                            }
                        }
                    }
                },
                enabled = nama.isNotBlank() && selectedKecamatanId != -1 && (locationState.latitude != null || editingFasilitas != null) && !uiState.isLoading,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CyanGlow),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(Modifier.size(22.dp), color = BgDarkest, strokeWidth = 2.dp)
                } else {
                    Icon(if (editingFasilitas != null) Icons.Default.Save else Icons.Default.Add, null, tint = BgDarkest)
                    Spacer(Modifier.width(8.dp))
                    Text(if (editingFasilitas != null) "Perbarui Fasilitas" else "Simpan Fasilitas", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = BgDarkest)
                }
            }
            if (editingFasilitas != null) {
                TextButton(
                    onClick = { viewModel.setEditingFasilitas(null) },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    Text("Batal Edit", color = OrangeFire)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────
// GPS CARD
// ─────────────────────────────────────────────
@Composable
fun ModernGpsCard(locationState: LocationUiState, onRequestGps: () -> Unit) {
    Column {
        Text("Koordinat GPS", fontSize = 12.sp, color = TextSecondary, modifier = Modifier.padding(bottom = 6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(GlassWhite)
                .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                when {
                    locationState.isLoadingGps -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(Modifier.size(16.dp), color = CyanGlow, strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Mengambil lokasi...", fontSize = 12.sp, color = TextSecondary)
                        }
                    }
                    locationState.latitude != null -> {
                        Text("Lokasi siap", fontSize = 12.sp, color = GreenNeon, fontWeight = FontWeight.SemiBold)
                        Text("Lat: ${String.format("%.6f", locationState.latitude)}", fontSize = 11.sp, color = TextSecondary)
                        Text("Lng: ${String.format("%.6f", locationState.longitude)}", fontSize = 11.sp, color = TextSecondary)
                    }
                    else -> {
                        Text(
                            locationState.errorMessage ?: "Tekan 'Ambil' untuk mendapatkan lokasi",
                            fontSize = 12.sp,
                            color = if (locationState.errorMessage != null) OrangeFire else TextMuted
                        )
                    }
                }
            }
            Button(
                onClick = onRequestGps,
                enabled = !locationState.isLoadingGps,
                colors = ButtonDefaults.buttonColors(containerColor = CyanGlow.copy(0.2f)),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CyanGlow.copy(0.6f))
            ) {
                Icon(Icons.Default.MyLocation, null, tint = CyanGlow, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Ambil", color = CyanGlow, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun StatChartCard(stats: com.example.sigfasilitas.data.model.StatsData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = BgSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text("Distribusi Fasilitas", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
            Text("Perbandingan jumlah per kategori", fontSize = 12.sp, color = TextSecondary)
            Spacer(Modifier.height(24.dp))
            
            val data = stats.byJenis.map { it.total.toFloat() }
            val labels = stats.byJenis.map { it.jenis.replaceFirstChar { c -> c.uppercase() } }
            val colors = stats.byJenis.map { 
                when(it.jenis.lowercase()) {
                    "puskesmas" -> CyanGlow
                    "damkar" -> OrangeFire
                    "taman" -> GreenNeon
                    else -> Color.Gray
                }
            }
            
            val max = (data.maxOrNull() ?: 10f).coerceAtLeast(1f)
            
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                data.forEachIndexed { index, value ->
                    Column {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(labels[index], fontSize = 12.sp, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            Text("${value.toInt()}", fontSize = 12.sp, color = colors[index], fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(6.dp))
                        Box(Modifier.fillMaxWidth().height(10.dp).clip(CircleShape).background(GlassBorder)) {
                            Box(
                                Modifier
                                    .fillMaxWidth(value / max)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(colors[index])
                            )
                        }
                    }
                }
            }
        }
    }
}
