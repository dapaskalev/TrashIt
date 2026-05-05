package com.example.trashit

// ─── НАВИГАЦИОННИ ЕКРАНИ ──────────────────────────────────────────────────────
// Всички възможни екрани в приложението
sealed class Screen {
    object Login : Screen()
    object Register : Screen()
    object Home : Screen()          // начален екран след логин
    object Scanner : Screen()       // QR скенер
    object MyReports : Screen()     // моите сигнали
    object OperatorPanel : Screen() // операторски панел
    data class ReportForm(val trashCanId: String) : Screen()
    object Success : Screen()
}

// ─── ОПЕРАТОР ИМЕЙЛ ───────────────────────────────────────────────────────────
// При логване с този имейл се отваря операторският панел
const val OPERATOR_EMAIL = "operator@trashit.bg"
