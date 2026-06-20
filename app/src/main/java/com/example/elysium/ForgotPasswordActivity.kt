package com.example.elysium

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.util.regex.Pattern

class ForgotPasswordActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        setContentView(R.layout.activity_forgot_password)

        val phoneEdit = findViewById<TextInputEditText>(R.id.forgot_password_phone)
        val phoneLayout = findViewById<TextInputLayout>(R.id.forgot_password_phone_layout)
        val confirm = findViewById<Button>(R.id.forgot_password_confirm)

        phoneEdit.setText("+7")
        phoneEdit.setSelection(phoneEdit.text?.length ?: 0)

        var previousPhoneLength = 2
        phoneEdit.addTextChangedListener(object : TextWatcher {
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
                    val phoneDigits = if (digits.startsWith("7") && digits.length > 1) {
                        digits.substring(1)
                    } else if (digits == "7") {
                        ""
                    } else {
                        digits
                    }
                    if (phoneDigits.length <= 6) {
                        s.replace(0, s.length, "+7")
                        validatePhone(phoneLayout, phoneEdit)
                        return
                    }
                }
                formatPhoneNumber(s, phoneEdit)
                validatePhone(phoneLayout, phoneEdit)
            }
        })

        confirm.setOnClickListener {
            if (!validatePhone(phoneLayout, phoneEdit)) return@setOnClickListener
            // Демо-экран: реальной отправки SMS/формы смены пароля нет.
            val intent = Intent(this, ThirdActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(intent)
            finish()
        }
    }

    private fun validatePhone(layout: TextInputLayout, editText: TextInputEditText): Boolean {
        val phone = editText.text?.toString()?.trim().orEmpty()
        val phonePattern = Pattern.compile("^\\+7\\(\\d{3}\\) \\d{3} \\d{2} \\d{2}$")
        return when {
            phone.isEmpty() -> {
                layout.error = getString(R.string.error_phone_empty)
                false
            }
            !phonePattern.matcher(phone).matches() -> {
                layout.error = getString(R.string.error_phone_invalid)
                false
            }
            else -> {
                layout.error = null
                true
            }
        }
    }

    private fun formatPhoneNumber(s: Editable?, editText: TextInputEditText) {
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
                3 -> {
                    formatted.append(") ")
                    formatted.append(limitedDigits[i])
                }
                4, 5 -> {
                    formatted.append(limitedDigits[i])
                    if (i == 5) formatted.append(" ")
                }
                6, 7 -> formatted.append(limitedDigits[i])
                8 -> {
                    formatted.append(" ")
                    formatted.append(limitedDigits[i])
                }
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
                    else -> (newLength * (cursorPosition.toFloat() / currentLength))
                        .toInt()
                        .coerceIn(3, newLength)
                }
                editText.setSelection(newCursorPosition)
            } catch (_: Exception) {
            }
        }
    }
}

