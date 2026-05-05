package com.example.trashit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.text.SimpleDateFormat
import java.util.*

// ─── МОДЕЛ НА СИГНАЛ ──────────────────────────────────────────────────────────
data class Report(
    val id: String = "",
    val trashCanId: String = "",
    val problemType: String = "",
    val description: String = "",
    val timestamp: Long = 0L,
    val resolved: Boolean = false,
    val userEmail: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyReportsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    // ─── ДАННИ ────────────────────────────────────────────────────────────────
    val currentUser = FirebaseAuth.getInstance().currentUser
    val db = FirebaseFirestore.getInstance()
    var reports by remember { mutableStateOf<List<Report>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // ─── ЗАРЕЖДАНЕ НА СИГНАЛИТЕ ───────────────────────────────────────────────
    // Взима само сигналите на текущия потребител, сортирани по дата
    LaunchedEffect(Unit) {
        db.collection("reports")
            .whereEqualTo("userEmail", currentUser?.email ?: "")
            // ─── ПРЕМАХНАТО: .orderBy("timestamp", Query.Direction.DESCENDING)
            // Сортираме в кода след зареждане — избягва нужда от индекс
            .addSnapshotListener { snapshot, error ->
                isLoading = false
                reports = snapshot?.documents?.map { doc ->
                    Report(
                        id = doc.id,
                        trashCanId = doc.getString("trashCanId") ?: "",
                        problemType = doc.getString("problemType") ?: "",
                        description = doc.getString("description") ?: "",
                        timestamp = doc.getLong("timestamp") ?: 0L,
                        resolved = doc.getBoolean("resolved") ?: false,
                        userEmail = doc.getString("userEmail") ?: ""
                    )
                }
                    // ─── СОРТИРАНЕ В КОДА ─────────────────────────────────────────
                    // Най-новите сигнали първо
                    ?.sortedByDescending { it.timestamp }
                    ?: emptyList()
            }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFAFAF5))
    ) {
        // ─── ГОРНА ЛЕНТА ──────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF2E7D32))
                .padding(horizontal = 8.dp, vertical = 12.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад",
                    tint = Color.White
                )
            }
            Text(
                text = "Моите сигнали",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // ─── СЪДЪРЖАНИЕ ───────────────────────────────────────────────────────
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF2E7D32))
            }
        } else if (reports.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📭", fontSize = 64.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Нямате подадени сигнали",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFF5A5A5A)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(reports) { report ->
                    ReportCard(report = report)
                }
            }
        }
    }
}

// ─── КАРТА НА СИГНАЛ ──────────────────────────────────────────────────────────
// Визуализира един сигнал като карта
@Composable
fun ReportCard(report: Report) {
    val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    val dateString = dateFormat.format(Date(report.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F0E8)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // ─── ГОРЕН РЕД — ВИД ПРОБЛЕМ И СТАТУС ────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = report.problemType,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1B1B1B),
                    modifier = Modifier.weight(1f)
                )
                // ─── СТАТУС ЧИПЧЕ ──────────────────────────────────────────
                // Зелено = решен, оранжево = отворен
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (report.resolved) Color(0xFF4CAF50) else Color(0xFFFF9800)
                ) {
                    Text(
                        text = if (report.resolved) "Решен" else "Отворен",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ─── КОФА ID ──────────────────────────────────────────────────────
            Text(
                text = "📍 ${report.trashCanId.take(40)}${if (report.trashCanId.length > 40) "..." else ""}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF5A5A5A)
            )

            // ─── ОПИСАНИЕ ─────────────────────────────────────────────────────
            if (report.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = report.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF1B1B1B)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = Color(0xFFE0D8CC))
            Spacer(modifier = Modifier.height(8.dp))

            // ─── ДАТА ─────────────────────────────────────────────────────────
            Text(
                text = "🕐 $dateString",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF5A5A5A)
            )
        }
    }
}
