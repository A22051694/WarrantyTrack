package com.DigitalConvenienceTool.warrantytrack

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.appbar.MaterialToolbar
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.DigitalConvenienceTool.warrantytrack.worker.WarrantyWorker
import java.util.Calendar
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private var fab: ExtendedFloatingActionButton? = null
    private var toolbar: MaterialToolbar? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar?.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0) // Bottom padding handled by BottomNav
            insets
        }

        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)

        // Set default fragment
        if (savedInstanceState == null) {
            bottomNavigationView.selectedItemId = R.id.navigation_home
        }

        fab = findViewById<ExtendedFloatingActionButton>(R.id.fab_add)
        fab?.setOnClickListener {
            fab?.visibility = View.GONE
            loadFragment(AddProductFragment(), addToBackStack = true)
            // ask permission for notification
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {

            }
            else{
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 0)
            }
        }

        // Single listener: show FAB on home, hide on other tabs including the add fragment
        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    fab?.visibility = View.VISIBLE
                    loadFragment(ProductFragment(), addToBackStack = false)
                    true
                }
                R.id.navigation_notifications -> {
                    fab?.visibility = View.GONE
                    loadFragment(NotificationsFragment(), addToBackStack = false)
                    true
                }
                R.id.navigation_settings -> {
                    fab?.visibility = View.GONE
                    loadFragment(SettingsFragment(), addToBackStack = false)
                    true
                }
                R.id.frag_add -> {
                    fab?.visibility = View.GONE
                    loadFragment(AddProductFragment(), addToBackStack = true)
                    true
                }
                else -> false
            }
        }

        // Listen for back stack changes so UI (FAB, toolbar) updates when user navigates back
        supportFragmentManager.addOnBackStackChangedListener {
            val current = supportFragmentManager.findFragmentById(R.id.fragment_container)
            updateUiForFragment(current)
        }

        // Schedule daily WorkManager job to run at ~6:00 PM local time
        scheduleDailyWorker()
    }


    private fun scheduleDailyWorker() {
        val now = Calendar.getInstance()
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 18)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(now)) add(Calendar.DATE, 1)
        }

        val initialDelay = next.timeInMillis - now.timeInMillis

        val work = PeriodicWorkRequestBuilder<WarrantyWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "warranty_reminder_work",
            ExistingPeriodicWorkPolicy.REPLACE,
            work
        )
    }

    private fun loadFragment(fragment: Fragment, addToBackStack: Boolean = false) {
        val tx = supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
        if (addToBackStack) tx.addToBackStack(null)
        tx.commit()

        updateUiForFragment(fragment)
    }

    private fun updateUiForFragment(fragment: Fragment?) {
        when (fragment) {
            is AddProductFragment -> {
                fab?.visibility = View.GONE
                supportActionBar?.setDisplayHomeAsUpEnabled(true)
                supportActionBar?.title = "Add Product"
            }
            is NotificationsFragment -> {
                fab?.visibility = View.GONE
                supportActionBar?.setDisplayHomeAsUpEnabled(false)
                supportActionBar?.title = "Notifications"
            }
            is SettingsFragment -> {
                fab?.visibility = View.GONE
                supportActionBar?.setDisplayHomeAsUpEnabled(false)
                supportActionBar?.title = "Settings"
            }
            is ProductFragment -> {
                fab?.visibility = View.VISIBLE
                supportActionBar?.setDisplayHomeAsUpEnabled(false)
                supportActionBar?.title = "Warranty Tracker"
            }
            else -> {
                fab?.visibility = View.VISIBLE
                supportActionBar?.setDisplayHomeAsUpEnabled(false)
                supportActionBar?.title = "Warranty Tracker"
            }
        }
        //add permission

    }
}