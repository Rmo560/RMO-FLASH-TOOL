package com.rmo.flashtool.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.rmo.flashtool.ui.theme.RmoColors
import com.rmo.flashtool.viewmodel.MainTab
import com.rmo.flashtool.viewmodel.RmoViewModel

@Composable
fun RmoHeaderCard(vm: RmoViewModel) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF0A1413),
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(listOf(RmoColors.EmeraldGlow.copy(alpha = 0.55f), Color(0xFF1F2D2B)))
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF0E2924),
                        border = BorderStroke(1.dp, RmoColors.EmeraldGlow.copy(alpha = 0.5f)),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Bolt, null, tint = RmoColors.EmeraldGlow, modifier = Modifier.size(26.dp))
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "RMO FLASH TOOL",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF112A25),
                            border = BorderStroke(1.dp, RmoColors.EmeraldGlow.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = "All-In-One Android Tool ⚡",
                                fontSize = 10.sp,
                                color = RmoColors.EmeraldGlow,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                IconButton(onClick = { vm.refreshUsbDevices() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "فحص OTG", tint = RmoColors.EmeraldGlow)
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusPillBox("FASTBOOT", vm.fastbootOnline)
                StatusPillBox("ADB", vm.adbOnline)

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    val connected = vm.usbDevices.firstOrNull()
                    Text(
                        text = connected?.productName ?: "No Device Connected",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (connected != null) RmoColors.EmeraldGlow else Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = connected?.detectedMode ?: "Connect via OTG •",
                        fontSize = 10.sp,
                        color = if (connected != null) RmoColors.CyanAccent else Color(0xFFFF5252),
                        maxLines = 1
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF0A2A33),
                    border = BorderStroke(1.dp, RmoColors.CyanAccent.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .size(38.dp)
                        .clickable { vm.showInfoDialog = true }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Info, contentDescription = "معلومات الجهاز", tint = RmoColors.CyanAccent, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusPillBox(label: String, online: Boolean) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF0E1817),
        border = BorderStroke(1.dp, if (online) RmoColors.EmeraldGlow else Color(0xFF233330))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (online) RmoColors.SuccessGreen else Color(0xFF5A6B68))
                )
            }
            Text(
                text = if (online) "ONLINE" else "OFFLINE",
                fontSize = 9.sp,
                color = if (online) RmoColors.SuccessGreen else RmoColors.TextSecondary
            )
        }
    }
}

@Composable
fun FloatingBottomBar(activeTab: MainTab, onSelect: (MainTab) -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(32.dp),
        color = Color(0xFF0D1716).copy(alpha = 0.96f),
        border = BorderStroke(1.dp, Color(0xFF223632)),
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val items = listOf(
                Triple(MainTab.TOOLS, Icons.Default.Tune, "Tools"),
                Triple(MainTab.SIDELOAD, Icons.Default.InstallMobile, "Sideload"),
                Triple(MainTab.PARTITION, Icons.Default.Layers, "Partition"),
                Triple(MainTab.FLASHING, Icons.Default.Bolt, "Flashing")
            )
            items.forEach { (tab, icon, label) ->
                val selected = activeTab == tab
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = if (selected) RmoColors.EmeraldGlow else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelect(tab) }
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (selected) Color(0xFF031410) else Color(0xFFB8CCC8),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Color(0xFF031410) else Color(0xFFB8CCC8)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RmoIconBadge(icon: ImageVector, tint: Color, bg: Color) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.55f)),
        modifier = Modifier.size(42.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
fun ExpandableActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    initiallyExpanded: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF0B1413),
        border = BorderStroke(1.dp, accent.copy(alpha = if (expanded) 0.7f else 0.35f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = Color.White
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(subtitle, fontSize = 11.sp, color = RmoColors.TextSecondary, maxLines = 1)
                }
                RmoIconBadge(icon = icon, tint = accent, bg = accent.copy(alpha = 0.14f))
            }
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp), content = content)
            }
        }
    }
}

