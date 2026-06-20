package com.example.elysium

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class PaymentActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_TOTAL_PRICE = "extra_total_price"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        setContentView(R.layout.activity_payment)

        val totalPrice = intent?.getIntExtra(EXTRA_TOTAL_PRICE, 0) ?: 0
        val payButton = findViewById<Button>(R.id.pay_button)
        val fillFieldsHint = findViewById<TextView>(R.id.fill_fields_hint_text)
        val addressInput = findViewById<EditText>(R.id.address_input)
        val entranceInput = findViewById<EditText>(R.id.entrance_input)
        val floorInput = findViewById<EditText>(R.id.floor_input)
        val apartmentInput = findViewById<EditText>(R.id.apartment_input)
        val intercomInput = findViewById<EditText>(R.id.intercom_input)
        val requiredInputs = listOf(addressInput, entranceInput, floorInput, apartmentInput, intercomInput)

        findViewById<TextView>(R.id.payment_total_text).text = getString(R.string.payment_info, totalPrice)
        payButton.setOnClickListener {
            if (!payButton.isEnabled) return@setOnClickListener
            CartRepository.clear()
            startActivity(Intent(this, PurchaseSuccessActivity::class.java))
            finish()
        }
        findViewById<Button>(R.id.back_to_catalog_button).setOnClickListener {
            startActivity(Intent(this, CatalogActivity::class.java))
        }

        fun updatePayButtonState() {
            val allFilled = requiredInputs.all { it.text?.toString()?.trim()?.isNotEmpty() == true }
            payButton.isEnabled = allFilled
            val color = if (allFilled) R.color.order_button_enabled else R.color.order_button_disabled
            payButton.backgroundTintList = ContextCompat.getColorStateList(this, color)
            fillFieldsHint.visibility = if (allFilled) TextView.GONE else TextView.VISIBLE
        }

        requiredInputs.forEach { input ->
            input.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    updatePayButtonState()
                }
                override fun afterTextChanged(s: Editable?) {}
            })
        }
        updatePayButtonState()
    }
}
