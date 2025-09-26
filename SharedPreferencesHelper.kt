package com.example.lab9_working

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class SharedPreferencesHelper(context: Context) {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("BudgetTrackerPrefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val KEY_BUDGET_DATA = "budget_data"
        private const val KEY_USER_NAME = "user_name"
    }

    // Save budget data list
    fun saveBudgetData(budgetList: List<MainActivity.BudgetEntry>) {
        val json = gson.toJson(budgetList)
        sharedPreferences.edit()
            .putString(KEY_BUDGET_DATA, json)
            .apply()
    }

    // Load budget data list
    fun loadBudgetData(): List<MainActivity.BudgetEntry> {
        val json = sharedPreferences.getString(KEY_BUDGET_DATA, null)
        return if (json != null) {
            val type = object : TypeToken<List<MainActivity.BudgetEntry>>() {}.type
            gson.fromJson(json, type)
        } else {
            emptyList()
        }
    }

    // Save user name
    fun saveUserName(userName: String) {
        sharedPreferences.edit()
            .putString(KEY_USER_NAME, userName)
            .apply()
    }

    // Load user name
    fun loadUserName(): String {
        return sharedPreferences.getString(KEY_USER_NAME, "G.Vignesh") ?: "G.Vignesh"
    }

    // Clear all data
    fun clearAllData() {
        sharedPreferences.edit().clear().apply()
    }

    // Check if data exists
    fun hasSavedData(): Boolean {
        return sharedPreferences.contains(KEY_BUDGET_DATA)
    }
}