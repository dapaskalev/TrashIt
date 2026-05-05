package com.example.trashit

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun SuccessScreen(
    // Called when the user wants to scan another QR code
    onScanAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    // ─── CENTERED LAYOUT ─────────────────────────────────────────────────────
    // Everything is centered on the screen
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {

            // ─── SUCCESS ICON ─────────────────────────────────────────────
            // Large checkmark emoji as a simple success indicator
            // We'll replace this with a proper icon when we style the app later
            Text(
                text = "✅",
                style = MaterialTheme.typography.displayLarge
            )

            // ─── SUCCESS MESSAGE ──────────────────────────────────────────
            Text(
                text = "Сигналът е изпратен!",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Благодарим ви, че помагате да пазим града чист.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            // ─── SCAN AGAIN BUTTON ────────────────────────────────────────
            Button(
                onClick = onScanAgain,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Сканирай друга кофа")
            }
        }
    }
}