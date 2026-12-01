package com.khaddartahar.tracoleta

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var etPhoneNumber: EditText
    private lateinit var tvResultName: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etPhoneNumber = findViewById(R.id.etPhoneNumber)
        tvResultName = findViewById(R.id.tvResultName)

        val btnPermissions: Button = findViewById(R.id.btnPermissions)
        val btnSearch: Button = findViewById(R.id.btnSearch)
        val btnWhatsapp: Button = findViewById(R.id.btnWhatsapp)
        val btnTelegram: Button = findViewById(R.id.btnTelegram)
        val btnFacebook: Button = findViewById(R.id.btnFacebook)
        val btnTiktok: Button = findViewById(R.id.btnTiktok)

        btnPermissions.setOnClickListener {
            requestRequiredPermissions()
        }

        btnSearch.setOnClickListener {
            performLookup(etPhoneNumber.text.toString())
        }

        btnWhatsapp.setOnClickListener {
            SocialLookupHelper.openWhatsApp(this, etPhoneNumber.text.toString())
        }

        btnTelegram.setOnClickListener {
            SocialLookupHelper.openTelegram(this, etPhoneNumber.text.toString())
        }

        btnFacebook.setOnClickListener {
            SocialLookupHelper.openFacebookSearch(this, etPhoneNumber.text.toString())
        }

        btnTiktok.setOnClickListener {
            SocialLookupHelper.openTikTokSearch(this, etPhoneNumber.text.toString())
        }

        handleIncomingIntent(intent)
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        if (intent != null) {
            handleIncomingIntent(intent)
        }
    }

    private fun handleIncomingIntent(intent: Intent) {
        val incoming = intent.getStringExtra("incoming_number")
        if (!incoming.isNullOrBlank()) {
            etPhoneNumber.setText(incoming)
            performLookup(incoming)
        }
    }

    private fun performLookup(rawNumber: String) {
        val cleaned = SocialLookupHelper.cleanNumber(rawNumber)
        if (cleaned.isEmpty()) {
            Toast.makeText(this, "الرجاء إدخال رقم صحيح", Toast.LENGTH_SHORT).show()
            return
        }
        val contactName = SocialLookupHelper.findContactName(this, cleaned)
        tvResultName.text = if (contactName != null) {
            "الاسم المكتشف: $contactName ($cleaned)"
        } else {
            "الاسم المكتشف: غير محفوظ محلياً — افحص المنصات أدناه للرقم $cleaned"
        }
    }

    private fun requestRequiredPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.READ_CONTACTS
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val missing = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missing.isEmpty()) {
            Toast.makeText(this, "جميع الصلاحيات مفعلة بالفعل", Toast.LENGTH_SHORT).show()
        } else {
            ActivityCompat.requestPermissions(this, missing.toTypedArray(), 100)
        }
    }
}
