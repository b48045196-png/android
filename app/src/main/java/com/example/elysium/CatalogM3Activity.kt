package com.example.elysium

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class CatalogM3Activity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        setContentView(R.layout.activity_catalog_m3)

        findViewById<Button>(R.id.button_add_m3_detail).setOnClickListener {
            CartRepository.addItem(CartItem("Куриная голень", 280, R.drawable.m_3))
            val intent = Intent(this, FifthActivity::class.java)
                .putExtra(FifthActivity.EXTRA_SELECTED_TAB, R.id.nav_home)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)
            finish()
        }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_catalog
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, FifthActivity::class.java).putExtra(FifthActivity.EXTRA_SELECTED_TAB, R.id.nav_home).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)); finish(); true
                }
                R.id.nav_catalog -> {
                    startActivity(Intent(this, CatalogActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)); finish(); true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, FifthActivity::class.java).putExtra(FifthActivity.EXTRA_SELECTED_TAB, R.id.nav_profile).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)); finish(); true
                }
                else -> false
            }
        }
    }
}
