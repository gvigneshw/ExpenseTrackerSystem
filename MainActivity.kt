package com.example.lab9_working

import android.app.AlertDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    // Budget Tracker Dataset
    data class BudgetEntry(
        val name: String,
        val income: Double,
        val expenses: Double,
        val savingsGoal: Double,
        val monthYear: String
    ) {
        val savings: Double get() = income - expenses
        val savingsProgress: Double get() = if (savingsGoal > 0) (savings / savingsGoal) * 100 else 0.0
        val expenseRatio: Double get() = if (income > 0) (expenses / income) * 100 else 0.0
    }

    // Default data
    private val defaultBudgetData = listOf(
        BudgetEntry("Alice", 3000.0, 2200.0, 1000.0, "June 2025"),
        BudgetEntry("Bob", 4500.0, 3800.0, 800.0, "June 2025"),
        BudgetEntry("Carol", 2800.0, 2100.0, 600.0, "June 2025"),
        BudgetEntry("David", 5200.0, 4100.0, 1500.0, "June 2025"),
        BudgetEntry("Eva", 3800.0, 2900.0, 900.0, "June 2025"),
        BudgetEntry("Frank", 3200.0, 2800.0, 700.0, "June 2025")
    )

    private lateinit var budgetData: MutableList<BudgetEntry>
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: BudgetEntryAdapter
    private lateinit var sharedPrefsHelper: SharedPreferencesHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize SharedPreferences helper
        sharedPrefsHelper = SharedPreferencesHelper(this)

        // Load data from SharedPreferences or use default
        loadBudgetData()

        // Initialize UI elements
        setupUserGreeting()
        setupButtons()
        showDataSummary()
        setupRecyclerView()
    }

    private fun loadBudgetData() {
        budgetData = if (sharedPrefsHelper.hasSavedData()) {
            sharedPrefsHelper.loadBudgetData().toMutableList()
        } else {
            // Save default data for first time
            sharedPrefsHelper.saveBudgetData(defaultBudgetData)
            defaultBudgetData.toMutableList()
        }
    }

    private fun saveBudgetData() {
        sharedPrefsHelper.saveBudgetData(budgetData)
    }

    private fun setupUserGreeting() {
        val userGreeting = findViewById<TextView>(R.id.tvUserGreeting)
        val savedUserName = sharedPrefsHelper.loadUserName()
        userGreeting.text = "Welcome, $savedUserName! 👋"
    }

    private fun setupButtons() {
        findViewById<Button>(R.id.btnTotalSavings).setOnClickListener { showTotalSavings() }
        findViewById<Button>(R.id.btnAverageIncome).setOnClickListener { showAverageIncome() }
        findViewById<Button>(R.id.btnBestSaver).setOnClickListener { showBestSaver() }
        findViewById<Button>(R.id.btnWorstExpenses).setOnClickListener { showWorstSpender() }
        findViewById<Button>(R.id.btnGoalAchievers).setOnClickListener { showGoalAchievers() }
        findViewById<Button>(R.id.btnSearchUser).setOnClickListener { searchUser() }

        // Add button to reset data (optional)
        addResetButton()
    }

    private fun addResetButton() {
        // You can add this button to your layout if needed
        // For demonstration, I'll show how to handle reset
    }

    private fun resetToDefaultData() {
        AlertDialog.Builder(this)
            .setTitle("Reset Data")
            .setMessage("Are you sure you want to reset to default budget data?")
            .setPositiveButton("Yes") { _, _ ->
                budgetData.clear()
                budgetData.addAll(defaultBudgetData)
                saveBudgetData()
                adapter.notifyDataSetChanged()
                showDataSummary()
                Toast.makeText(this, "✅ Data reset successfully!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDataSummary() {
        val summaryText = findViewById<TextView>(R.id.tvDataSummary)
        summaryText.text = "📊 Analyzing ${budgetData.size} users for ${budgetData.firstOrNull()?.monthYear ?: "Current Period"}"
    }

    private fun setupRecyclerView() {
        recyclerView = findViewById(R.id.rvBudgetList)
        adapter = BudgetEntryAdapter(budgetData)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun showDetailedMessage(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun showTotalSavings() {
        val totalSavings = budgetData.sumOf { it.savings }
        val message = "💰 Total Savings: $${String.format("%.2f", totalSavings)}"
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun showAverageIncome() {
        val averageIncome = budgetData.map { it.income }.average()
        val message = "💼 Average Income: $${String.format("%.2f", averageIncome)}"
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun showBestSaver() {
        val bestSaver = budgetData.maxByOrNull { it.savingsProgress }
        if (bestSaver != null) {
            val shortMessage = "🏆 ${bestSaver.name} is the best saver!"
            val detailedMessage = """
                🏆 Best Saver: ${bestSaver.name}
                
                💰 Income: $${String.format("%.2f", bestSaver.income)}
                💸 Expenses: $${String.format("%.2f", bestSaver.expenses)}
                💵 Savings: $${String.format("%.2f", bestSaver.savings)}
                🎯 Goal: $${String.format("%.2f", bestSaver.savingsGoal)}
                📈 Progress: ${String.format("%.1f", bestSaver.savingsProgress)}%
            """.trimIndent()

            Toast.makeText(this, shortMessage, Toast.LENGTH_SHORT).show()
            showDetailedMessage("Best Saver Details", detailedMessage)
        }
    }

    private fun showWorstSpender() {
        val worstSpender = budgetData.maxByOrNull { it.expenseRatio }
        if (worstSpender != null) {
            val shortMessage = "⚠️ ${worstSpender.name} spends the most!"
            val detailedMessage = """
                ⚠️ Highest Spender: ${worstSpender.name}
                
                💰 Income: $${String.format("%.2f", worstSpender.income)}
                💸 Expenses: $${String.format("%.2f", worstSpender.expenses)}
                📊 Expense Ratio: ${String.format("%.1f", worstSpender.expenseRatio)}%
                💵 Remaining: $${String.format("%.2f", worstSpender.savings)}
            """.trimIndent()

            Toast.makeText(this, shortMessage, Toast.LENGTH_SHORT).show()
            showDetailedMessage("Highest Spender Details", detailedMessage)
        }
    }

    private fun showGoalAchievers() {
        val achievers = budgetData.filter { it.savingsProgress >= 100.0 }
        if (achievers.isNotEmpty()) {
            val shortMessage = "🎯 ${achievers.size} users reached their goals!"
            val detailedMessage = buildString {
                append("🎯 Goal Achievers (${achievers.size} users):\n\n")
                achievers.forEach { user ->
                    append("👤 ${user.name}\n")
                    append("   Progress: ${String.format("%.1f", user.savingsProgress)}%\n")
                    append("   Savings: $${String.format("%.2f", user.savings)}\n")
                    append("   Goal: $${String.format("%.2f", user.savingsGoal)}\n\n")
                }
            }

            Toast.makeText(this, shortMessage, Toast.LENGTH_SHORT).show()
            showDetailedMessage("Goal Achievers", detailedMessage)
        } else {
            Toast.makeText(this, "😔 No one reached their savings goal yet!", Toast.LENGTH_LONG).show()
        }
    }

    private fun searchUser() {
        val searchInput = findViewById<EditText>(R.id.etSearchName)
        val searchName = searchInput.text.toString().trim()

        if (searchName.isEmpty()) {
            Toast.makeText(this, "⚠️ Please enter a name to search!", Toast.LENGTH_SHORT).show()
            return
        }

        val user = budgetData.find { it.name.equals(searchName, ignoreCase = true) }

        if (user != null) {
            val shortMessage = "✅ Found ${user.name}!"
            val detailedMessage = """
                👤 ${user.name}'s Budget Details
                
                💰 Monthly Income: $${String.format("%.2f", user.income)}
                💸 Monthly Expenses: $${String.format("%.2f", user.expenses)}
                💵 Monthly Savings: $${String.format("%.2f", user.savings)}
                🎯 Savings Goal: $${String.format("%.2f", user.savingsGoal)}
                📈 Goal Progress: ${String.format("%.1f", user.savingsProgress)}%
                📊 Expense Ratio: ${String.format("%.1f", user.expenseRatio)}%
                📅 Period: ${user.monthYear}
            """.trimIndent()

            Toast.makeText(this, shortMessage, Toast.LENGTH_SHORT).show()
            showDetailedMessage("User Details", detailedMessage)
        } else {
            val availableUsers = budgetData.joinToString(", ") { it.name }
            val message = "❌ User '$searchName' not found!\n\nAvailable users: $availableUsers"
            showDetailedMessage("Search Result", message)
        }

        searchInput.text.clear()
    }

    override fun onPause() {
        super.onPause()
        // Save data when app is paused
        saveBudgetData()
    }
}