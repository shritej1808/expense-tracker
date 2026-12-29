package com.shritej.smsforwarder

import android.content.Context

class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("forwarder", Context.MODE_PRIVATE)

    var serverUrl: String
        get() = sp.getString("url", "") ?: ""
        set(v) = sp.edit().putString("url", v.trim().trimEnd('/')).apply()

    var token: String
        get() = sp.getString("token", "") ?: ""
        set(v) = sp.edit().putString("token", v.trim()).apply()

    var senders: String
        get() = sp.getString("senders", DEFAULT_SENDERS) ?: DEFAULT_SENDERS
        set(v) = sp.edit().putString("senders", v).apply()

    var forwarded: Int
        get() = sp.getInt("forwarded", 0)
        set(v) = sp.edit().putInt("forwarded", v).apply()

    fun senderKeywords(): List<String> =
        senders.split(",").map { it.trim().uppercase() }.filter { it.isNotEmpty() }

    companion object {
        const val DEFAULT_SENDERS = "AXISBK,SBIINB,SBIUPI,SBIPSG,SBICRD,BOBTXN,BOBSMS,BARODA"
    }
}
