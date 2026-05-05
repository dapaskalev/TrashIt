package com.example.trashit

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth

@Composable
fun HomeScreen(
    onNavigateToScanner: () -> Unit,
    onNavigateToMyReports: () -> Unit,
    onLogout: () -> Unit,
    onExitApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    // ─── ТЕКУЩ ПОТРЕБИТЕЛ ─────────────────────────────────────────────────────
    val currentUser = FirebaseAuth.getInstance().currentUser
    // Взима първата буква от имейла за показване в кръгчето
    val emailInitial = currentUser?.email?.firstOrNull()?.uppercaseChar()?.toString() ?: "?"

    // ─── СТРАНИЧНО МЕНЮ СЪСТОЯНИЕ ─────────────────────────────────────────────
    var isMenuOpen by remember { mutableStateOf(false) }

    // ─── ДИАЛОГ ЗА ИЗХОД ─────────────────────────────────────────────────────
    var showExitDialog by remember { mutableStateOf(false) }

    // ─── БУТОН НАЗАД ─────────────────────────────────────────────────────────
    // На началния екран бутонът назад пита дали искаш да напуснеш приложението
    BackHandler {
        if (isMenuOpen) {
            isMenuOpen = false
        } else {
            showExitDialog = true
        }
    }

    // ─── ДИАЛОГ ЗА ПОТВЪРЖДЕНИЕ НА ИЗХОД ─────────────────────────────────────
    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Изход от приложението") },
            text = { Text("Сигурни ли сте, че искате да напуснете приложението?") },
            confirmButton = {
                TextButton(onClick = {
                    showExitDialog = false
                    onExitApp()
                }) {
                    Text("Да", color = Color(0xFF2E7D32))
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("Не")
                }
            }
        )
    }

    Box(modifier = modifier.fillMaxSize()) {

        // ─── ОСНОВЕН ЕКРАН ────────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFAFAF5)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // ─── ГОРНА ЛЕНТА ──────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2E7D32))
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                // Заглавие на приложението
                Text(
                    text = "🗑️ TrashIt",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color(0xFFA5D6A7),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Center)
                )

                // ─── КРЪГЧЕ БУТОН ГОРЕ ВДЯСНО ─────────────────────────────────
                // Показва първата буква от имейла — при натискане отваря менюто
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(40.dp)
                        .background(Color(0xFFA5D6A7), CircleShape)
                        .clickable { isMenuOpen = !isMenuOpen },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = emailInitial,
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            }

            // ─── ЦЕНТРАЛНА ЗОНА ───────────────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "🗑️",
                    fontSize = 80.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Добре дошли!",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Помогнете да пазим града чист",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF5A5A5A),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(48.dp))

                // ─── БУТОН ПОДАЙ НОВ СИГНАЛ ──────────────────────────────────
                Button(
                    onClick = onNavigateToScanner,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2E7D32)
                    )
                ) {
                    Text(
                        text = "📷  Подай нов сигнал",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // ─── ЗАТЪМНЕН ФОНОВ СЛОЙ ПРИ ОТВОРЕНО МЕНЮ ───────────────────────────
        if (isMenuOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x66000000))
                    .clickable { isMenuOpen = false }
            )
        }

        // ─── СТРАНИЧНО МЕНЮ ───────────────────────────────────────────────────
        // Плъзга от дясно при натискане на кръгчето
        AnimatedVisibility(
            visible = isMenuOpen,
            enter = slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(300)
            ),
            exit = slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(300)
            ),
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            Column(
                modifier = Modifier
                    .width(260.dp)
                    .fillMaxHeight()
                    .background(Color.White)
                    .padding(top = 80.dp, start = 16.dp, end = 16.dp)
            ) {
                // ─── ИМЕЙЛ НА ПОТРЕБИТЕЛЯ ─────────────────────────────────────
                Text(
                    text = currentUser?.email ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF5A5A5A),
                    modifier = Modifier.padding(bottom = 24.dp, start = 8.dp)
                )

                HorizontalDivider()
                Spacer(modifier = Modifier.height(16.dp))

                // ─── МОИТЕ СИГНАЛИ ────────────────────────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            isMenuOpen = false
                            onNavigateToMyReports()
                        }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("📋", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Моите сигнали",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // ─── ИЗХОД ────────────────────────────────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            isMenuOpen = false
                            FirebaseAuth.getInstance().signOut()
                            onLogout()
                        }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🚪", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Изход",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFB00020)
                    )
                }
            }
        }
    }
}
