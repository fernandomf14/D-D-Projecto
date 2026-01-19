package com.example.dicerollerdd

import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.fragment.NavHostFragment
import com.example.dicerollerdd.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var toggle: ActionBarDrawerToggle

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup Toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        // Setup DrawerToggle
        toggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            binding.toolbar,
            R.string.drawer_open,
            R.string.drawer_close
        )
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        // Edge to Edge
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // NavController
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.main) as NavHostFragment
        val navController = navHostFragment.navController

        // Toolbar y Drawer según fragmento
        navController.addOnDestinationChangedListener { _, destination, _ ->
            if (destination.id == R.id.homeFragment) {
                // Home: ocultar Toolbar y desactivar hamburguesa
                binding.toolbar.visibility = View.GONE
                toggle.isDrawerIndicatorEnabled = false
                binding.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)
            } else {
                // Fragmentos internos: mostrar Toolbar y Drawer
                binding.toolbar.visibility = View.VISIBLE
                toggle.isDrawerIndicatorEnabled = true
                toggle.syncState()
                binding.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED)

                binding.toolbarTitle.text = getString(R.string.tittle_app)
            }
        }

        // NavigationView Listener
        binding.navigationView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.sidebar_tirarDados -> {
                    if (!navController.popBackStack(R.id.tirarFragment, false)) {
                        navController.navigate(R.id.tirarFragment)
                    }
                }
                R.id.sidebar_historico -> navController.navigate(R.id.historicoFragment)
                R.id.sidebar_estadistica -> navController.navigate(R.id.estadisticaFragment2)
                R.id.sidebar_configuracion -> navController.navigate(R.id.configuracionFragment)
                R.id.sidebar_salir -> finish()
            }

            binding.drawerLayout.closeDrawer(GravityCompat.START)
            true
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (toggle.onOptionsItemSelected(item)) return true
        return super.onOptionsItemSelected(item)
    }
}
