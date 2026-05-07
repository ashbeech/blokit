package com.thisisbullish.grass

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.thisisbullish.grass.nfc.NFCManager
import com.thisisbullish.grass.ui.screens.AccessibilityDisclosureDialog
import com.thisisbullish.grass.ui.screens.AppSelectionScreen
import com.thisisbullish.grass.ui.screens.MainScreen
import com.thisisbullish.grass.ui.screens.NfcScanDialog
import com.thisisbullish.grass.ui.screens.PermissionsScreen
import com.thisisbullish.grass.ui.theme.GrassTheme
import com.thisisbullish.grass.viewmodel.GrassViewModel

class MainActivity : ComponentActivity() {
    
    private lateinit var nfcManager: NFCManager
    private var grassViewModel: GrassViewModel? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        nfcManager = NFCManager(this)
        
        setContent {
            GrassTheme {
                val viewModel: GrassViewModel = viewModel()
                grassViewModel = viewModel
                
                // Set NFC availability
                LaunchedEffect(Unit) {
                    viewModel.setNfcAvailable(nfcManager.isNfcAvailable && nfcManager.isNfcEnabled)
                    
                    // Set NFC callback
                    nfcManager.setOnTagScannedListener { tagId ->
                        viewModel.onNfcTagScanned(tagId)
                        Toast.makeText(this@MainActivity, "NFC tag detected!", Toast.LENGTH_SHORT).show()
                    }
                }
                
                // Show NFC not available warning
                LaunchedEffect(Unit) {
                    if (!nfcManager.isNfcAvailable) {
                        Toast.makeText(
                            this@MainActivity,
                            "NFC not available - using button tap instead",
                            Toast.LENGTH_LONG
                        ).show()
                    } else if (!nfcManager.isNfcEnabled) {
                        Toast.makeText(
                            this@MainActivity,
                            "Please enable NFC in settings",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
                
                val uiState by viewModel.uiState.collectAsState()
                val navController = rememberNavController()
                var showAccessibilityDisclosure by remember { mutableStateOf(false) }
                
                // Error dialog
                uiState.errorMessage?.let { error ->
                    AlertDialog(
                        onDismissRequest = { viewModel.clearError() },
                        title = { Text("Error") },
                        text = { Text(error) },
                        confirmButton = {
                            TextButton(onClick = { viewModel.clearError() }) {
                                Text("OK")
                            }
                        }
                    )
                }
                
                // Accessibility prominent disclosure dialog
                if (showAccessibilityDisclosure) {
                    AccessibilityDisclosureDialog(
                        onAgree = {
                            showAccessibilityDisclosure = false
                            startActivity(viewModel.getAccessibilitySettingsIntent())
                        },
                        onDecline = {
                            showAccessibilityDisclosure = false
                        }
                    )
                }
                
                // NFC Scan Dialog (mimics iOS NFC scan session)
                NfcScanDialog(
                    isVisible = uiState.isWaitingForNfc,
                    isBlocking = uiState.isBlocking,
                    onDismiss = { viewModel.cancelNfcScan() }
                )
                
                NavHost(
                    navController = navController,
                    startDestination = "main"
                ) {
                    composable("main") {
                        MainScreen(
                            uiState = uiState,
                            onToggle = { viewModel.requestNfcScan() },
                            onConfigureApps = { navController.navigate("apps") },
                            onSetupPermissions = { navController.navigate("permissions") },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    
                    composable("apps") {
                        AppSelectionScreen(
                            apps = uiState.installedApps,
                            onAppToggled = { packageName -> viewModel.toggleAppBlocked(packageName) },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    
                    composable("permissions") {
                        PermissionsScreen(
                            uiState = uiState,
                            onAccessibilityClick = {
                                showAccessibilityDisclosure = true
                            },
                            onOverlayClick = {
                                startActivity(viewModel.getOverlaySettingsIntent())
                            },
                            onDeviceAdminClick = {
                                startActivity(viewModel.getDeviceAdminIntent())
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
        
        // Handle NFC intent that launched the activity
        handleIntent(intent)
    }
    
    override fun onResume() {
        super.onResume()
        nfcManager.enableForegroundDispatch()
        grassViewModel?.checkPermissions()
        
        // Update NFC availability in case it changed
        grassViewModel?.setNfcAvailable(nfcManager.isNfcAvailable && nfcManager.isNfcEnabled)
    }
    
    override fun onPause() {
        super.onPause()
        nfcManager.disableForegroundDispatch()
    }
    
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }
    
    private fun handleIntent(intent: Intent) {
        if (nfcManager.handleIntent(intent)) {
            // NFC tag was handled - the callback will trigger the scan completion
        }
    }
}
