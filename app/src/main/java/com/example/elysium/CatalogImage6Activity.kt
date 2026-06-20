package com.example.elysium

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class CatalogImage6Activity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        setContentView(R.layout.activity_catalog_image_6)

        setupImageNavigation()
        setupAddToCartButtons()

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_catalog

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    val intent = Intent(this, FifthActivity::class.java)
                        .putExtra(FifthActivity.EXTRA_SELECTED_TAB, R.id.nav_home)
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    startActivity(intent)
                    finish()
                    true
                }
                R.id.nav_catalog -> {
                    val intent = Intent(this, CatalogActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    startActivity(intent)
                    finish()
                    true
                }
                R.id.nav_profile -> {
                    val intent = Intent(this, FifthActivity::class.java)
                        .putExtra(FifthActivity.EXTRA_SELECTED_TAB, R.id.nav_profile)
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    startActivity(intent)
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupAddToCartButtons() {
        findViewById<Button>(R.id.button_add_i_1).setOnClickListener {
            CartRepository.addItem(
                CartItem(
                    name = "Картофель отечественный",
                    unitPrice = 50,
                    imageResId = R.drawable.i_1
                )
            )
            Toast.makeText(this, "Товар добавлен в корзину", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.button_add_i_2).setOnClickListener {
            CartRepository.addItem(
                CartItem(
                    name = "Морковь",
                    unitPrice = 60,
                    imageResId = R.drawable.i_2
                )
            )
            Toast.makeText(this, "Товар добавлен в корзину", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.button_add_i_3).setOnClickListener {
            CartRepository.addItem(
                CartItem(
                    name = "Огурцы среднеплодные",
                    unitPrice = 70,
                    imageResId = R.drawable.i_3
                )
            )
            Toast.makeText(this, "Товар добавлен в корзину", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupImageNavigation() {
        findViewById<ImageView>(R.id.image_i_1).setOnClickListener {
            startActivity(Intent(this, CatalogI1Activity::class.java))
        }
        findViewById<ImageView>(R.id.image_i_2).setOnClickListener {
            startActivity(Intent(this, CatalogI2Activity::class.java))
        }
        findViewById<ImageView>(R.id.image_i_3).setOnClickListener {
            startActivity(Intent(this, CatalogI3Activity::class.java))
        }
    }
}

