package com.shritej.smsforwarder

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.*
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private lateinit var prefs: Prefs
    private lateinit var status: TextView

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun box(fill: Int) = GradientDrawable().apply {
        setColor(fill); cornerRadius = dp(16).toFloat(); setStroke(dp(2), Color.BLACK)
    }

    private fun field(hint: String, value: String, password: Boolean = false) = EditText(this).apply {
        this.hint = hint; setText(value); setSingleLine(); background = box(Color.WHITE)
        setPadding(dp(14), dp(12), dp(14), dp(12))
        if (password) inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
    }

    private fun button(text: String, fill: Int, textColor: Int = Color.BLACK) = Button(this).apply {
        this.text = text; isAllCaps = false; setTextColor(textColor); background = box(fill)
        typeface = Typeface.DEFAULT_BOLD
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        val url = field("Server URL (https://...)", prefs.serverUrl)
        val token = field("Ingest token", prefs.token, password = true)
        val senders = field("Bank sender IDs (comma separated)", prefs.senders)
        status = TextView(this).apply { textSize = 14f; setPadding(0, dp(8), 0, 0) }

        val save = button("Save", Color.parseColor("#B6F23C")).apply {
            setOnClickListener {
                if (!url.text.toString().trim().startsWith("https://")) { toast("URL must start with https://"); return@setOnClickListener }
                prefs.serverUrl = url.text.toString(); prefs.token = token.text.toString(); prefs.senders = senders.text.toString()
                refresh(); toast("Saved")
            }
        }
        val test = button("Test connection", Color.parseColor("#FFC83D")).apply {
            setOnClickListener {
                thread {
                    val msg = try {
                        when (val c = ForwardWorker.post(prefs, "connection test", null)) {
                            in 200..299 -> "Connected (HTTP $c)"
                            401, 403 -> "Rejected: check the ingest token (HTTP $c)"
                            else -> "Server answered HTTP $c"
                        }
                    } catch (e: Exception) { "Failed: ${e.message}" }
                    runOnUiThread { toast(msg) }
                }
            }
        }
        val perm = button("Grant SMS permission", Color.parseColor("#3B5BFD"), Color.WHITE).apply {
            setOnClickListener { requestPermissions(arrayOf(Manifest.permission.RECEIVE_SMS), 1) }
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(40), dp(20), dp(20))
            setBackgroundColor(Color.WHITE)
            addView(TextView(context).apply { text = "Bank SMS\nForwarder"; textSize = 34f; typeface = Typeface.DEFAULT_BOLD })
            addView(TextView(context).apply {
                text = "Forwards only SMS from the sender IDs below to your own expense-tracker server."
                setPadding(0, dp(8), 0, dp(20))
            })
            listOf(url, token, senders, perm, test, save).forEach {
                addView(it, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
            }
            addView(status)
            gravity = Gravity.TOP
        }
        setContentView(ScrollView(this).apply { addView(root) })
        refresh()
    }

    override fun onRequestPermissionsResult(code: Int, perms: Array<out String>, results: IntArray) = refresh()

    private fun refresh() {
        val granted = checkSelfPermission(Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED
        val configured = prefs.serverUrl.isNotBlank() && prefs.token.isNotBlank()
        status.text = "SMS permission: ${if (granted) "granted" else "NOT granted"}\n" +
            "Server: ${if (configured) "configured" else "not configured"}\n" +
            "Messages forwarded: ${prefs.forwarded}"
    }

    private fun toast(m: String) = Toast.makeText(this, m, Toast.LENGTH_LONG).show()
}
