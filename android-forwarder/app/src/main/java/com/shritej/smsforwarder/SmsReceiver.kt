package com.shritej.smsforwarder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import androidx.work.*
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val prefs = Prefs(context)
        if (prefs.serverUrl.isBlank() || prefs.token.isBlank()) return
        val keywords = prefs.senderKeywords()
        Telephony.Sms.Intents.getMessagesFromIntent(intent)
            .groupBy { it.originatingAddress.orEmpty() }
            .forEach { (sender, parts) ->
                if (keywords.none { sender.uppercase().contains(it) }) return@forEach
                val body = parts.joinToString("") { it.messageBody.orEmpty() }
                val request = OneTimeWorkRequestBuilder<ForwardWorker>()
                    .setInputData(workDataOf(
                        "body" to body,
                        "receivedAt" to LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
                    .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                    .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
                    .build()
                WorkManager.getInstance(context).enqueue(request)
            }
    }
}
