package com.rmo.flashtool

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rmo.flashtool.ui.screens.*
import com.rmo.flashtool.ui.theme.RmoFlashToolTheme
import com.rmo.flashtool.viewmodel.MainTab
import com.rmo.flashtool.viewmodel.RmoViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RmoFlashToolTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    RmoAppRoot()
                }
            }
        }
    }
}

@Composable
fun RmoAppRoot(vm: RmoViewModel = viewModel()) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF061612), Color(0xFF040808), Color(0xFF040B0A))
                )
            )
            .systemBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            RmoHeaderCard(vm)
            Box(modifier = Modifier.weight(1f)) {
                when (vm.activeTab) {
                    MainTab.FLASHING -> FlashingTabScreen(vm)
                    MainTab.PARTITION -> PartitionTabScreen(vm)
                    MainTab.SIDELOAD -> SideloadTabScreen(vm)
                    MainTab.TOOLS -> ToolsTabScreen(vm)
                }
            }
        }

        Box(modifier = Modifier.align(Alignment.BottomCenter)) {
            FloatingBottomBar(
                activeTab = vm.activeTab,
                onSelect = { vm.selectTab(it) }
            )
        }

        DeviceInfoDialog(vm)
        LiveLogModal(vm)
        RootTerminalModal(vm)
    }
}
