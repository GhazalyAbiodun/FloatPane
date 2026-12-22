package io.github.ghazalyabiodun.floatpane.ui.main

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import io.github.ghazalyabiodun.floatpane.R
import io.github.ghazalyabiodun.floatpane.app.FloatPaneApp
import io.github.ghazalyabiodun.floatpane.databinding.FragmentHomeBinding
import io.github.ghazalyabiodun.floatpane.service.KeepAliveService
import io.github.ghazalyabiodun.floatpane.ui.guide.GuideActivity
import io.github.ghazalyabiodun.floatpane.ui.theme.StatusCardBinder
import io.github.ghazalyabiodun.floatpane.utils.PermissionUtils

class HomeFragment : Fragment(), View.OnClickListener {

    private var _binding: FragmentHomeBinding? = null

    private val binding get() = _binding!!

    private lateinit var accessibilityRFAR: ActivityResultLauncher<Intent>
    private lateinit var sp: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sp = requireContext().getSharedPreferences(FloatPaneApp.APP_SETTINGS_NAME, Context.MODE_PRIVATE)
        checkShizukuPermission()
        checkAccessibilityPermission()
        accessibilityRFAR = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            checkAccessibilityPermission()
        }

        binding.materialCardViewShizukuInfo.setOnClickListener(this)
        binding.materialCardViewAccessibilityInfo.setOnClickListener(this)
        binding.buttonGuide.setOnClickListener(this)
    }

    override fun onResume() {
        super.onResume()
        checkAccessibilityPermission()
        checkShizukuPermission()
    }

    private fun checkAccessibilityPermission() {
        val result = PermissionUtils.isAccessibilitySettingsOn(requireContext())

        when (sp.getInt("service_type", KeepAliveService.SERVICE_TYPE)) {
            KeepAliveService.SERVICE_TYPE -> {
                if (!result) {
                    binding.materialCardViewAccessibilityInfo.visibility = View.VISIBLE
                    StatusCardBinder.bind(
                        card = binding.materialCardViewAccessibilityInfo,
                        badge = binding.imageViewAccessibilityService,
                        title = binding.textViewAccessibilityServiceInfo,
                        summary = binding.textViewAccessibilityServiceSummary,
                        chevron = binding.imageViewAccessibilityChevron,
                        ready = false,
                        iconRes = R.drawable.ic_exclamation,
                        titleText = getString(R.string.accessibility_title),
                        summaryText = getString(R.string.accessibility_home_summary)
                    )
                } else {
                    binding.materialCardViewAccessibilityInfo.visibility = View.GONE
                }
            }
            else -> {
                binding.materialCardViewAccessibilityInfo.visibility = View.GONE
            }
        }
    }

    private fun checkShizukuPermission(): Boolean {
        val result = FloatPaneApp.me?.isRunning?.value ?: false
        StatusCardBinder.bind(
            card = binding.materialCardViewShizukuInfo,
            badge = binding.imageViewShizukuService,
            title = binding.textViewShizukuServiceInfo,
            summary = binding.textViewShizukuServiceSummary,
            chevron = binding.imageViewShizukuChevron,
            ready = result,
            iconRes = if (result) R.drawable.ic_check else R.drawable.ic_exclamation,
            titleText = getString(if (result) R.string.shizuku_start_short else R.string.shizuku_no_start),
            summaryText = getString(if (result) R.string.shizuku_ready_summary else R.string.shizuku_not_ready_summary)
        )
        return result
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onClick(v: View) {
        when (v.id) {
            R.id.materialCardView_shizuku_info -> {
                FloatPaneApp.me?.initShizuku()
                if (checkShizukuPermission()) {
                    Snackbar.make(binding.root, getString(R.string.shizuku_start), Snackbar.LENGTH_SHORT).show()
                } else {
                    Snackbar.make(binding.root, getString(R.string.try_to_init_shizuku), Snackbar.LENGTH_SHORT).show()
                }
            }

            R.id.materialCardView_accessibility_info -> {
                MaterialAlertDialogBuilder(requireContext()).apply {
                    setTitle(getString(R.string.warn))
                    setMessage(getString(R.string.home_accessibility_warn_message))
                    setPositiveButton(getString(R.string.go_to_start_accessibility)) { _, _ ->
                        accessibilityRFAR.launch(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    }
                    setNegativeButton(getString(R.string.go_to_change_service_type)) { _, _ ->
                        (requireActivity() as MainActivity).changeToSetting()
                    }
                    create().show()
                }
            }

            R.id.button_guide -> {
                startActivity(Intent(requireContext(), GuideActivity::class.java))
            }
        }
    }
}
