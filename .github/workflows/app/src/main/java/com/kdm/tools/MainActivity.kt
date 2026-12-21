package com.kdm.tools

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BgBlack = Color(0xFF09090B)
private val CardDark = Color(0xFF141418)
private val RedPrimary = Color(0xFFEF4444)
private val RedDark = Color(0xFF7F1D1D)
private val TextWhite = Color(0xFFF4F4F5)
private val TextMuted = Color(0xFFA1A1AA)

data class InstalledAppItem(
    val label: String,
    val packageName: String,
    val isSelected: Boolean
)

data class ToolOption(
    val id: String,
    val title: String,
    val description: String,
    val category: String, // "Visual" atau "Konfigurasi"
    val isVip: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KdmToolsApp()
        }
    }
}

@Composable
fun KdmToolsApp() {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Home, 1: GameTools, 2: Profile
    var searchQuery by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf("Siap digunakan") }

    val installedApps = remember {
        val pm = context.packageManager
        val list = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getInstalledApplications(PackageManager.ApplicationInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.getInstalledApplications(0)
        }
        list.filter { pm.getLaunchIntentForPackage(it.packageName) != null }
            .map {
                InstalledAppItem(
                    label = pm.getApplicationLabel(it).toString(),
                    packageName = it.packageName,
                    isSelected = false
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    val selectedMap = remember { mutableStateMapOf<String, Boolean>() }
    val selectedApps = installedApps.filter { selectedMap[it.packageName] == true }
    val filteredApps = installedApps.filter {
        it.label.contains(searchQuery, ignoreCase = true) ||
            it.packageName.contains(searchQuery, ignoreCase = true)
    }

    val toolOptions = remember {
        listOf(
            ToolOption("dpi", "DPI Smart Custom", "Profil skala tampilan dan kenyamanan kontrol per aplikasi.", "Visual"),
            ToolOption("sens", "Patch Sensitivitas 1.0", "Preset profil sensitivitas kontrol (disesuaikan per perangkat).", "Konfigurasi"),
            ToolOption("touch", "Akselerator Sentuh", "Preset respons sentuhan dan gestur antarmuka.", "Konfigurasi", isVip = true),
            ToolOption("surface", "Profil Compositing", "Preset kenyamanan tampilan layar saat bermain.", "Visual", isVip = true),
            ToolOption("perf", "Profil Kinerja", "Preset mode hemat daya atau performa antarmuka.", "Konfigurasi", isVip = true),
            ToolOption("cache", "Bersihkan Cache Aplikasi", "Buka pengaturan penyimpanan aplikasi terpilih untuk kelola cache.", "Konfigurasi"),
            ToolOption("crosshair", "Overlay Bidik Kustom", "Tampilan penanda tengah layar sederhana.", "Visual")
        )
    }

    val toggleStates = remember { mutableStateMapOf<String, Boolean>() }
    var sliderSens by remember { mutableFloatStateOf(0.5f) }
    var filterCategory by remember { mutableStateOf("Semua") }

    Scaffold(
        containerColor = BgBlack,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgBlack)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (selectedTab) {
                        0 -> "KDM TOOLS"
                        1 -> "GameTools"
                        else -> "Profile"
                    },
                    color = TextWhite,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = RedDark.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, RedPrimary.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "KDM",
                        color = RedPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = CardDark) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RedPrimary,
                        selectedTextColor = RedPrimary,
                        indicatorColor = RedDark.copy(alpha = 0.35f)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Tune, contentDescription = "GameTools") },
                    label = { Text("GameTools") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RedPrimary,
                        selectedTextColor = RedPrimary,
                        indicatorColor = RedDark.copy(alpha = 0.35f)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RedPrimary,
                        selectedTextColor = RedPrimary,
                        indicatorColor = RedDark.copy(alpha = 0.35f)
                    )
                )
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            0 -> HomeTabContent(
                modifier = Modifier.padding(innerPadding),
                selectedApps = selectedApps,
                filteredApps = filteredApps,
                selectedMap = selectedMap,
                searchQuery = searchQuery,
                onSearchChange = { searchQuery = it },
                statusMessage = statusMessage,
                onOptimizeClick = {
                    val target = selectedApps.firstOrNull()
                    if (target != null) {
                        val launchIntent = context.packageManager.getLaunchIntentForPackage(target.packageName)
                        if (launchIntent != null) {
                            statusMessage = "Membuka ${target.label}..."
                            context.startActivity(launchIntent)
                        }
                    } else {
                        statusMessage = "Pilih minimal 1 aplikasi terlebih dahulu."
                    }
                }
            )

            1 -> GameToolsTabContent(
                modifier = Modifier.padding(innerPadding),
                tools = toolOptions,
                filterCategory = filterCategory,
                onFilterChange = { filterCategory = it },
                toggleStates = toggleStates,
                sliderSens = sliderSens,
                onSliderSensChange = { sliderSens = it }
            )

            else -> ProfileTabContent(
                modifier = Modifier.padding(innerPadding),
                context = context,
                selectedCount = selectedApps.size
            )
        }
    }
}