@Composable
fun FlashingTabScreen(vm: RmoViewModel) {
    val imgPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.pickImage(uri)
    }
    val zipPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.pickZip(uri)
    }
    val gsiPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.pickGsi(uri)
    }
    val vbmetaPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.pickVbmeta(uri)
    }

    var customCmd by remember { mutableStateOf("flash empty vbmeta") }
    var partMenuExpanded by remember { mutableStateOf(false) }
    val partitions = listOf("boot", "init_boot", "vendor_boot", "recovery", "vbmeta", "dtbo", "super", "system", "vendor", "product", "modem")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 90.dp, top = 4.dp)
    ) {
        if (vm.isBusy) {
            item {
                LinearProgressIndicator(
                    progress = { vm.operationProgress.coerceIn(0.05f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                    color = RmoColors.EmeraldGlow
                )
            }
        }

        item {
            ExpandableActionCard(
                title = "Flashing Rom's & Img",
                subtitle = "Fastboot ROMs, Sideload & Partition Images",
                icon = Icons.Default.Bolt,
                accent = RmoColors.CyanAccent,
                initiallyExpanded = true
            ) {
                Button(
                    onClick = { zipPicker.launch(arrayOf("application/zip", "*/*")) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676), contentColor = Color(0xFF031810)),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("Auto Flasher ( Any Rom 1 Click )", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Default.Bolt, null)
                }

                Spacer(Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { vm.startSideload() },
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("SIDELOAD\nGAPPS, ROOT", fontSize = 11.sp)
                    }
                    Button(
                        onClick = { zipPicker.launch(arrayOf("application/zip", "*/*")) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A2422)),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(vm.selectedZipName?.take(12) ?: "SELECT ZIP", fontSize = 12.sp, color = Color.White)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Default.FolderZip, null, tint = RmoColors.CyanAccent, modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text("PARTITION IMAGE FLASHER •", fontSize = 11.sp, color = Color(0xFFB388FF), fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF0D231A),
                        border = BorderStroke(1.dp, RmoColors.EmeraldGlow.copy(alpha = 0.5f)),
                        modifier = Modifier.clickable { vm.bothSlots = !vm.bothSlots }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Both\nslots", fontSize = 10.sp, color = RmoColors.EmeraldGlow)
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                if (vm.bothSlots) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                null,
                                tint = RmoColors.EmeraldGlow,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFF121A19),
                            border = BorderStroke(1.dp, Color(0xFF2B3A37)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { partMenuExpanded = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.ArrowDropDown, null, tint = Color.White)
                                Text(vm.selectedPartition, color = RmoColors.EmeraldGlow, fontWeight = FontWeight.Bold)
                                Icon(Icons.Default.Memory, null, tint = Color(0xFFB388FF), modifier = Modifier.size(18.dp))
                            }
                        }
                        DropdownMenu(expanded = partMenuExpanded, onDismissRequest = { partMenuExpanded = false }) {
                            partitions.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text(p) },
                                    onClick = {
                                        vm.selectedPartition = p
                                        partMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { vm.runFastbootCommand(customCmd) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5A37B8)),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("RUN", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(18.dp))
                    }
                    OutlinedTextField(
                        value = customCmd,
                        onValueChange = { customCmd = it },
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { vm.flashSelectedImage() },
                        enabled = vm.selectedImgUri != null && !vm.isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5A37B8)),
                        shape = RoundedCornerShape(26.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text("FLASH IMAGE", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Default.Bolt, null, modifier = Modifier.size(16.dp))
                    }
                    OutlinedButton(
                        onClick = { imgPicker.launch(arrayOf("*/*")) },
                        shape = RoundedCornerShape(26.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text(vm.selectedImgName?.take(12) ?: "Select Image (.img)", fontSize = 11.sp)
                    }
                }
            }
        }

        item {
            ExpandableActionCard(
                title = "Click GSI Flasher (Bulletproof)",
                subtitle = "AOSP / Pixel / Lineage GSI | Qualcomm & MediaTek Safe",
                icon = Icons.Default.Android,
                accent = RmoColors.SuccessGreen
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { vbmetaPicker.launch(arrayOf("*/*")) },
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(vm.selectedVbmetaName?.take(10) ?: "VBMeta (Opt)", fontSize = 12.sp)
                    }
                    Button(
                        onClick = { gsiPicker.launch(arrayOf("*/*")) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6D4AFF)),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(vm.selectedGsiName?.take(10) ?: "Select GSI", fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    FilterChip(selected = vm.gsiFastbootD, onClick = { vm.gsiFastbootD = !vm.gsiFastbootD }, label = { Text("FastbootD", fontSize = 11.sp) })
                    FilterChip(selected = vm.gsiSuper, onClick = { vm.gsiSuper = !vm.gsiSuper }, label = { Text("Super", fontSize = 11.sp) })
                    FilterChip(selected = vm.gsiWipe, onClick = { vm.gsiWipe = !vm.gsiWipe }, label = { Text("Wipe", fontSize = 11.sp) })
                    FilterChip(selected = vm.gsiVbmeta, onClick = { vm.gsiVbmeta = !vm.gsiVbmeta }, label = { Text("VBMeta", fontSize = 11.sp) })
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { vm.flashGsi() },
                    enabled = vm.selectedGsiUri != null && !vm.isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5A37B8)),
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("FLASH GSI TO SYSTEM", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Default.RocketLaunch, null, modifier = Modifier.size(18.dp))
                }
            }
        }

        item {
            ExpandableActionCard(
                title = "Reboot Options",
                subtitle = "System → Fastboot | Recovery | FastbootD",
                icon = Icons.Default.RestartAlt,
                accent = Color(0xFFFF5252)
            ) {
                Text("FROM FASTBOOT (BOOTLOADER) •", fontSize = 11.sp, color = RmoColors.CyanAccent, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    RebootPill("Fastboot →\nRecovery", RmoColors.EmeraldGlow, Modifier.weight(1f)) { vm.rebootTarget("reboot-recovery") }
                    RebootPill("Fastboot →\nSystem", RmoColors.EmeraldGlow, Modifier.weight(1f)) { vm.rebootTarget("reboot") }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    RebootPill("Reboot\nBootloader", RmoColors.EmeraldGlow, Modifier.weight(1f)) { vm.rebootTarget("reboot-bootloader") }
                    RebootPill("Fastboot →\nFastbootD", RmoColors.EmeraldGlow, Modifier.weight(1f)) { vm.rebootTarget("reboot-fastboot") }
                }
            }
        }

        item { RmoLogBarCard(vm) }
    }
}

