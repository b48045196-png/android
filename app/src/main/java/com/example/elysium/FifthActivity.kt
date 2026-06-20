package com.example.elysium

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.example.elysium.data.AuthPreferences
import com.example.elysium.network.ApiModule
import com.example.elysium.network.UserUpdateRequest
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.util.concurrent.Executors
import java.util.regex.Pattern

class FifthActivity : AppCompatActivity() {

    private val ioExecutor = Executors.newSingleThreadExecutor()
    companion object {
        const val EXTRA_SELECTED_TAB = "selected_tab"
    }

    private lateinit var contentHomeCatalog: View
    private lateinit var contentProfile: View
    private lateinit var cartItemsContainer: LinearLayout
    private lateinit var cartEmptyText: TextView
    private lateinit var cartTotalText: TextView
    private lateinit var checkoutButton: Button
    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        setContentView(R.layout.activity_fifth)

        contentHomeCatalog = findViewById(R.id.content_home_catalog)
        contentProfile = findViewById(R.id.content_profile)
        cartItemsContainer = findViewById(R.id.cart_items_container)
        cartEmptyText = findViewById(R.id.cart_empty_text)
        cartTotalText = findViewById(R.id.cart_total_text)
        checkoutButton = findViewById(R.id.checkout_button)
        bottomNav = findViewById(R.id.bottom_navigation)

        checkoutButton.setOnClickListener {
            if (!checkoutButton.isEnabled) return@setOnClickListener
            val intent = Intent(this, PaymentActivity::class.java)
                .putExtra(PaymentActivity.EXTRA_TOTAL_PRICE, CartRepository.getTotalPrice())
            startActivity(intent)
        }

        fun showTab(tabId: Int) {
            when (tabId) {
                R.id.nav_home -> {
                    contentHomeCatalog.visibility = View.VISIBLE
                    contentProfile.visibility = View.GONE
                    renderCartItems(cartItemsContainer, cartEmptyText, cartTotalText, checkoutButton)
                }
                R.id.nav_catalog -> {
                    startActivity(Intent(this, CatalogActivity::class.java))
                }
                R.id.nav_profile -> {
                    contentHomeCatalog.visibility = View.GONE
                    contentProfile.visibility = View.VISIBLE
                    loadProfileFromApi()
                }
            }
        }

        bottomNav.setOnItemSelectedListener { item ->
            showTab(item.itemId)
            true
        }

        val initialTab = intent?.getIntExtra(EXTRA_SELECTED_TAB, R.id.nav_home) ?: R.id.nav_home
        bottomNav.selectedItemId = initialTab
        showTab(initialTab)

