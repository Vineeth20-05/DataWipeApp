package com.example.datawipeapp

import android.content.Context

class LogManager(val context: Context) {

    private val PREFS_NAME = "DataWipeLogs"
    private val KEY_LOGS = "logs"

    // Save logs as a single string separated by newline
    fun saveLogs(logs: List<String>) {
        val sharedPref = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = sharedPref.edit()
        editor.putString(KEY_LOGS, logs.joinToString("\n"))
        editor.apply()
    }

    // Load logs and return as MutableList
    fun loadLogs(): MutableList<String> {
        val sharedPref = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val logsString = sharedPref.getString(KEY_LOGS, "") ?: ""
        return if (logsString.isEmpty()) mutableListOf() else logsString.split("\n").toMutableList()
    }

    // Clear all logs
    fun clearLogs() {
        val sharedPref = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = sharedPref.edit()
        editor.clear()
        editor.apply()
    }
}
