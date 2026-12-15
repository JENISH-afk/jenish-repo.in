package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.Bed
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppStrings
import com.example.ui.HospitalViewModel
import com.example.ui.screens.BedsAndStockScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OpdQueueScreen
import com.example.ui.screens.SmartVitalsScreen
import com.example.ui.theme.CriticalRed
import com.example.ui.theme.SmartHospitalTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmartHospitalTheme {
                SmartHospitalApp()
            }
        }
    }
}

private data class NavTab(
    val index: Int,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartHospitalApp(
    viewModel: HospitalViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(state.isGujarati) { AppStrings(state.isGujarati) }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }

    val tabs = listOf(
        NavTab(0, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
        NavTab(1, strings.navOpd, Icons.Filled.ConfirmationNumber, Icons.Outlined.ConfirmationNumber, "nav_opd"),
        NavTab(2, strings.navVitals, Icons.Filled.MonitorHeart, Icons.Outlined.MonitorHeart, "nav_vitals"),
        NavTab(3, strings.navBeds, Icons.Filled.Bed, Icons.Outlined.Bed, "nav_beds")
    )

    if (state.showSosDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissSosDialog() },
            icon = {
                Icon(
                    imageVector = Icons.Default.Emergency,
                    contentDescription = strings.sosDispatchedTitle,
                    tint = CriticalRed,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = strings.sosDispatchedTitle,
                    fontWeight = FontWeight.Bold,
                    color = CriticalRed
                )
            },
            text = {
                val msg = state.sosReservedBedCode?.let { strings.sosBedReserved(it) }
                    ?: strings.sosNoBed()
                Text(text = msg)
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.dismissSosDialog() },
                    colors = ButtonDefaults.buttonColors(containerColor = CriticalRed),
                    modifier = Modifier.testTag("sos_dialog_ok")
                ) {
                    Text(strings.okClose)
                }
            }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalHospital,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = strings.appTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    actions = {
                        FilledTonalButton(
                            onClick = { viewModel.toggleLanguage() },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .testTag("language_toggle")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Translate,
                                contentDescription = "Switch Language",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (state.isGujarati) "EN" else "ગુજ",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        IconButton(
                            onClick = {
                                viewModel.resetDemo()
                                scope.launch { snackbarHostState.showSnackbar(strings.resetToast) }
                            },
                            modifier = Modifier.testTag("reset_demo_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.RestartAlt,
                                contentDescription = strings.resetDemo
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar {
                        tabs.forEach { tab ->
                            val selected = selectedTab == tab.index
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectedTab = tab.index },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideScreen) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        tabs.forEach { tab ->
                            val selected = selectedTab == tab.index
                            NavigationRailItem(
                                selected = selected,
                                onClick = { selectedTab = tab.index },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Crossfade(
                        targetState = selectedTab,
                        modifier = Modifier.widthIn(max = 840.dp),
                        label = "tab_crossfade"
                    ) { tab ->
                        when (tab) {
                            0 -> HomeScreen(
                                state = state,
                                strings = strings,
                                onNavigateTab = { selectedTab = it },
                                onTriggerSos = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.triggerSos()
                                }
                            )
                            1 -> OpdQueueScreen(
                                state = state,
                                strings = strings,
                                onIssueToken = { name, age, dept, prio ->
                                    viewModel.addOpdToken(name, age, dept, prio) { code ->
                                        scope.launch {
                                            snackbarHostState.showSnackbar(strings.tokenIssuedMsg(code))
                                        }
                                    }
                                },
                                onCallNext = { viewModel.callNextPatient() },
                                onDeleteToken = { viewModel.deleteToken(it) }
                            )
                            2 -> SmartVitalsScreen(
                                state = state,
                                strings = strings,
                                onSaveReading = { label, temp, spo2, hr, bp ->
                                    viewModel.saveVitalCheck(label, temp, spo2, hr, bp)
                                    scope.launch {
                                        snackbarHostState.showSnackbar(strings.readingSavedToast)
                                    }
                                }
                            )
                            else -> BedsAndStockScreen(
                                state = state,
                                strings = strings,
                                onCycleBed = { viewModel.cycleBed(it) },
                                onAdjustSupply = { supply, delta -> viewModel.adjustSupply(supply, delta) }
                            )
                        }
                    }
                }
            }
        }
    }
}
