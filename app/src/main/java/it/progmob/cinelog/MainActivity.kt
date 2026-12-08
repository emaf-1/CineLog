package it.progmob.cinelog

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import it.progmob.cinelog.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        binding.bottomNav.setupWithNavController(navController)
        binding.bottomNav.setOnItemReselectedListener { item ->
            navController.popBackStack(item.itemId, inclusive = false)
        }

        viewModel.userRole.observe(this) { role ->
            val menu = binding.bottomNav.menu
            menu.findItem(R.id.proposeFragment)?.isVisible = (role == "critica" || role == "admin")
            menu.findItem(R.id.adminFragment)?.isVisible = (role == "admin")

            // Protezione navigazione se il ruolo cambia mentre si è nella schermata
            val currentDest = navController.currentDestination?.id
            if (currentDest == R.id.proposeFragment && role != "critica" && role != "admin") {
                navController.navigate(R.id.homeFragment)
            } else if (currentDest == R.id.adminFragment && role != "admin") {
                navController.navigate(R.id.homeFragment)
            }
        }

        viewModel.observeUserRole()
    }
}