package com.khaddartahar.tracoleta

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import android.widget.Toast

object SocialLookupHelper {

    fun cleanNumber(raw: String): String {
        return raw.replace(Regex("[^0-9+]"), "")
    }

    fun findContactName(context: Context, phoneNumber: String): String? {
        if (phoneNumber.isBlank()) return null
        return try {
            val uri = Uri.withAppendedPath(
                ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                Uri.encode(phoneNumber)
            )
            val projection = arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME)
            context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    cursor.getString(0)
                } else null
            }
        } catch (e: Exception) {
            null
        }
    }

    fun openWhatsApp(context: Context, phone: String) {
        val digits = phone.replace(Regex("[^0-9]"), "")
        if (digits.isEmpty()) {
            Toast.makeText(context, "أدخل رقم الهاتف أولاً", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$digits"))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun openTelegram(context: Context, phone: String) {
        val cleaned = cleanNumber(phone)
        if (cleaned.isEmpty()) {
            Toast.makeText(context, "أدخل رقم الهاتف أولاً", Toast.LENGTH_SHORT).show()
            return
        }
        val formatted = if (cleaned.startsWith("+")) cleaned else "+$cleaned"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/$formatted"))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun openFacebookSearch(context: Context, query: String) {
        if (query.isBlank()) {
            Toast.makeText(context, "أدخل الرقم أو الاسم أولاً", Toast.LENGTH_SHORT).show()
            return
        }
        val encoded = Uri.encode(query)
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.facebook.com/search/top/?q=$encoded"))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun openTikTokSearch(context: Context, query: String) {
        if (query.isBlank()) {
            Toast.makeText(context, "أدخل الرقم أو الاسم أولاً", Toast.LENGTH_SHORT).show()
            return
        }
        val encoded = Uri.encode(query)
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.tiktok.com/search?q=$encoded"))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}