@Composable
private fun HomeTabContent(
    modifier: Modifier,
    selectedApps: List<InstalledAppItem>,
    filteredApps: List<InstalledAppItem>,
    selectedMap: MutableMap<String, Boolean>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    statusMessage: String,
    onOptimizeClick: () -> Unit
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 20.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardDark),
                border = BorderStroke(1.dp, RedPrimary.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("KDM TOOLS", color = RedPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (selectedApps.isEmpty())
                            "Belum ada aplikasi prioritas dipilih. Aktifkan dari daftar di bawah."
                        else
                            "Terpilih ${selectedApps.size} aplikasi: ${selectedApps.joinToString { it.label }}",
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onOptimizeClick,
                        colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("OPTIMIZE & LAUNCH", color = TextWhite, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(text = statusMessage, color = TextMuted, fontSize = 12.sp)
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Cari Aplikasi...", color = TextMuted) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RedPrimary,
                    unfocusedBorderColor = Color(0xFF27272A),
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                )
            )
        }

        item {
            Text(
                text = "Aplikasi Terpasang (${filteredApps.size})",
                color = TextWhite,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
        }

        items(filteredApps, key = { it.packageName }) { app ->
            val checked = selectedMap[app.packageName] == true
            Card(
                colors = CardDefaults.cardColors(containerColor = CardDark),
                border = BorderStroke(1.dp, if (checked) RedPrimary else Color(0xFF27272A)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedMap[app.packageName] = !checked }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(app.label, color = TextWhite, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                        Text(app.packageName, color = TextMuted, fontSize = 12.sp)
                    }
                    Switch(
                        checked = checked,
                        onValueChange = { selectedMap[app.packageName] = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = TextWhite,
                            checkedTrackColor = RedPrimary
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun GameToolsTabContent(
    modifier: Modifier,
    tools: List<ToolOption>,
    filterCategory: String,
    onFilterChange: (String) -> Unit,
    toggleStates: MutableMap<String, Boolean>,
    sliderSens: Float,
    onSliderSensChange: (Float) -> Unit
) {
    val categories = listOf("Semua", "Visual", "Konfigurasi")
    val visibleTools = if (filterCategory == "Semua") tools else tools.filter { it.category == filterCategory }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 20.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = filterCategory == cat,
                        onClick = { onFilterChange(cat) },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RedPrimary,
                            selectedLabelColor = TextWhite,
                            containerColor = CardDark,
                            labelColor = TextMuted
                        )
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardDark),
                border = BorderStroke(1.dp, Color(0xFF27272A)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Tingkat Sensitivitas Profil: ${(sliderSens * 100).toInt()}%",
                        color = TextWhite,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Slider(
                        value = sliderSens,
                        onValueChange = onSliderSensChange,
                        colors = SliderDefaults.colors(
                            thumbColor = RedPrimary,
                            activeTrackColor = RedPrimary,
                            inactiveTrackColor = Color(0xFF27272A)
                        )
                    )
                }
            }
        }

        items(visibleTools, key = { it.id }) { item ->
            val enabled = toggleStates[item.id] == true
            Card(
                colors = CardDefaults.cardColors(containerColor = CardDark),
                border = BorderStroke(1.dp, if (enabled) RedPrimary.copy(alpha = 0.7f) else Color(0xFF27272A)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(item.title, color = TextWhite, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                            if (item.isVip) {
                                Surface(color = RedDark, shape = RoundedCornerShape(4.dp)) {
                                    Text(
                                        "PRO",
                                        color = RedPrimary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(item.description, color = TextMuted, fontSize = 12.sp)
                    }
                    Switch(
                        checked = enabled,
                        onValueChange = { toggleStates[item.id] = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = TextWhite,
                            checkedTrackColor = RedPrimary
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileTabContent(
    modifier: Modifier,
    context: Context,
    selectedCount: Int
) {
    val actManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val memInfo = ActivityManager.MemoryInfo()
    actManager.getMemoryInfo(memInfo)
    val totalRamGb = memInfo.totalMem / (1024.0 * 1024.0 * 1024.0)
    val availRamGb = memInfo.availMem / (1024.0 * 1024.0 * 1024.0)
    val ramUsedPct = (((totalRamGb - availRamGb) / totalRamGb).coerceIn(0.0, 1.0) * 100).toInt()

    val statFs = StatFs(Environment.getDataDirectory().path)
    val totalStorageGb = statFs.totalBytes / (1024.0 * 1024.0 * 1024.0)
    val freeStorageGb = statFs.availableBytes / (1024.0 * 1024.0 * 1024.0)
    val storageUsedPct = (((totalStorageGb - freeStorageGb) / totalStorageGb).coerceIn(0.0, 1.0) * 100).toInt()

    val connManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val netCaps = connManager.getNetworkCapabilities(connManager.activeNetwork)
    val netLabel = when {
        netCaps == null -> "Offline"
        netCaps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
        netCaps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) 