package io.github.ghazalyabiodun.floatpane.ui.guide

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.navigation.findNavController
import io.github.ghazalyabiodun.floatpane.R
import io.github.ghazalyabiodun.floatpane.databinding.ActivityFreeformGuideBinding
import io.github.ghazalyabiodun.floatpane.ui.theme.SystemBars

class GuideActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFreeformGuideBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        super.onCreate(savedInstanceState)
        binding = ActivityFreeformGuideBinding.inflate(layoutInflater)
        setContentView(binding.root)
        SystemBars.applyPadding(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.guide_help)
        binding.toolbar.setNavigationOnClickListener {
            val navController = findNavController(R.id.nav_host_fragment)
            if (!navController.navigateUp()) {
                onBackPressedDispatcher.onBackPressed()
            }
        }
    }
}