@Composable
private fun RebootPill(text: String, accent: Color, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF0E1B18),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(Icons.Default.PlayArrow, null, tint = accent, modifier = Modifier.size(16.dp))
            Text(text, fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun PartitionTabScreen(vm: RmoViewModel) {
    val imgPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.pickImage(uri)
    }
    val zipExtractPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.extractImagesFromZip(uri)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 90.dp, top = 4.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF0B1413),
                border = BorderStroke(1.dp, RmoColors.EmeraldGlow.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, null, tint = RmoColors.EmeraldGlow)
                        Text("Flash One Image", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        RmoIconBadge(Icons.Default.Layers, RmoColors.EmeraldGlow, Color(0xFF0D2820))
                    }
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF121C1B),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { imgPicker.launch(arrayOf("*/*")) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Icon(Icons.Default.ChevronRight, null, tint = Color.White)
                            Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                                Text(vm.selectedImgName ?: "Pick Image File (.img)", color = Color.White, fontWeight = FontWeight.SemiBold)
                                Text("For root boot.img, init_boot, recovery...", fontSize = 11.sp, color = RmoColors.TextSecondary)
                            }
                            Spacer(Modifier.width(10.dp))
                            RmoIconBadge(Icons.Default.FolderOpen, RmoColors.EmeraldGlow, Color(0xFF112620))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { vm.flashSelectedImage() },
                        enabled = vm.selectedImgUri != null && !vm.isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = RmoColors.EmeraldGlow, contentColor = Color(0xFF041A13)),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (vm.selectedImgUri == null) "Select Image First" else "Flash ${vm.selectedPartition} Now", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF0B1413),
                border = BorderStroke(1.dp, RmoColors.Turquoise.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, null, tint = RmoColors.EmeraldGlow)
                        Text("Extract img from ROM zip", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        RmoIconBadge(Icons.Default.FolderZip, RmoColors.EmeraldGlow, Color(0xFF0D2820))
                    }
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF121C1B),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { zipExtractPicker.launch(arrayOf("application/zip", "*/*")) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Icon(Icons.Default.ChevronRight, null, tint = Color.White)
                            Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                                Text("Pick ROM .zip Archive", color = Color.White, fontWeight = FontWeight.SemiBold)
                                Text("Save boot, init_boot, dtbo... to RMO_Extracted", fontSize = 11.sp, color = RmoColors.TextSecondary)
                            }
                            Spacer(Modifier.width(10.dp))
                            RmoIconBadge(Icons.Default.Download, RmoColors.EmeraldGlow, Color(0xFF112620))
                        }
                    }
                }
            }
        }

        item { RmoLogBarCard(vm) }
    }
}