        setupProfileFields()
        findViewById<View>(R.id.profile_button_save).setOnClickListener {
            if (!validateProfile()) return@setOnClickListener
            val userId = AuthPreferences.getUserId(this) ?: run {
                Toast.makeText(this, getString(R.string.error_api_not_logged_in), Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            val editEmail = findViewById<TextInputEditText>(R.id.profile_edit_email)
            val editName = findViewById<TextInputEditText>(R.id.profile_edit_name)
            val editSurname = findViewById<TextInputEditText>(R.id.profile_edit_surname)
            val editPhone = findViewById<TextInputEditText>(R.id.profile_edit_phone)
            val editBirth = findViewById<TextInputEditText>(R.id.profile_edit_birth_date)
            val email = editEmail?.text?.toString()?.trim().orEmpty()
            val name = editName?.text?.toString()?.trim().orEmpty()
            val surname = editSurname?.text?.toString()?.trim().orEmpty()
            val phone = editPhone?.text?.toString()?.trim().orEmpty()
            val birth = editBirth?.text?.toString()?.trim().orEmpty()
            ioExecutor.execute {
                try {
                    val response = ApiModule.users.updateUser(
                        userId,
                        UserUpdateRequest(
                            email = email.ifBlank { null },
                            name = name.ifBlank { null },
                            surname = surname.ifBlank { null },
                            phone = phone.ifBlank { null },
                            birthDate = birth.ifBlank { null }
                        )
                    ).execute()
                    runOnUiThread {
                        if (response.isSuccessful) {
                            if (name.isNotBlank() && phone.isNotBlank() && birth.isNotBlank()) {
                                AuthPreferences.setProfileCompleted(this@FifthActivity, true)
                            }
                            Toast.makeText(this@FifthActivity, getString(R.string.profile_saved), Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(
                                this@FifthActivity,
                                getString(R.string.error_api_http, response.code()),
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        Toast.makeText(
                            this@FifthActivity,
                            getString(R.string.error_api_network, e.message ?: ""),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }

        findViewById<View>(R.id.profile_button_logout).setOnClickListener {
            AuthPreferences.clear(this)
            val intent = Intent(this, ThirdActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        val selectedTab = intent?.getIntExtra(EXTRA_SELECTED_TAB, bottomNav.selectedItemId) ?: bottomNav.selectedItemId
        bottomNav.selectedItemId = selectedTab
    }

    override fun onResume() {
        super.onResume()
        if (::bottomNav.isInitialized && bottomNav.selectedItemId == R.id.nav_home) {
            renderCartItems(cartItemsContainer, cartEmptyText, cartTotalText, checkoutButton)
        }
        if (::bottomNav.isInitialized && bottomNav.selectedItemId == R.id.nav_profile) {
            loadProfileFromApi()
        }
    }

    private fun loadProfileFromApi() {
        val userId = AuthPreferences.getUserId(this) ?: return
        ioExecutor.execute {
            try {
                val response = ApiModule.users.getUser(userId).execute()
                runOnUiThread {
                    if (!response.isSuccessful) return@runOnUiThread
                    val user = response.body() ?: return@runOnUiThread
                    findViewById<TextInputEditText>(R.id.profile_edit_email)?.setText(user.email.orEmpty())
                    findViewById<TextInputEditText>(R.id.profile_edit_name)?.setText(user.name.orEmpty())
                    findViewById<TextInputEditText>(R.id.profile_edit_surname)?.setText(user.surname.orEmpty())
                    findViewById<TextInputEditText>(R.id.profile_edit_phone)?.setText(user.phone.orEmpty())
                    findViewById<TextInputEditText>(R.id.profile_edit_birth_date)?.setText(user.birthDate.orEmpty())
                }
            } catch (_: Exception) {
                //  профиль можно редактировать вручную
            }
        }
    }

    private fun setupProfileFields() {
        val editName = findViewById<TextInputEditText>(R.id.profile_edit_name)
        val editSurname = findViewById<TextInputEditText>(R.id.profile_edit_surname)
        val editPhone = findViewById<TextInputEditText>(R.id.profile_edit_phone)

        editName?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val filtered = s.toString().filter { it.isLetter() || it.isWhitespace() }
                if (s.toString() != filtered) {
                    editName.setText(filtered)
                    editName.setSelection(filtered.length)
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        editSurname?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val filtered = s.toString().filter { it.isLetter() || it.isWhitespace() }
                if (s.toString() != filtered) {
                    editSurname.setText(filtered)
                    editSurname.setSelection(filtered.length)
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        editPhone?.setText("+7")
        editPhone?.setSelection(editPhone.text?.length ?: 0)
        var previousPhoneLength = 2
        editPhone?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                previousPhoneLength = s?.length ?: 2
            }
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (s == null) return
                val currentLength = s.length
                val isDeleting = currentLength < previousPhoneLength
                if (isDeleting) {
                    val digits = s.toString().replace(Regex("[^0-9]"), "")
                    val phoneDigits = if (digits.startsWith("7") && digits.length > 1) digits.substring(1)
                    else if (digits == "7") ""
                    else digits
                    if (phoneDigits.length <= 6) {
                        s.replace(0, s.length, "+7")
                        return
                    }
                }
                formatProfilePhoneNumber(s, editPhone!!)
            }
        })

        val editBirthDate = findViewById<TextInputEditText>(R.id.profile_edit_birth_date)
        editBirthDate?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                formatProfileBirthDate(s)
            }
        })
    }

    private fun formatProfileBirthDate(s: Editable?) {
        if (s == null) return
        val currentText = s.toString()
        val text = currentText.replace(Regex("[^0-9]"), "")
        if (text.isEmpty()) return
        val formatted = StringBuilder()
        for (i in text.indices) {
            when (i) {
                0, 1 -> formatted.append(text[i])
                2 -> { formatted.append("."); formatted.append(text[i]) }
                3 -> formatted.append(text[i])
                4 -> { formatted.append("."); formatted.append(text[i]) }
                5, 6, 7 -> formatted.append(text[i])
            }
            if (i >= 7) break
        }
        val formattedText = formatted.toString()
        if (currentText != formattedText) {
            try {
                s.replace(0, currentText.length, formattedText)
            } catch (_: Exception) {}
        }
    }

    private fun formatProfilePhoneNumber(s: Editable?, editText: TextInputEditText) {
        if (s == null) return
        val currentText = s.toString()
        if (currentText.isEmpty() || currentText == "+") {
            s.replace(0, currentText.length, "+7")
            return
        }
        if (!currentText.startsWith("+7")) {
            val digits = currentText.replace(Regex("[^0-9]"), "")
            if (digits.isNotEmpty()) s.replace(0, currentText.length, "+7($digits")
            else s.replace(0, currentText.length, "+7")
            return
        }
        val digits = currentText.replace(Regex("[^0-9]"), "")
        if (digits.isEmpty() || digits == "7") {
            if (currentText != "+7") s.replace(0, currentText.length, "+7")
            return
        }
        val phoneDigits = if (digits.startsWith("7")) {
            if (digits.length == 1) "" else digits.substring(1)
        } else digits
        if (phoneDigits.isEmpty()) {
            s.replace(0, currentText.length, "+7")
            return
        }
        val limitedDigits = phoneDigits.take(10)
        val formatted = StringBuilder("+7(")
        for (i in limitedDigits.indices) {
            when (i) {
                0, 1, 2 -> formatted.append(limitedDigits[i])
                3 -> { formatted.append(") "); formatted.append(limitedDigits[i]) }
                4, 5 -> { formatted.append(limitedDigits[i]); if (i == 5) formatted.append(" ") }
                6, 7 -> formatted.append(limitedDigits[i])
                8 -> { formatted.append(" "); formatted.append(limitedDigits[i]) }
                9 -> formatted.append(limitedDigits[i])
            }
        }
        val formattedText = formatted.toString()
        if (currentText != formattedText) {
            val cursorPosition = editText.selectionStart
            val currentLength = currentText.length
            val newLength = formattedText.length
            s.replace(0, currentText.length, formattedText)
            try {
                val newCursorPosition = when {
                    cursorPosition >= currentLength -> newLength
                    cursorPosition <= 3 -> 3
                    else -> (newLength * (cursorPosition.toFloat() / currentLength)).toInt().coerceIn(3, newLength)
                }
                editText.setSelection(newCursorPosition)
            } catch (_: Exception) {}
        }
    }

    private fun validateProfile(): Boolean {
        val layoutEmail = findViewById<TextInputLayout>(R.id.profile_layout_email)
        val layoutPhone = findViewById<TextInputLayout>(R.id.profile_layout_phone)
        val editEmail = findViewById<TextInputEditText>(R.id.profile_edit_email)
        val editPhone = findViewById<TextInputEditText>(R.id.profile_edit_phone)

        val email = editEmail?.text?.toString()?.trim() ?: ""
        val phone = editPhone?.text?.toString()?.trim() ?: ""

        var valid = true

        if (email.isEmpty()) {
            layoutEmail?.error = getString(R.string.error_email_empty)
            valid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutEmail?.error = getString(R.string.error_email_invalid)
            valid = false
        } else {
            layoutEmail?.error = null
        }

        val phonePattern = Pattern.compile("^\\+7\\(\\d{3}\\) \\d{3} \\d{2} \\d{2}$")
        if (phone.isEmpty()) {
            layoutPhone?.error = getString(R.string.error_phone_empty)
            valid = false
        } else if (!phonePattern.matcher(phone).matches()) {
            layoutPhone?.error = getString(R.string.error_phone_invalid)
            valid = false
        } else {
            layoutPhone?.error = null
        }

        return valid
    }

    private fun renderCartItems(
        container: LinearLayout,
        emptyText: TextView,
        totalText: TextView,
        orderButton: Button
    ) {
        container.removeAllViews()
        val items = CartRepository.getItems()
        val totalPrice = CartRepository.getTotalPrice()
        emptyText.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        totalText.text = getString(R.string.order_total, totalPrice)
        updateCheckoutButtonState(orderButton, items.isNotEmpty())

        items.forEachIndexed { index, item ->
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = 12
                }
            }

            val textLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            val itemImage = ImageView(this).apply {
                setImageResource(item.imageResId)
                scaleType = ImageView.ScaleType.CENTER_CROP
                layoutParams = LinearLayout.LayoutParams(dpToPx(56), dpToPx(56)).apply {
                    rightMargin = dpToPx(10)
                }
            }

            val priceText = TextView(this).apply {
                val totalPrice = item.unitPrice * item.quantity
                text = "$totalPrice ₽ (${item.quantity} шт.)"
                textSize = 16f
            }

            val nameText = TextView(this).apply {
                text = item.name
                textSize = 15f
            }

            val removeButton = Button(this).apply {
                text = getString(R.string.remove_item)
                setTextColor(ContextCompat.getColor(this@FifthActivity, R.color.black))
                setBackgroundColor(ContextCompat.getColor(this@FifthActivity, R.color.cart_remove_red))
                setOnClickListener {
                    CartRepository.removeItemAt(index)
                    renderCartItems(container, emptyText, totalText, orderButton)
                }
            }

            textLayout.addView(priceText)
            textLayout.addView(nameText)
            rowLayout.addView(itemImage)
            rowLayout.addView(textLayout)
            rowLayout.addView(removeButton)
            container.addView(rowLayout)
        }
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    private fun updateCheckoutButtonState(button: Button, hasItems: Boolean) {
        button.isEnabled = hasItems
        val colorRes = if (hasItems) R.color.order_button_enabled else R.color.order_button_disabled
        button.setBackgroundColor(ContextCompat.getColor(this, colorRes))
    }
}
