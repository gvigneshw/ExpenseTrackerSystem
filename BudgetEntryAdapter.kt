package com.example.lab9_working


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class BudgetEntryAdapter(private val data: List<MainActivity.BudgetEntry>) :
    RecyclerView.Adapter<BudgetEntryAdapter.BudgetViewHolder>() {

    class BudgetViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val name: TextView = itemView.findViewById(R.id.tvName)
        val income: TextView = itemView.findViewById(R.id.tvIncome)
        val expenses: TextView = itemView.findViewById(R.id.tvExpenses)
        val savings: TextView = itemView.findViewById(R.id.tvSavings)
        val goal: TextView = itemView.findViewById(R.id.tvGoal)
        val progress: TextView = itemView.findViewById(R.id.tvProgress)
        val month: TextView = itemView.findViewById(R.id.tvMonth)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BudgetViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_budget_entry, parent, false)
        return BudgetViewHolder(view)
    }

    override fun onBindViewHolder(holder: BudgetViewHolder, position: Int) {
        val entry = data[position]
        holder.name.text = entry.name
        holder.income.text = "Income: $${String.format("%.2f", entry.income)}"
        holder.expenses.text = "Expenses: $${String.format("%.2f", entry.expenses)}"
        holder.savings.text = "Savings: $${String.format("%.2f", entry.savings)}"
        holder.goal.text = "Goal: $${String.format("%.2f", entry.savingsGoal)}"
        holder.progress.text = "Progress: ${String.format("%.1f", entry.savingsProgress)}%"
        holder.month.text = entry.monthYear
    }

    override fun getItemCount() = data.size
}