@Composable
fun SideloadTabScreen(vm: RmoViewModel) {
    val zipPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.pickZip(uri)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 90.dp, top = 4.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF0B1413),
                border = BorderStroke(1.dp, RmoColors.CyanAccent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, null, tint = RmoColors.CyanAccent)
                        Text("ADB Sideload", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        RmoIconBadge(Icons.Default.InstallMobile, RmoColors.CyanAccent, Color(0xFF0B2530))
                    }
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF121C1B),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { zipPicker.launch(arrayOf("application/zip", "*/*")) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Icon(Icons.Default.ChevronRight, null, tint = Color.White)
                            Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                                Text(vm.selectedZipName ?: "Choose ZIP Package", color = Color.White, fontWeight = FontWeight.SemiBold)
                                Text("GApps, Magisk, OTA updates & ZIPs", fontSize = 11.sp, color = RmoColors.TextSecondary)
                            }
                            Spacer(Modifier.width(10.dp))
                            RmoIconBadge(Icons.Default.AddCircleOutline, RmoColors.CyanAccent, Color(0xFF0E2933))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { vm.startSideload() },
                        enabled = vm.selectedZipUri != null,
                        colors = ButtonDefaults.buttonColors(containerColor = RmoColors.CyanAccent, contentColor = Color(0xFF031920)),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (vm.selectedZipUri == null) "Select ZIP First" else "Start ADB Sideload", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF0B1413),
                border = BorderStroke(1.dp, Color(0xFF1F3330)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Spacer(Modifier.width(24.dp))
                        Text("Quick Recovery Actions", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        RmoIconBadge(Icons.Default.SystemUpdateAlt, RmoColors.CyanAccent, Color(0xFF0E2933))
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { vm.rebootTarget("reboot") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(20.dp)) {
                            Text("Reboot System", fontSize = 12.sp)
                        }
                        OutlinedButton(onClick = { vm.rebootTarget("reboot-recovery") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(20.dp)) {
                            Text("Enter Sideload", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        item { RmoLogBarCard(vm) }
    }
}

@Composable
fun ToolsTabScreen(vm: RmoViewModel) {
    var cmdText by remember { mutableStateOf("") }
    var showFormatConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 90.dp, top = 4.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF0B1413),
                border = BorderStroke(1.dp, RmoColors.EmeraldGlow.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, null, tint = RmoColors.EmeraldGlow)
                        Text("Command Runner", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        RmoIconBadge(Icons.Default.Terminal, RmoColors.EmeraldGlow, Color(0xFF0D2820))
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FloatingActionButton(
                            onClick = { vm.runFastbootCommand(cmdText) },
                            containerColor = RmoColors.EmeraldGlow,
                            contentColor = Color(0xFF031A12),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, null)
                        }
                        OutlinedTextField(
                            value = cmdText,
                            onValueChange = { cmdText = it },
                            placeholder = { Text("...Enter fastboot command") },
                            singleLine = true,
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF0B1413),
                border = BorderStroke(1.dp, RmoColors.EmeraldGlow.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Shield, null, tint = RmoColors.EmeraldGlow)
                        Text("Root & Unroot Manager", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        RmoIconBadge(Icons.Default.Security, RmoColors.EmeraldGlow, Color(0xFF0D2820))
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { vm.openRootTerminal(uninstallMode = false) },
                            colors = ButtonDefaults.buttonColors(containerColor = RmoColors.EmeraldGlow, contentColor = Color(0xFF031912)),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Root / Magisk", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = { vm.openRootTerminal(uninstallMode = true) },
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Uninstall Root", color = Color(0xFFFF5252), fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF0B1413),
                border = BorderStroke(1.dp, Color(0xFF1F3330)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Spacer(Modifier.width(24.dp))
                        Text("Set Active Slot", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        RmoIconBadge(Icons.Default.SwapHoriz, RmoColors.EmeraldGlow, Color(0xFF0D2820))
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { vm.setActiveSlot("b") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(22.dp)) {
                            Text("Slot B", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(onClick = { vm.setActiveSlot("a") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(22.dp)) {
                            Text("Slot A", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF240D0E),
                border = BorderStroke(1.dp, Color(0xFFFF5252).copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showFormatConfirm = true }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(Icons.Default.ChevronRight, null, tint = Color(0xFFFF5252))
                    Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                        Text("Format Data", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF5252))
                        Text("Erases all files, apps & lock data", fontSize = 11.sp, color = RmoColors.TextSecondary)
                    }
                    Spacer(Modifier.width(10.dp))
                    RmoIconBadge(Icons.Default.DeleteForever, Color(0xFFFF5252), Color(0xFF3A1214))
                }
            }
        }

        item { RmoLogBarCard(vm) }
    }

    if (showFormatConfirm) {
        AlertDialog(
            onDismissRequest = { showFormatConfirm = false },
            title = { Text("تأكيد Format Data") },
            text = { Text("سيؤدي هذا الإجراء إلى مسح بيانات المستخدم والتطبيقات على الجهاز المتصل. هل تريد المتابعة؟") },
            confirmButton = {
                Button(
                    onClick = {
                        vm.formatData()
                        showFormatConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252))
                ) { Text("تأكيد المسح") }
            },
            dismissButton = {
                TextButton(onClick = { showFormatConfirm = false }) { Text("إلغاء") }
            }
        )
    }
}

@Composable
fun RmoLogBarCard(vm: RmoViewModel) {
    val clipboard = LocalClipboardManager.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF0B1413),
        border = BorderStroke(1.dp, RmoColors.EmeraldGlow.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { vm.showLogSheet = true }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(onClick = { vm.showLogSheet = true }) {
                    Icon(Icons.Default.KeyboardArrowUp, null, tint = Color.White)
                }
                IconButton(onClick = { vm.clearLogs() }) {
                    Icon(Icons.Default.DeleteOutline, null, tint = Color.White)
                }
                IconButton(onClick = {
                    clipboard.setText(AnnotatedString(vm.liveLogs.joinToString("\n")))
                    vm.appendLog("Logs copied to clipboard.")
                }) {
                    Icon(Icons.Default.ContentCopy, null, tint = RmoColors.EmeraldGlow)
                }
            }
            Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                Text("RMO Log", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Tap to view live output (${vm.liveLogs.size})", fontSize = 11.sp, color = RmoColors.TextSecondary)
            }
            Spacer(Modifier.width(10.dp))
            RmoIconBadge(Icons.Default.Terminal, RmoColors.EmeraldGlow, Color(0xFF0D2820))
        }
    }
}

