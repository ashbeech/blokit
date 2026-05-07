package com.thisisbullish.grass.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thisisbullish.grass.ui.theme.*
import com.thisisbullish.grass.viewmodel.GrassUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionsScreen(
    uiState: GrassUiState,
    onAccessibilityClick: () -> Unit,
    onOverlayClick: () -> Unit,
    onDeviceAdminClick: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(GradientStart, GradientEnd)
                )
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            TopAppBar(
                title = {
                    Text(
                        text = "Setup Permissions",
                        color = White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GradientStart.copy(alpha = 0.8f)
                )
            )
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Grass needs these permissions to block apps effectively:",
                    color = White80,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                // Accessibility Permission
                PermissionCard(
                    title = "Accessibility Service",
                    description = "Detects when blocked apps are opened",
                    isGranted = uiState.hasAccessibilityPermission,
                    isRequired = true,
                    onClick = onAccessibilityClick
                )
                
                // Overlay Permission
                PermissionCard(
                    title = "Display Over Apps",
                    description = "Shows the blocking screen",
                    isGranted = uiState.hasOverlayPermission,
                    isRequired = true,
                    onClick = onOverlayClick
                )
                
                // Device Admin (optional for strict mode)
                PermissionCard(
                    title = "Device Administrator",
                    description = "Prevents uninstallation (Strict Mode)",
                    isGranted = uiState.isDeviceAdminEnabled,
                    isRequired = false,
                    onClick = onDeviceAdminClick
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                if (uiState.hasAccessibilityPermission && uiState.hasOverlayPermission) {
                    Text(
                        text = "✓ Required permissions granted!\nYou can now configure and block apps.",
                        color = StatusGreen,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        text = "Grant the required permissions above to use Grass.",
                        color = StatusOrange,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionCard(
    title: String,
    description: String,
    isGranted: Boolean,
    isRequired: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(White10)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (isRequired) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Required",
                        color = StatusOrange,
                        fontSize = 10.sp,
                        maxLines = 1,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(StatusOrange.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                color = White60,
                fontSize = 12.sp
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        if (isGranted) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(StatusGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Granted",
                    tint = White,
                    modifier = Modifier.size(24.dp)
                )
            }
        } else {
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentTeal
                ),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Grant",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

