package com.thisisbullish.grass.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thisisbullish.grass.R
import com.thisisbullish.grass.ui.theme.*
import com.thisisbullish.grass.viewmodel.GrassUiState

@Composable
fun MainScreen(
    uiState: GrassUiState,
    onToggle: () -> Unit,
    onConfigureApps: () -> Unit,
    onSetupPermissions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradientColors by remember(uiState.isBlocking) {
        derivedStateOf {
            if (uiState.isBlocking) {
                listOf(LockedGradientStart, LockedGradientEnd)
            } else {
                listOf(GradientStart, GradientEnd)
            }
        }
    }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = gradientColors
                )
            )
    ) {
        if (uiState.isBlocking) {
            LockedView(
                elapsedTime = uiState.elapsedTime,
                onUnlock = onToggle
            )
        } else {
            HomeView(
                uiState = uiState,
                onToggle = onToggle,
                onConfigureApps = onConfigureApps,
                onSetupPermissions = onSetupPermissions
            )
        }
    }
}

@Composable
private fun HomeView(
    uiState: GrassUiState,
    onToggle: () -> Unit,
    onConfigureApps: () -> Unit,
    onSetupPermissions: () -> Unit
) {
    val needsPermissions = !uiState.hasAccessibilityPermission || !uiState.hasOverlayPermission
    val canStart = uiState.hasConfiguredApps && !needsPermissions
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        
        // Lock open icon
        Icon(
            painter = painterResource(id = R.drawable.ic_lock_open),
            contentDescription = null,
            modifier = Modifier.size(60.dp),
            tint = White80
        )
        
        Spacer(modifier = Modifier.height(20.dp))
        
        // Permission setup button (if needed)
        if (needsPermissions) {
            Button(
                onClick = onSetupPermissions,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StatusOrange
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "Setup Permissions",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(8.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
        }
        
        // Configure Apps button
        Button(
            onClick = onConfigureApps,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = White20
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_apps_badge),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.configure_apps),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(8.dp)
            )
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Main action button
        Box(
            modifier = Modifier
                .size(180.dp)
                .shadow(
                    elevation = 20.dp,
                    shape = CircleShape,
                    ambientColor = AccentTeal.copy(alpha = 0.5f),
                    spotColor = AccentTeal.copy(alpha = 0.5f)
                )
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(AccentTeal, AccentTealDark)
                    )
                )
                .then(
                    if (canStart) Modifier else Modifier.background(Color.Gray.copy(alpha = 0.5f))
                ),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = onToggle,
                enabled = canStart,
                modifier = Modifier.fillMaxSize(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent
                ),
                shape = CircleShape
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_nfc_waves),
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.engage_grass),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = White,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Status
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(StatusGreen)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.not_touching_grass),
                color = White80,
                fontSize = 14.sp
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = if (!uiState.hasConfiguredApps) {
                "Configure which apps to block"
            } else {
                "${uiState.blockedApps.size} apps selected"
            },
            color = White60,
            fontSize = 12.sp
        )
        
        Spacer(modifier = Modifier.height(60.dp))
    }
}

@Composable
private fun LockedView(
    elapsedTime: String,
    onUnlock: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(60.dp))
        
        // Lock icon
        Icon(
            painter = painterResource(id = R.drawable.ic_lock_closed),
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = White
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = stringResource(R.string.touching_grass),
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = White,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Timer
        Text(
            text = elapsedTime,
            fontSize = 48.sp,
            fontWeight = FontWeight.Light,
            fontFamily = FontFamily.Monospace,
            color = White
        )
        
        Spacer(modifier = Modifier.weight(1f))
        
        // NFC unlock button
        Box(
            modifier = Modifier
                .size(180.dp)
                .clip(CircleShape)
                .background(White10)
                .then(
                    Modifier.background(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.Transparent, White20)
                        ),
                        shape = CircleShape
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = onUnlock,
                modifier = Modifier.fillMaxSize(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                ),
                shape = CircleShape
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_nfc_waves),
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = White80
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.deactivate_grass),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = White80,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.place_phone_to_grass),
                        fontSize = 11.sp,
                        color = White40,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(60.dp))
    }
}
