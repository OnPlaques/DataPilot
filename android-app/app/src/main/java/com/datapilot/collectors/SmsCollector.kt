package com.datapilot.collectors

import android.content.Context
import android.provider.Telephony
import android.util.Log

class SmsCollector(private val context: Context) {

    fun fetchRecentSms(limit: Int = 50): List<SmsData> {
        val smsList = mutableListOf<SmsData>()
        val uri = Telephony.Sms.CONTENT_URI
        val projection = arrayOf(
            Telephony.Sms._ID,
            Telephony.Sms.ADDRESS,
            Telephony.Sms.BODY,
            Telephony.Sms.DATE,
            Telephony.Sms.TYPE
        )
        
        // Needs READ_SMS permission
        try {
            val cursor = context.contentResolver.query(
                uri,
                projection,
                null,
                null,
                "${Telephony.Sms.DATE} DESC LIMIT $limit"
            )

            cursor?.use {
                val addressIdx = it.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
                val bodyIdx = it.getColumnIndexOrThrow(Telephony.Sms.BODY)
                val dateIdx = it.getColumnIndexOrThrow(Telephony.Sms.DATE)
                val typeIdx = it.getColumnIndexOrThrow(Telephony.Sms.TYPE)

                while (it.moveToNext()) {
                    val address = it.getString(addressIdx)
                    val body = it.getString(bodyIdx)
                    val date = it.getLong(dateIdx)
                    val type = it.getInt(typeIdx)
                    
                    smsList.add(SmsData(address, body, date, type))
                }
            }
        } catch (e: Exception) {
            Log.e("SmsCollector", "Error reading SMS", e)
        }
        return smsList
    }
}

data class SmsData(
    val address: String,
    val body: String,
    val date: Long,
    val type: Int // 1: INBOX, 2: SENT
)
