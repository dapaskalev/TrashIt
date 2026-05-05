package com.example.trashit

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
// Problem types the user can choose from
enum class ProblemType(val label: String) {
    OVERFLOWING("Препълнена"),
    TIPPED_OVER("Преобърната"),
    ON_FIRE("В пожар"),
    LID_STUCK("Капакът не се отваря"),
    BROKEN_WHEELS("Счупени колела"),
    TRASH_AROUND("Боклук около нея"),
    TECHNICAL("Техническа неизправност"),
    OTHER("Друго")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportFormScreen(
    // The QR code value scanned from the trash can
    trashCanId: String,
    // Called when the user hits "Scan Again"
    onScanAgain: () -> Unit,
    // Called when the user successfully submits a report
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    // ─── STATE ───────────────────────────────────────────────────────────────
    // Tracks which problem type the user selected
    var selectedProblem by remember { mutableStateOf<ProblemType?>(null) }
    // Tracks what the user types in the description field
    var description by remember { mutableStateOf("") }
    // Controls whether to show the "please select a problem" error
    var showError by remember { mutableStateOf(false) }

    // ─── SCROLLABLE LAYOUT ───────────────────────────────────────────────────
    // Makes the whole screen scrollable in case content is taller than the screen
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // ─── HEADER ──────────────────────────────────────────────────────────
        Text(
            text = "Подай сигнал",
            style = MaterialTheme.typography.headlineMedium
        )

        // Shows which trash can was scanned
        Text(
            text = "Кофа ID: $trashCanId",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        HorizontalDivider()

        // ─── PROBLEM TYPE SELECTOR ────────────────────────────────────────────
        Text(
            text = "Вид на проблема",
            style = MaterialTheme.typography.titleMedium
        )

// Controls whether the dropdown is open or closed
        var expanded by remember { mutableStateOf(false) }

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            // This is the text field that shows the selected problem
            OutlinedTextField(
                value = selectedProblem?.label ?: "",
                onValueChange = {},
                readOnly = true,
                placeholder = { Text("Изберете проблем...") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true)
            )

            // The dropdown list of options
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                ProblemType.entries.forEach { problem ->
                    DropdownMenuItem(
                        text = { Text(problem.label) },
                        onClick = {
                            selectedProblem = problem
                            expanded = false
                            showError = false
                        }
                    )
                }
            }
        }
        // Shows an error if user tries to submit without selecting a problem
        if (showError) {
            Text(
                text = "Моля изберете вид на проблема",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        HorizontalDivider()

        // ─── DESCRIPTION FIELD ───────────────────────────────────────────────
        Text(
            text = "Допълнителни подробности (по избор)",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            placeholder = { Text("Опишете проблема...") },
            maxLines = 5
        )

        Spacer(modifier = Modifier.height(8.dp))

        // ─── SUBMIT BUTTON ───────────────────────────────────────────────────
        Button(
            onClick = {
                if (selectedProblem == null) {
                    // Don't allow submission without a problem type selected
                    showError = true
                } else {
                    // Create a repository instance and save the report to Firestore
                    val repository = FirestoreRepository()
                    repository.saveReport(
                        trashCanId = trashCanId,        // the scanned QR code value
                        problemType = selectedProblem!!.label,  // the selected problem
                        description = description,       // the typed description
                        onSuccess = { onSubmit() },      // go to success screen if saved
                        onFailure = { onSubmit() }       // still go to success screen if failed, we'll handle errors later
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Изпрати сигнал")
        }

        // ─── SCAN AGAIN BUTTON ───────────────────────────────────────────────
        OutlinedButton(
            onClick = onScanAgain,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Сканирай отново")
        }
    }
}