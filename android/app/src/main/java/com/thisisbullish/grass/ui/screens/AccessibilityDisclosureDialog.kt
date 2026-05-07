package com.thisisbullish.grass.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.thisisbullish.grass.ui.theme.*

@Composable
fun AccessibilityDisclosureDialog(
    onAgree: () -> Unit,
    onDecline: () -> Unit
) {
    var showInstructions by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDecline,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(GradientStart, GradientEnd)
                    )
                )
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            if (!showInstructions) {
                DisclosureStep(
                    onAgree = { showInstructions = true },
                    onDecline = onDecline
                )
            } else {
                InstructionStep(
                    onOpenSettings = onAgree,
                    onBack = { showInstructions = false }
                )
            }
        }
    }
}

@Composable
private fun DisclosureStep(
    onAgree: () -> Unit,
    onDecline: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(White10)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Accessibility permission for GRASS",
            color = White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DisclosureParagraph(
                "GRASS uses Android Accessibility Service to detect when you open " +
                "an app you have chosen to block during an active focus session."
            )

            DisclosureParagraph(
                "This lets GRASS show the blocking screen and keep selected " +
                "distracting apps paused until you unlock your session with your NFC tag."
            )

            DisclosureParagraph(
                "GRASS does not use Accessibility Service to read your messages, " +
                "passwords, contacts, photos, payment details, or private content."
            )

            DisclosureParagraph(
                "GRASS does not sell this data or use it for advertising. " +
                "Accessibility access is used only for the app-blocking feature " +
                "you choose to enable."
            )

            DisclosureParagraph(
                "You can disable this permission at any time in Android Settings."
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onAgree,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentTeal
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "Agree and continue",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onDecline,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = White80
            ),
            border = BorderStroke(1.dp, White40),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "Not now",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
private fun InstructionStep(
    onOpenSettings: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(White10)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "How to enable GRASS",
            color = White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Text(
            text = "Android requires you to enable this in Settings.\nFollow these steps:",
            color = White60,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            InstructionRow(
                stepNumber = "1",
                text = buildAnnotatedString {
                    append("Find ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = White)) {
                        append("\"Grass\"")
                    }
                    append(" in the list of services")
                }
            )

            InstructionRow(
                stepNumber = "2",
                text = buildAnnotatedString {
                    append("Tap on ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = White)) {
                        append("Grass")
                    }
                    append(" to open its settings")
                }
            )

            InstructionRow(
                stepNumber = "3",
                text = buildAnnotatedString {
                    append("Toggle the ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = White)) {
                        append("switch ON")
                    }
                }
            )

            InstructionRow(
                stepNumber = "4",
                text = buildAnnotatedString {
                    append("Tap ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = White)) {
                        append("Allow")
                    }
                    append(" on the confirmation dialog")
                }
            )

            InstructionRow(
                stepNumber = "5",
                text = buildAnnotatedString {
                    append("Press ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = White)) {
                        append("Back")
                    }
                    append(" to return to GRASS")
                }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onOpenSettings,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentTeal
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "Open Accessibility Settings",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = White80
            ),
            border = BorderStroke(1.dp, White40),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "Go back",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
private fun InstructionRow(
    stepNumber: String,
    text: androidx.compose.ui.text.AnnotatedString
) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(AccentTeal),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stepNumber,
                color = White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = text,
            color = White80,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            modifier = Modifier
                .weight(1f)
                .padding(top = 3.dp)
        )
    }
}

@Composable
private fun DisclosureParagraph(text: String) {
    Text(
        text = text,
        color = White80,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        textAlign = TextAlign.Start,
        modifier = Modifier.fillMaxWidth()
    )
}
