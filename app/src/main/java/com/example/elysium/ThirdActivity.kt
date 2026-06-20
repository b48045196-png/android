package com.example.elysium

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.elysium.data.AuthPreferences
import com.example.elysium.network.ApiModule
import com.example.elysium.network.LoginRequest
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.util.concurrent.Executors

class ThirdActivity : AppCompatActivity() {

    private val ioExecutor = Executors.newSingleThreadExecutor()
    
    private lateinit var textInputLayoutEmail: TextInputLayout
    private lateinit var textInputLayoutPassword: TextInputLayout
    private lateinit var editTextEmail: TextInputEditText
    private lateinit var editTextPassword: TextInputEditText
    private lateinit var buttonLogin: Button
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        setContentView(R.layout.activity_third)

        // Инициализация элементов
        textInputLayoutEmail = findViewById(R.id.textInputLayoutEmail)
        textInputLayoutPassword = findViewById(R.id.textInputLayoutPassword)
        editTextEmail = findViewById(R.id.editTextEmail)
        editTextPassword = findViewById(R.id.editTextPassword)
        buttonLogin = findViewById(R.id.buttonLogin)

        // Добавление проверки в реальном времени для Email
        editTextEmail.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                validateEmail()
            }
        })

        // Добавление проверки в реальном времени для Пароля
        editTextPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                validatePassword()
            }
        })

        // Обработчик кнопки "Войти" — проверка на backend, сохранение userId, переход на FourthActivity
        buttonLogin.setOnClickListener {
            if (!validateInput()) return@setOnClickListener
            val email = editTextEmail.text.toString().trim()
            val password = editTextPassword.text.toString()
            ioExecutor.execute {
                try {
                    val loginResponse = ApiModule.users.login(LoginRequest(email, password)).execute()
                    if (!loginResponse.isSuccessful) {
                        runOnUiThread {
                            val messageRes = when (loginResponse.code()) {
                                401 -> R.string.error_login_wrong_password
                                404 -> R.string.error_login_email_not_registered
                                else -> null
                            }
                            Toast.makeText(
                                this@ThirdActivity,
                                messageRes?.let { getString(it) }
                                    ?: getString(R.string.error_api_http, loginResponse.code()),
                                Toast.LENGTH_LONG
                            ).show()
                        }
                        return@execute
                    }

                    val body = loginResponse.body()
                    if (body == null || body.id <= 0) {
                        runOnUiThread {
                            Toast.makeText(
                                this@ThirdActivity,
                                getString(R.string.error_api_invalid_response),
                                Toast.LENGTH_LONG
                            ).show()
                        }
                        return@execute
                    }

                    AuthPreferences.saveUser(this@ThirdActivity, body.id, email)

                    val isCompletedLocal = AuthPreferences.isProfileCompleted(this@ThirdActivity)
                    if (isCompletedLocal) {
                        runOnUiThread {
                            Toast.makeText(
                                this@ThirdActivity,
                                getString(R.string.login_success),
                                Toast.LENGTH_SHORT
                            ).show()
                            startActivity(Intent(this@ThirdActivity, CatalogActivity::class.java))
                            finish()
                        }
                        return@execute
                    }

                    val profileResponse = ApiModule.users.getUser(body.id).execute()
                    val user = if (profileResponse.isSuccessful) profileResponse.body() else null
                    val isCompletedOnServer = user != null &&
                        !user.name.isNullOrBlank() &&
                        !user.phone.isNullOrBlank() &&
                        !user.birthDate.isNullOrBlank()

                    if (isCompletedOnServer) {
                        AuthPreferences.setProfileCompleted(this@ThirdActivity, true)
                    }

                    runOnUiThread {
                        Toast.makeText(
                            this@ThirdActivity,
                            getString(R.string.login_success),
                            Toast.LENGTH_SHORT
                        ).show()
                        val next = if (isCompletedOnServer) {
                            Intent(this@ThirdActivity, CatalogActivity::class.java)
                        } else {
                            Intent(this@ThirdActivity, FourthActivity::class.java)
                        }
                        startActivity(next)
                        finish()
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        Toast.makeText(
                            this@ThirdActivity,
                            getString(R.string.error_api_network, e.message ?: ""),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }

        // Кнопка "Нет аккаунта? Зарегистрироваться" - переход на SecondActivity
        val buttonNoAccount = findViewById<Button>(R.id.buttonNoAccount)
        buttonNoAccount.setOnClickListener {
            val intent = Intent(this, SecondActivity::class.java)
            startActivity(intent)
        }

        val buttonForgotPassword = findViewById<Button>(R.id.buttonForgotPassword)
        buttonForgotPassword.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }
    }

    private fun validateInput(): Boolean {
        val emailValid = validateEmail()
        val passwordValid = validatePassword()
        return emailValid && passwordValid
    }

    private fun validateEmail(): Boolean {
        val email = editTextEmail.text.toString().trim()
        return when {
            email.isEmpty() -> {
                textInputLayoutEmail.error = getString(R.string.error_email_empty)
                false
            }
            !isValidEmail(email) -> {
                textInputLayoutEmail.error = getString(R.string.error_email_invalid)
                false
            }
            else -> {
                textInputLayoutEmail.error = null
                true
            }
        }
    }

    private fun validatePassword(): Boolean {
        val password = editTextPassword.text.toString()
        return when {
            password.isEmpty() -> {
                textInputLayoutPassword.error = getString(R.string.error_password_empty)
                false
            }
            else -> {
                textInputLayoutPassword.error = null
                true
            }
        }
    }

    // Проверка формата email
    private fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}

