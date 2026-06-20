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
import com.example.elysium.network.RegisterRequest
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.util.concurrent.Executors

class SecondActivity : AppCompatActivity() {

    private val ioExecutor = Executors.newSingleThreadExecutor()
    
    private lateinit var textInputLayoutEmail: TextInputLayout
    private lateinit var textInputLayoutPassword: TextInputLayout
    private lateinit var textInputLayoutPasswordConfirm: TextInputLayout
    private lateinit var editTextEmail: TextInputEditText
    private lateinit var editTextPassword: TextInputEditText
    private lateinit var editTextPasswordConfirm: TextInputEditText
    private lateinit var buttonRegister: Button
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        setContentView(R.layout.activity_second)

        // Инициализация элементов
        textInputLayoutEmail = findViewById(R.id.textInputLayoutEmail)
        textInputLayoutPassword = findViewById(R.id.textInputLayoutPassword)
        textInputLayoutPasswordConfirm = findViewById(R.id.textInputLayoutPasswordConfirm)
        editTextEmail = findViewById(R.id.editTextEmail)
        editTextPassword = findViewById(R.id.editTextPassword)
        editTextPasswordConfirm = findViewById(R.id.editTextPasswordConfirm)
        buttonRegister = findViewById(R.id.buttonRegister)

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
                // Также проверяем повторный пароль, если он уже введен
                if (editTextPasswordConfirm.text?.isNotEmpty() == true) {
                    validatePasswordConfirm()
                }
            }
        })

        // Добавление проверки в реальном времени для Повторного пароля
        editTextPasswordConfirm.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                validatePasswordConfirm()
            }
        })

        // Обработчик кнопки "Зарегистрироваться" — сохранение в PostgreSQL через backend, затем ThirdActivity
        buttonRegister.setOnClickListener {
            if (!validateInput()) return@setOnClickListener
            val email = editTextEmail.text.toString().trim()
            val password = editTextPassword.text.toString()
            ioExecutor.execute {
                try {
                    val response = ApiModule.users.register(RegisterRequest(email, password)).execute()
                    runOnUiThread {
                        if (response.isSuccessful) {
                            val body = response.body()
                            if (body != null && body.id > 0) {
                                AuthPreferences.saveUser(this@SecondActivity, body.id, email)
                                Toast.makeText(
                                    this@SecondActivity,
                                    getString(R.string.registration_success),
                                    Toast.LENGTH_SHORT
                                ).show()
                                startActivity(Intent(this@SecondActivity, ThirdActivity::class.java))
                            } else {
                                Toast.makeText(
                                    this@SecondActivity,
                                    getString(R.string.error_api_invalid_response),
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        } else {
                            Toast.makeText(
                                this@SecondActivity,
                                getString(R.string.error_api_http, response.code()),
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        Toast.makeText(
                            this@SecondActivity,
                            getString(R.string.error_api_network, e.message ?: ""),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }

        // Кнопка "Уже есть аккаунт? Войти" - переход на ThirdActivity
        val buttonAlreadyHaveAccount = findViewById<Button>(R.id.buttonAlreadyHaveAccount)
        buttonAlreadyHaveAccount.setOnClickListener {
            val intent = Intent(this, ThirdActivity::class.java)
            startActivity(intent)
        }
    }

    private fun validateInput(): Boolean {
        val emailValid = validateEmail()
        val passwordValid = validatePassword()
        val passwordConfirmValid = validatePasswordConfirm()
        return emailValid && passwordValid && passwordConfirmValid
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
        val passwordRequirements = getPasswordRequirements(password)
        
        return when {
            password.isEmpty() -> {
                textInputLayoutPassword.error = getString(R.string.error_password_empty)
                textInputLayoutPassword.helperText = getString(R.string.password_requirements)
                false
            }
            !passwordRequirements.all { it.second } -> {
                val failedRequirements = passwordRequirements
                    .filter { !it.second }
                    .joinToString("\n") { "• ${it.first}" }
                textInputLayoutPassword.error = null
                textInputLayoutPassword.helperText = failedRequirements
                false
            }
            else -> {
                textInputLayoutPassword.error = null
                textInputLayoutPassword.helperText = null
                true
            }
        }
    }

    private fun validatePasswordConfirm(): Boolean {
        val password = editTextPassword.text.toString()
        val passwordConfirm = editTextPasswordConfirm.text.toString()
        
        return when {
            passwordConfirm.isEmpty() -> {
                textInputLayoutPasswordConfirm.error = getString(R.string.error_password_confirm_empty)
                false
            }
            password != passwordConfirm -> {
                textInputLayoutPasswordConfirm.error = getString(R.string.error_password_mismatch)
                false
            }
            else -> {
                textInputLayoutPasswordConfirm.error = null
                true
            }
        }
    }

    // Проверка формата email
    private fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    // Получение требований к паролю с проверкой
    private fun getPasswordRequirements(password: String): List<Pair<String, Boolean>> {
        val minLength = password.length >= 8
        val hasUpperCase = password.any { it.isUpperCase() }
        val hasLowerCase = password.any { it.isLowerCase() }
        val hasDigit = password.any { it.isDigit() }
        val hasSpecialChar = password.any { !it.isLetterOrDigit() }

        return listOf(
            Pair(getString(R.string.password_req_length), minLength),
            Pair(getString(R.string.password_req_uppercase), hasUpperCase),
            Pair(getString(R.string.password_req_lowercase), hasLowerCase),
            Pair(getString(R.string.password_req_digit), hasDigit),
            Pair(getString(R.string.password_req_special), hasSpecialChar)
        )
    }
}

