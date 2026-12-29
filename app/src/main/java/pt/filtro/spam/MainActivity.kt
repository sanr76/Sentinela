package pt.filtro.spam

import android.app.Activity
import android.app.role.RoleManager
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val rules = Rules(this)
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
            fitsSystemWindows = true
        }
        fun label(t: String) = box.addView(TextView(this).apply {
            text = t; textSize = 16f; setPadding(0, 32, 0, 8)
        })
        fun field(value: String) = EditText(this).apply {
            setText(value); minLines = 4; box.addView(this)
        }
        fun button(t: String, action: () -> Unit) = box.addView(Button(this).apply {
            text = t; setOnClickListener { action() }
        })

        label("Sentinela, o trava burlas\nNada Sobre Nós, Sem Nós: tu decides o que é bloqueado.")
        label("Números ou prefixos (um por linha)")
        val numbers = field(rules.numbers)
        label("Palavras em SMS (uma por linha)")
        val words = field(rules.words)
        label("Chave da API para a IA (opcional)")
        val key = EditText(this).apply {
            setText(rules.apiKey)
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            box.addView(this)
        }
        val hidden = CheckBox(this).apply {
            text = "Bloquear números ocultos"; isChecked = rules.blockHidden
        }
        box.addView(hidden)
        button("Guardar") {
            rules.numbers = numbers.text.toString()
            rules.words = words.text.toString()
            rules.blockHidden = hidden.isChecked
            rules.apiKey = key.text.toString()
            Toast.makeText(this, "Guardado", Toast.LENGTH_SHORT).show()
        }
        button("Ativar filtro de chamadas") {
            val roles = getSystemService(RoleManager::class.java)
            startActivityForResult(
                roles.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING), 1)
        }
        button("Ativar análise de mensagens") {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
        if (android.os.Build.VERSION.SDK_INT >= 33)
            requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 2)
        setContentView(ScrollView(this).apply { addView(box) })
    }
}
