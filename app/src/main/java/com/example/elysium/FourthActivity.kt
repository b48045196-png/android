package com.example.elysium

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.elysium.data.AuthPreferences
import com.example.elysium.network.ApiModule
import com.example.elysium.network.UserUpdateRequest
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.Executors
import java.util.regex.Pattern

class FourthActivity : AppCompatActivity() {

    private val ioExecutor = Executors.newSingleThreadExecutor()
    
    private lateinit var textInputLayoutName: TextInputLayout
    private lateinit var textInputLayoutBirthDate: TextInputLayout
    private lateinit var textInputLayoutPhone: TextInputLayout
    private lateinit var editTextName: TextInputEditText
    private lateinit var editTextBirthDate: TextInputEditText
    private lateinit var editTextPhone: TextInputEditText
    private lateinit var buttonContinue: Button
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (AuthPreferences.isProfileCompleted(this)) {
            startActivity(Intent(this, CatalogActivity::class.java))
            finish()
            return
        }
        supportActionBar?.hide()
        setContentView(R.layout.activity_fourth)

        // Инициализация элементов
        textInputLayoutName = findViewById(R.id.textInputLayoutName)
        textInputLayoutBirthDate = findViewById(R.id.textInputLayoutBirthDate)
        textInputLayoutPhone = findViewById(R.id.textInputLayoutPhone)
        editTextName = findViewById(R.id.editTextName)
        editTextBirthDate = findViewById(R.id.editTextBirthDate)
        editTextPhone = findViewById(R.id.editTextPhone)
        buttonContinue = findViewById(R.id.buttonContinue)


