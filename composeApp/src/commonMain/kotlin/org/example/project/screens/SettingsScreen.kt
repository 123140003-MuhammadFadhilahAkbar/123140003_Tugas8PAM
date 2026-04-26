package org.example.project.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.data.SortOrder
import org.example.project.platform.BatteryInfo
import org.example.project.platform.DeviceInfo
import org.example.project.viewmodel.SettingsViewModel
import org.koin.compose.koinInject
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel   : SettingsViewModel,
    onMenuClick : () -> Unit = {}
) {
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val sortOrder  by viewModel.sortOrder.collectAsState()

    val deviceInfo  : DeviceInfo  = koinInject()
    val batteryInfo : BatteryInfo = koinInject()

    var batteryLevel  by remember { mutableIntStateOf(batteryInfo.getBatteryLevel()) }
    var isCharging    by remember { mutableStateOf(batteryInfo.isCharging()) }
    var batteryStatus by remember { mutableStateOf(batteryInfo.getBatteryStatus()) }
    val batteryProgress = (batteryLevel / 100f).coerceIn(0f, 1f)

    LaunchedEffect(Unit) {
        while (true) {
            batteryLevel  = batteryInfo.getBatteryLevel()
            isCharging    = batteryInfo.isCharging()
            batteryStatus = batteryInfo.getBatteryStatus()
            kotlinx.coroutines.delay(100)
        }
    }

    val batteryColor = when {
        batteryLevel >= 60 -> Color(0xFF22C55E)
        batteryLevel >= 20 -> Color(0xFFF59E0B)
        else               -> Color(0xFFEF4444)
    }
    val batteryIcon = when {
        isCharging         -> Icons.Default.BatteryChargingFull
        batteryLevel >= 80 -> Icons.Default.BatteryFull
        batteryLevel >= 50 -> Icons.Default.Battery5Bar
        batteryLevel >= 20 -> Icons.Default.Battery3Bar
        else               -> Icons.Default.Battery1Bar
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onMenuClick) {
                        Icon(Icons.Default.Menu, "Menu",
                            tint = MaterialTheme.colorScheme.onSurface)
                    }
                },
                title = {
                    Column {
                        Text("Pengaturan", fontWeight = FontWeight.Bold)
                        Text("Preferensi & Info Perangkat",
                            fontSize = 12.sp,
                            color    = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            SettingsSectionLabel("Tampilan")
            SettingsGroupCard {
                SettingsItemRow(
                    icon     = if (isDarkMode) Icons.Default.DarkMode
                    else Icons.Default.LightMode,
                    title    = "Mode Gelap",
                    subtitle = if (isDarkMode) "Tema gelap aktif"
                    else "Tema terang aktif",
                    trailing = {
                        Row(
                            verticalAlignment      = Alignment.CenterVertically,
                            horizontalArrangement  = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(if (isDarkMode) "🌙" else "☀️", fontSize = 16.sp)
                            Switch(
                                checked         = isDarkMode,
                                onCheckedChange = { viewModel.toggleDarkMode() },
                                modifier        = Modifier.scale(0.85f),
                                colors          = SwitchDefaults.colors(
                                    checkedThumbColor   = MaterialTheme.colorScheme.onPrimary,
                                    checkedTrackColor   = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    }
                )
            }

            SettingsSectionLabel("Urutan Konten")
            SettingsGroupCard {
                SortOrder.entries.forEachIndexed { index, order ->
                    SettingsItemRow(
                        icon     = when (order) {
                            SortOrder.DATE_DESC -> Icons.Default.KeyboardArrowDown
                            SortOrder.DATE_ASC  -> Icons.Default.KeyboardArrowUp
                            SortOrder.TITLE_AZ  -> Icons.Default.SortByAlpha
                        },
                        title    = order.label,
                        subtitle = when (order) {
                            SortOrder.DATE_DESC -> "Terbaru muncul pertama"
                            SortOrder.DATE_ASC  -> "Terlama muncul pertama"
                            SortOrder.TITLE_AZ  -> "Urut berdasarkan abjad"
                        },
                        iconTint = if (sortOrder == order)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant,
                        trailing = {
                            RadioButton(
                                selected = sortOrder == order,
                                onClick  = { viewModel.changeSortOrder(order) },
                                colors   = RadioButtonDefaults.colors(
                                    selectedColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    )
                    if (index < SortOrder.entries.size - 1) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 56.dp),
                            color    = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        )
                    }
                }
            }
            SettingsSectionLabel("Informasi Perangkat")
            SettingsGroupCard {
                SettingsItemRow(
                    icon     = Icons.Default.PhoneAndroid,
                    title    = "Perangkat",
                    subtitle = deviceInfo.getDeviceName()
                )
                HorizontalDivider(
                    modifier = Modifier.padding(start = 56.dp),
                    color    = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                )
                SettingsItemRow(
                    icon     = Icons.Default.Android,
                    title    = "Sistem Operasi",
                    subtitle = deviceInfo.getOsVersion()
                )
                HorizontalDivider(
                    modifier = Modifier.padding(start = 56.dp),
                    color    = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                )
                SettingsItemRow(
                    icon     = Icons.Default.AppSettingsAlt,
                    title    = "Versi Aplikasi",
                    subtitle = "v${deviceInfo.getAppVersion()}"
                )
                HorizontalDivider(
                    modifier = Modifier.padding(start = 56.dp),
                    color    = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                )
                SettingsItemRow(
                    icon     = if (deviceInfo.isTablet()) Icons.Default.TabletAndroid
                    else Icons.Default.Smartphone,
                    title    = "Tipe Perangkat",
                    subtitle = if (deviceInfo.isTablet()) "Tablet" else "Smartphone"
                )
            }
            SettingsSectionLabel("Baterai")
            Card(
                shape     = RoundedCornerShape(16.dp),
                colors    = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier  = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment     = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(batteryIcon, null,
                                tint = batteryColor, modifier = Modifier.size(22.dp))
                            Column {
                                Text("Level Baterai",
                                    fontWeight = FontWeight.Medium,
                                    fontSize   = 15.sp,
                                    color      = MaterialTheme.colorScheme.onSurface)
                                Text(batteryStatus,
                                    fontSize = 12.sp,
                                    color    = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text("$batteryLevel%",
                            fontSize   = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color      = batteryColor)
                    }
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress  = { batteryProgress },
                        modifier  = Modifier.fillMaxWidth().height(8.dp),
                        color     = batteryColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (isCharging) "⚡ Sedang mengisi daya" else "🔋 $batteryStatus",
                        fontSize = 11.sp,
                        color    = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            SettingsSectionLabel("Penyimpanan & API")
            SettingsGroupCard {
                SettingsItemRow(
                    icon     = Icons.Default.Storage,
                    title    = "Database",
                    subtitle = "SQLDelight · SQLite lokal · Offline-first"
                )
                HorizontalDivider(
                    modifier = Modifier.padding(start = 56.dp),
                    color    = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                )
                SettingsItemRow(
                    icon     = Icons.Default.Cloud,
                    title    = "Sinkronisasi",
                    subtitle = "Supabase REST API · Auto sync"
                )
                HorizontalDivider(
                    modifier = Modifier.padding(start = 56.dp),
                    color    = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                )
                SettingsItemRow(
                    icon     = Icons.Default.Newspaper,
                    title    = "NewsAPI",
                    subtitle = "newsapi.org · Berita real-time"
                )
                HorizontalDivider(
                    modifier = Modifier.padding(start = 56.dp),
                    color    = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                )
                SettingsItemRow(
                    icon     = Icons.Default.Tune,
                    title    = "Dependency Injection",
                    subtitle = "Koin 3.5.3 · All dependencies injected"
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun SettingsSectionLabel(text: String) {
    Text(
        text          = text.uppercase(),
        fontSize      = 11.sp,
        fontWeight    = FontWeight.Bold,
        color         = MaterialTheme.colorScheme.primary,
        letterSpacing = 1.sp,
        modifier      = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
fun SettingsGroupCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier  = Modifier.fillMaxWidth()
    ) {
        Column(content = content)
    }
}

@Composable
fun SettingsItemRow(
    icon     : ImageVector,
    title    : String,
    subtitle : String,
    iconTint : Color = MaterialTheme.colorScheme.primary,
    trailing : (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier          = Modifier.weight(1f)
        ) {
            Icon(icon, null, tint = iconTint, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(16.dp))
            Column {
                Text(title,
                    fontWeight = FontWeight.Medium,
                    fontSize   = 15.sp,
                    color      = MaterialTheme.colorScheme.onSurface)
                Text(subtitle,
                    fontSize = 12.sp,
                    color    = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        trailing?.invoke()
    }
}