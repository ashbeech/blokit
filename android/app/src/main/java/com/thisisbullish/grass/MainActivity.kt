package com.thisisbullish.grass

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.thisisbullish.grass.nfc.NFCManager
import com.thisisbullish.grass.ui.screens.AppSelectionScreen
import com.thisisbullish.grass.ui.screens.MainScreen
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
        
        // Check NFC availability
        if (!nfcManager.isNfcAvailable) {
            Toast.makeText(this, "NFC not available on this device", Toast.LENGTH_LONG).show()
        } else if (!nfcManager.isNfcEnabled) {
            Toast.makeText(this, "Please enable NFC in settings", Toast.LENGTH_LONG).show()
        }
        
        setContent {
            GrassTheme {
                val viewModel: GrassViewModel = viewModel()
                grassViewModel = viewModel
                
                // Set NFC callback
                LaunchedEffect(Unit) {
                    nfcManager.setOnTagScannedListener { tagId ->
                        viewModel.onNfcTagScanned(tagId)
                    }
                }
                
                val uiState by viewModel.uiState.collectAsState()
                val navController = rememberNavController()
                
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
                
                NavHost(
                    navController = navController,
                    startDestination = "main"
                ) {
                    composable("main") {
                        MainScreen(
                            uiState = uiState,
                            onToggle = { viewModel.toggle() },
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
                                startActivity(viewModel.getAccessibilitySettingsIntent())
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
            // NFC tag was handled - the callback will trigger toggle
            Toast.makeText(this, "NFC tag detected!", Toast.LENGTH_SHORT).show()
        }
    }
}

