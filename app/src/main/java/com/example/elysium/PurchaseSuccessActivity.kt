package com.example.elysium

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class PurchaseSuccessActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        setContentView(R.layout.activity_purchase_success)

        findViewById<Button>(R.id.back_to_catalog_button).setOnClickListener {
            startActivity(Intent(this, CatalogActivity::class.java))
        }
    }
}