@Composable
fun DeviceInfoDialog(vm: RmoViewModel) {
    if (!vm.showInfoDialog) return
    val s = vm.localSnapshot
    val matched = vm.matchedDeviceSpec
    val chip = vm.matchedChipsetSpec
    AlertDialog(
        onDismissRequest = { vm.showInfoDialog = false },
        title = { Text("معلومات الجهاز والمعرّفات التلقائية") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("الجهاز المحلي: ${s.manufacturer} ${s.model}", fontWeight = FontWeight.Bold)
                Text("النظام: Android ${s.androidVersion} (SDK ${s.sdkInt})")
                Text("اللوحة / المعمارية: ${s.board} / ${s.abis}")
                Text("البطارية: ${s.batteryLevel}% (${s.batteryTempC}°C)")
                Text("حالة الجذر: ${s.rootStatus}")
                if (matched != null) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("تطابق قاعدة البيانات الداخلية:", color = RmoColors.EmeraldGlow, fontWeight = FontWeight.Bold)
                    Text("${matched.marketingName} (${matched.modelNumber}) • ${matched.codename}")
                    Text("A/B Slots: ${if (matched.aBSlots) "مدعوم" else "غير مدعوم"}")
                }
                if (chip != null) {
                    Text("المعالج: ${chip.name} (${chip.modelCode})")
                }
                if (vm.usbDevices.isNotEmpty()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    vm.usbDevices.forEach { d ->
                        Text("OTG: ${d.vendorName} ${d.productName} [${d.detectedMode}]", color = RmoColors.CyanAccent)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { vm.showInfoDialog = false }) { Text("إغلاق") }
        }
    )
}

