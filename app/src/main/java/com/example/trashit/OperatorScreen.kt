package com.example.trashit

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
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

// ─── ВИДОВЕ СОРТИРАНЕ ─────────────────────────────────────────────────────────
enum class SortOption(val label: String) {
    DATE_DESC("Най-нови първо"),
    DATE_ASC("Най-стари първо"),
    STATUS_OPEN("Само отворени"),
    STATUS_RESOLVED("Само решени"),
    TYPE("По вид проблем")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OperatorScreen(
    onLogout: () -> Unit,
    onExitApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val db = FirebaseFirestore.getInstance()
    var allReports by remember { mutableStateOf<List<Report>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedSort by remember { mutableStateOf(SortOption.DATE_DESC) }
    var sortExpanded by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }

    // ─── БУТОН НАЗАД ─────────────────────────────────────────────────────────
    androidx.activity.compose.BackHandler {
        showExitDialog = true
    }

    // ─── ДИАЛОГ ЗА ИЗХОД ─────────────────────────────────────────────────────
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

    // ─── ЗАРЕЖДАНЕ НА ВСИЧКИ СИГНАЛИ ─────────────────────────────────────────
    LaunchedEffect(Unit) {
        db.collection("reports")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                isLoading = false
                allReports = snapshot?.documents?.map { doc ->
                    Report(
                        id = doc.id,
                        trashCanId = doc.getString("trashCanId") ?: "",
                        problemType = doc.getString("problemType") ?: "",
                        description = doc.getString("description") ?: "",
                        timestamp = doc.getLong("timestamp") ?: 0L,
                        resolved = doc.getBoolean("resolved") ?: false,
                        userEmail = doc.getString("userEmail") ?: ""
                    )
                } ?: emptyList()
            }
    }

    // ─── ПРИЛОЖИ СОРТИРАНЕ ────────────────────────────────────────────────────
    val displayedReports = remember(allReports, selectedSort) {
        when (selectedSort) {
            SortOption.DATE_DESC -> allReports.sortedByDescending { it.timestamp }
            SortOption.DATE_ASC -> allReports.sortedBy { it.timestamp }
            SortOption.STATUS_OPEN -> allReports.filter { !it.resolved }.sortedByDescending { it.timestamp }
            SortOption.STATUS_RESOLVED -> allReports.filter { it.resolved }.sortedByDescending { it.timestamp }
            SortOption.TYPE -> allReports.sortedBy { it.problemType }
        }
    }

    // ─── БРОЙ ОТВОРЕНИ ────────────────────────────────────────────────────────
    val openCount = allReports.count { !it.resolved }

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
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Column(modifier = Modifier.align(Alignment.CenterStart)) {
                Text(
                    text = "🗑️ TrashIt — Оператор",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFFA5D6A7),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = FirebaseAuth.getInstance().currentUser?.email ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFA5D6A7)
                )
            }
            // ─── БУТОН ИЗХОД ──────────────────────────────────────────────────
            TextButton(
                onClick = {
                    FirebaseAuth.getInstance().signOut()
                    onLogout()
                },
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                Text("Изход", color = Color(0xFFA5D6A7))
            }
        }

        // ─── ОБОБЩЕНИЕ ────────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Карта с брой отворени сигнали
            SummaryCard(
                label = "Отворени",
                count = openCount,
                color = Color(0xFFFF9800),
                modifier = Modifier.weight(1f)
            )
            // Карта с общ брой сигнали
            SummaryCard(
                label = "Общо",
                count = allReports.size,
                color = Color(0xFF2E7D32),
                modifier = Modifier.weight(1f)
            )
            // Карта с брой решени
            SummaryCard(
                label = "Решени",
                count = allReports.size - openCount,
                color = Color(0xFF1565C0),
                modifier = Modifier.weight(1f)
            )
        }

        // ─── СОРТИРАНЕ DROPDOWN ───────────────────────────────────────────────
        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            ExposedDropdownMenuBox(
                expanded = sortExpanded,
                onExpandedChange = { sortExpanded = !sortExpanded }
            ) {
                OutlinedTextField(
                    value = selectedSort.label,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Сортиране") },
                    trailingIcon = {
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true),
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                )
                ExposedDropdownMenu(
                    expanded = sortExpanded,
                    onDismissRequest = { sortExpanded = false }
                ) {
                    SortOption.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option.label) },
                            onClick = {
                                selectedSort = option
                                sortExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // ─── СПИСЪК СЪС СИГНАЛИ ───────────────────────────────────────────────
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF2E7D32))
            }
        } else if (displayedReports.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📭", fontSize = 64.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Няма сигнали за показване",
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
                items(displayedReports) { report ->
                    OperatorReportCard(
                        report = report,
                        onToggleResolved = { reportId, currentStatus ->
                            // Превключва статуса на сигнала
                            db.collection("reports")
                                .document(reportId)
                                .update("resolved", !currentStatus)
                        }
                    )
                }
            }
        }
    }
}

// ─── КАРТА С ОБОБЩЕНИЕ ────────────────────────────────────────────────────────
@Composable
fun SummaryCard(label: String, count: Int, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF5A5A5A)
            )
        }
    }
}

// ─── ОПЕРАТОРСКА КАРТА НА СИГНАЛ ──────────────────────────────────────────────
@Composable
fun OperatorReportCard(
    report: Report,
    onToggleResolved: (String, Boolean) -> Unit
) {
    val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    val dateString = dateFormat.format(Date(report.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (report.resolved) Color(0xFFF1F8E9) else Color(0xFFFFF8E1)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // ─── ГОРЕН РЕД ────────────────────────────────────────────────────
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

            // ─── МЕСТОПОЛОЖЕНИЕ ───────────────────────────────────────────────
            Text(
                text = "📍 ${report.trashCanId.take(50)}${if (report.trashCanId.length > 50) "..." else ""}",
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

            // ─── ПОДАТЕЛ И ДАТА ───────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "👤 ${report.userEmail.take(25)}${if (report.userEmail.length > 25) "..." else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF5A5A5A),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "🕐 $dateString",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF5A5A5A)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ─── БУТОН ПРОМЯНА НА СТАТУС ──────────────────────────────────────
            OutlinedButton(
                onClick = { onToggleResolved(report.id, report.resolved) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (report.resolved) Color(0xFFFF9800) else Color(0xFF4CAF50)
                )
            ) {
                Text(
                    text = if (report.resolved) "Маркирай като отворен" else "Маркирай като решен",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
