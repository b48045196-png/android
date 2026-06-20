package com.example.elysium

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class CatalogActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        setContentView(R.layout.activity_catalog)

        findViewById<android.view.View>(R.id.catalog_image_6)?.setOnClickListener {
            startActivity(Intent(this, CatalogImage6Activity::class.java))
        }
        findViewById<android.view.View>(R.id.catalog_image_7)?.setOnClickListener {
            startActivity(Intent(this, CatalogImage7Activity::class.java))
        }
        findViewById<android.view.View>(R.id.catalog_image_8)?.setOnClickListener {
            startActivity(Intent(this, CatalogImage8Activity::class.java))
        }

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
                R.id.nav_catalog -> true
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
}