@Composable
fun LiveLogModal(vm: RmoViewModel) {
    if (!vm.showLogSheet) return
    Dialog(onDismissRequest = { vm.showLogSheet = false }) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF0A1211),
            border = BorderStroke(1.dp, RmoColors.EmeraldGlow.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.78f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("RMO Live Output", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = RmoColors.EmeraldGlow)
                    Row {
                        TextButton(onClick = { vm.exportReport("TXT") }) { Text("TXT") }
                        TextButton(onClick = { vm.exportReport("JSON") }) { Text("JSON") }
                        IconButton(onClick = { vm.showLogSheet = false }) {
                            Icon(Icons.Default.Close, null, tint = Color.White)
                        }
                    }
                }
                HorizontalDivider(color = RmoColors.BorderSubtle)
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(vm.liveLogs) { line ->
                        Text(
                            text = line,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = when {
                                line.contains("ERR") || line.contains("FAIL") -> Color(0xFFFF6B6B)
                                line.contains("✓") || line.contains("OKAY") -> RmoColors.EmeraldGlow
                                else -> Color(0xFFD2EBE6)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RootTerminalModal(vm: RmoViewModel) {
    if (!vm.showRootTerminal) return
    val bootPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.processRootBootImage(uri)
    }

    Dialog(onDismissRequest = { vm.showRootTerminal = false }) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF0A1014),
            border = BorderStroke(1.dp, Color(0xFFFF4D6D).copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.82f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { vm.showRootTerminal = false }) {
                        Icon(Icons.Default.Close, null, tint = Color.White)
                    }
                    Text(vm.rootTerminalTitle, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 17.sp)
                    RmoIconBadge(Icons.Default.Security, Color(0xFFFF4D6D), Color(0xFF2D1219))
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${(vm.rootProgress * 100).toInt()}%", color = Color.White, fontSize = 12.sp)
                    Text(vm.rootStageLabel, color = Color(0xFFFF4D6D), fontSize = 12.sp)
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { vm.rootProgress },
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFFFF4D6D)
                )
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF060A0D),
                    border = BorderStroke(1.dp, Color(0xFF1F2B33)),
                    modifier = Modifier.weight(1f)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(vm.rootTerminalLines) { line ->
                            Text(
                                text = line,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = Color(0xFFDCE7EE)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { bootPicker.launch(arrayOf("*/*")) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B4FF), contentColor = Color.White),
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("SELECT BOOT.IMG", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