        // Добавление маски для даты рождения
        editTextBirthDate.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                formatBirthDate(s)
                validateBirthDate()
            }
        })

        // Установка начального значения для телефона
        editTextPhone.setText("+7")
        editTextPhone.setSelection(editTextPhone.text?.length ?: 0)

        // Добавление маски для номера телефона
        var previousPhoneLength = 2 // начальная длина строки "+7"
        editTextPhone.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                previousPhoneLength = s?.length ?: 2
            }
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (s == null) {
                    formatPhoneNumber(s)
                    validatePhone()
                    return
                }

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

                    // Если цифр 6 или меньше — сразу откатываем к "+7"
                    if (phoneDigits.length <= 6) {
                        s.replace(0, s.length, "+7")
                        validatePhone()
                        return
                    }
                }

                formatPhoneNumber(s)
                validatePhone()
            }
        })

        // Фильтр для ввода только букв в поле имени и очистка hint при вводе
        editTextName.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Очищаем hint при начале ввода
                if (s?.isNotEmpty() == true && editTextName.hint != null) {
                    editTextName.hint = null
                }
                
                // Удаляем все символы, которые не являются буквами
                val filtered = s.toString().filter { it.isLetter() || it.isWhitespace() }
                if (s.toString() != filtered) {
                    editTextName.setText(filtered)
                    editTextName.setSelection(filtered.length)
                }
            }
            override fun afterTextChanged(s: Editable?) {
                // Восстанавливаем hint, если поле пустое
                if (s?.isEmpty() == true) {
                    editTextName.hint = getString(R.string.name_example)
                }
                validateName()
            }
        })

        // Обработчик кнопки "Продолжить" — обновление профиля в БД через PUT /api/users/{id}, затем каталог
        buttonContinue.setOnClickListener {
            if (!validateInput()) return@setOnClickListener
            val userId = AuthPreferences.getUserId(this)
            val email = AuthPreferences.getEmail(this)
            if (userId == null || email.isNullOrBlank()) {
                Toast.makeText(this, getString(R.string.error_api_not_logged_in), Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            val name = editTextName.text.toString().trim()
            val birthDate = editTextBirthDate.text.toString().trim()
            val phone = editTextPhone.text.toString().trim()
            ioExecutor.execute {
                try {
                    val response = ApiModule.users.updateUser(
                        userId,
                        UserUpdateRequest(
                            email = email,
                            name = name,
                            surname = null,
                            phone = phone,
                            birthDate = birthDate
                        )
                    ).execute()
                    runOnUiThread {
                        if (response.isSuccessful) {
                            AuthPreferences.setProfileCompleted(this@FourthActivity, true)
                            startActivity(Intent(this@FourthActivity, CatalogActivity::class.java))
                            finish()
                        } else {
                            Toast.makeText(
                                this@FourthActivity,
                                getString(R.string.error_api_http, response.code()),
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        Toast.makeText(
                            this@FourthActivity,
                            getString(R.string.error_api_network, e.message ?: ""),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
    }

    private fun validateInput(): Boolean {
        val nameValid = validateName()
        val birthDateValid = validateBirthDate()
        val phoneValid = validatePhone()
        return nameValid && birthDateValid && phoneValid
    }

    private fun validateName(): Boolean {
        val name = editTextName.text.toString().trim()
        return when {
            name.isEmpty() -> {
                textInputLayoutName.error = getString(R.string.error_name_empty)
                false
            }
            name.length < 2 -> {
                textInputLayoutName.error = getString(R.string.error_name_short)
                false
            }
            !name.all { it.isLetter() || it.isWhitespace() } -> {
                textInputLayoutName.error = getString(R.string.error_name_letters_only)
                false
            }
            else -> {
                textInputLayoutName.error = null
                true
            }
        }
    }

    private fun formatBirthDate(s: Editable?) {
        if (s == null) return
        
        val currentText = s.toString()
        val text = currentText.replace(Regex("[^0-9]"), "")
        if (text.isEmpty()) return

        val formatted = StringBuilder()
        for (i in text.indices) {
            when (i) {
                0, 1 -> formatted.append(text[i])
                2 -> {
                    formatted.append(".")
                    formatted.append(text[i])
                }
                3 -> formatted.append(text[i])
                4 -> {
                    formatted.append(".")
                    formatted.append(text[i])
                }
                5, 6, 7 -> formatted.append(text[i])
            }
            if (i >= 7) break
        }
        
        val formattedText = formatted.toString()
        // Обновляем только если текст изменился, чтобы избежать бесконечного цикла
        if (currentText != formattedText) {
            try {
                s.replace(0, currentText.length, formattedText)
            } catch (e: Exception) {
                // Игнорируем ошибки при форматировании
            }
        }
    }

    private fun validateBirthDate(): Boolean {
        val birthDate = editTextBirthDate.text.toString().trim()
        val datePattern = Pattern.compile("^(0[1-9]|[12][0-9]|3[01])\\.(0[1-9]|1[0-2])\\.(\\d{4})$")
        
        return when {
            birthDate.isEmpty() -> {
                textInputLayoutBirthDate.error = getString(R.string.error_birth_date_empty)
                false
            }
            !datePattern.matcher(birthDate).matches() -> {
                textInputLayoutBirthDate.error = getString(R.string.error_birth_date_invalid)
                false
            }
            !isValidAge(birthDate) -> {
                textInputLayoutBirthDate.error = getString(R.string.error_birth_date_too_old)
                false
            }
            else -> {
                textInputLayoutBirthDate.error = null
                true
            }
        }
    }

    private fun isValidAge(birthDate: String): Boolean {
        return try {
            val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
            val birth = dateFormat.parse(birthDate)
            if (birth == null) return false
            
            val calendar = Calendar.getInstance()
            val today = calendar.time
            
            // Вычисляем дату 100 лет назад
            calendar.add(Calendar.YEAR, -100)
            val minDate = calendar.time
            
            // Проверяем, что дата рождения не в будущем и не раньше 100 лет назад
            birth.before(today) && birth.after(minDate)
        } catch (e: Exception) {
            false
        }
    }

    private fun formatPhoneNumber(s: Editable?) {
        if (s == null) return
        
        val currentText = s.toString()
        
        // Защита "+7" - не позволяем стереть его
        if (currentText.isEmpty() || currentText == "+") {
            s.replace(0, currentText.length, "+7")
            return
        }
        
        // Если текст начинается не с "+7", исправляем
        if (!currentText.startsWith("+7")) {
            val digits = currentText.replace(Regex("[^0-9]"), "")
            if (digits.isNotEmpty()) {
                s.replace(0, currentText.length, "+7($digits")
            } else {
                s.replace(0, currentText.length, "+7")
            }
            return
        }
        
        // Извлекаем только цифры
        val digits = currentText.replace(Regex("[^0-9]"), "")
        
        // Если нет цифр, оставляем только "+7" (не "+7(")
        if (digits.isEmpty() || digits == "7") {
            if (currentText != "+7") {
                s.replace(0, currentText.length, "+7")
            }
            return
        }

        // Убираем первую 7, если она есть (так как +7 уже в формате)
        val phoneDigits = if (digits.startsWith("7")) {
            // Если только одна цифра 7, убираем её полностью
            if (digits.length == 1) {
                ""
            } else {
                digits.substring(1)
            }
        } else {
            digits
        }

        // Если после удаления 7 не осталось цифр, возвращаемся к "+7"
        if (phoneDigits.isEmpty()) {
            s.replace(0, currentText.length, "+7")
            return
        }

        // Ограничиваем до 10 цифр (код страны 7 уже учтен)
        val limitedDigits = phoneDigits.take(10)

        // Форматируем номер в формате +7(XXX) XXX XX XX
        // Структура: +7(904) 204 66 28
        // Индексы:   012    345  67  89
        val formatted = StringBuilder("+7(")  // Всегда начинаем с "+7(" при наличии цифр
        for (i in limitedDigits.indices) {
            when (i) {
                0, 1, 2 -> formatted.append(limitedDigits[i])  // Первые 3 цифры (код оператора): 904
                3 -> {
                    formatted.append(") ")
                    formatted.append(limitedDigits[i])  // 4-я цифра: 2
                }
                4, 5 -> {
                    formatted.append(limitedDigits[i])  // 5, 6-я цифры: 04
                    if (i == 5) formatted.append(" ")  // Пробел после 6-й цифры
                }
                6, 7 -> formatted.append(limitedDigits[i])  // 7, 8-я цифры: 66
                8 -> {
                    formatted.append(" ")
                    formatted.append(limitedDigits[i])  // 9-я цифра: 2
                }
                9 -> formatted.append(limitedDigits[i])  // 10-я цифра: 8
            }
        }
        
        // Обновляем текст только если он изменился и не равен текущему
        val formattedText = formatted.toString()
        if (currentText != formattedText) {
            // Сохраняем позицию курсора относительно конца текста
            val currentLength = currentText.length
            val newLength = formattedText.length
            val cursorPosition = editTextPhone.selectionStart
            
            s.replace(0, currentText.length, formattedText)
            
            // Восстанавливаем позицию курсора с учетом изменения длины
            try {
                val newCursorPosition = when {
                    cursorPosition >= currentLength -> newLength
                    cursorPosition <= 3 -> 3  // После "+7("
                    else -> {
                        // Пытаемся сохранить относительную позицию
                        val ratio = cursorPosition.toFloat() / currentLength
                        (newLength * ratio).toInt().coerceIn(3, newLength)
                    }
                }
                editTextPhone.setSelection(newCursorPosition)
            } catch (e: Exception) {
                // Игнорируем ошибки позиционирования курсора
            }
        }
    }

    private fun validatePhone(): Boolean {
        val phone = editTextPhone.text.toString().trim()
        val phonePattern = Pattern.compile("^\\+7\\(\\d{3}\\) \\d{3} \\d{2} \\d{2}$")
        
        return when {
            phone.isEmpty() -> {
                textInputLayoutPhone.error = getString(R.string.error_phone_empty)
                false
            }
            !phonePattern.matcher(phone).matches() -> {
                textInputLayoutPhone.error = getString(R.string.error_phone_invalid)
                false
            }
            else -> {
                textInputLayoutPhone.error = null
                true
            }
        }
    }
}

