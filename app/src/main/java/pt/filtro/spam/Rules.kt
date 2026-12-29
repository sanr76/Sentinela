package pt.filtro.spam

import android.content.Context

class Rules(context: Context) {
    private val prefs = context.getSharedPreferences("rules", Context.MODE_PRIVATE)

    var numbers: String
        get() = prefs.getString("numbers", "") ?: ""
        set(v) = prefs.edit().putString("numbers", v).apply()
    var words: String
        get() = prefs.getString("words", "") ?: ""
        set(v) = prefs.edit().putString("words", v).apply()
    var blockHidden: Boolean
        get() = prefs.getBoolean("hidden", false)
        set(v) = prefs.edit().putBoolean("hidden", v).apply()

    var apiKey: String
        get() = prefs.getString("key", "") ?: ""
        set(v) = prefs.edit().putString("key", v.trim()).apply()

    private fun normalize(n: String) = n.filter { it.isDigit() || it == '+' }
        .removePrefix("+351").removePrefix("00351")

    // Cada linha é um número completo ou o início de um número
    fun isBlockedNumber(number: String): Boolean {
        val target = normalize(number)
        return numbers.lines().map(::normalize)
            .any { it.isNotEmpty() && target.startsWith(it) }
    }

    fun hasBlockedWord(text: String) = words.lines().map { it.trim() }
        .any { it.isNotEmpty() && text.contains(it, ignoreCase = true) }
}
