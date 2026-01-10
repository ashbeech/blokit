package com.thisisbullish.grass.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.thisisbullish.grass.R
import com.thisisbullish.grass.ui.theme.*

/**
 * Full-screen dialog that shows "Waiting for NFC tag" animation.
 * Mimics iOS NFC scan session behavior.
 */
@Composable
fun NfcScanDialog(
    isVisible: Boolean,
    isBlocking: Boolean,
    onDismiss: () -> Unit
) {
    if (!isVisible) return
    
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            GradientStart.copy(alpha = 0.95f),
                            GradientEnd.copy(alpha = 0.95f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp)
            ) {
                // Animated NFC icon with pulsing waves
                NfcPulsingAnimation()
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Text(
                    text = stringResource(R.string.ready_to_scan),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = White
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = if (isBlocking) {
                        stringResource(R.string.hold_near_grass_deactivate)
                    } else {
                        stringResource(R.string.hold_near_grass_activate)
                    },
                    fontSize = 16.sp,
                    color = White80,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(48.dp))
                
                // Cancel button
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(White20)
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.cancel),
                        color = White,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun NfcPulsingAnimation() {
    val infiniteTransition = rememberInfiniteTransition(label = "nfc_pulse")
    
    // Pulsing animation for the waves
    val scale1 by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale1"
    )
    
    val alpha1 by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha1"
    )
    
    val scale2 by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseOut, delayMillis = 200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale2"
    )
    
    val alpha2 by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseOut, delayMillis = 200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha2"
    )
    
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(200.dp)
    ) {
        // Outer pulse ring
        Box(
            modifier = Modifier
                .size(180.dp)
                .scale(scale2)
                .alpha(alpha2)
                .clip(CircleShape)
                .background(AccentTeal.copy(alpha = 0.3f))
        )
        
        // Inner pulse ring
        Box(
            modifier = Modifier
                .size(140.dp)
                .scale(scale1)
                .alpha(alpha1)
                .clip(CircleShape)
                .background(AccentTeal.copy(alpha = 0.5f))
        )
        
        // Center circle with icon
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(AccentTeal, AccentTealDark)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_nfc_waves),
                contentDescription = null,
                modifier = Modifier.size(50.dp),
                tint = White
            )
        }
    }
}

