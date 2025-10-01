package com.example.tftguide

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.result.contract.ActivityResultContracts
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.core.content.ContextCompat
import com.example.tftguide.capture.ScreenCaptureService
import com.example.tftguide.databinding.ActivityMainBinding
import com.example.tftguide.overlay.OverlayService
import com.example.tftguide.state.GameStateTracker
import com.example.tftguide.ui.manual.ManualInputActivity
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var tracker: GameStateTracker

    private var captureData: Intent? = null
    private var captureResultCode: Int = -1
    private var overlayRunning = false
    private var compNames: List<String> = emptyList()

    private val projectionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            captureResultCode = result.resultCode
            captureData = result.data
            startCaptureService()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tracker = (application as TftGuideApp).tracker

        showDisclaimer()
        setupUi()
        observeCompPlans()
    }

    private fun setupUi() {
        binding.buttonOverlayPermission.setOnClickListener {
            requestOverlayPermission()
        }
        binding.buttonScreenCapture.setOnClickListener {
            requestScreenCapture()
        }
        binding.buttonManualMode.setOnClickListener {
            startActivity(Intent(this, ManualInputActivity::class.java))
        }
        binding.buttonOverlay.setOnClickListener {
            toggleOverlay()
        }
        binding.switchMode.setOnCheckedChangeListener { _, isChecked ->
            binding.switchMode.text = if (isChecked) getString(R.string.mode_screen) else getString(R.string.mode_manual)
        }
    }

    private fun observeCompPlans() {
        lifecycleScope.launch {
            tracker.compPlans.collectLatest { plans ->
                compNames = plans.map { it.comp }
                if (compNames.isNotEmpty()) {
                    val adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_item, compNames).apply {
                        setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                    }
                    binding.spinnerComp.adapter = adapter
                    val current = tracker.activeComp.value?.comp
                    val index = if (current != null) compNames.indexOf(current) else 0
                    if (index >= 0) {
                        binding.spinnerComp.setSelection(index)
                    }
                }
            }
        }
        binding.spinnerComp.setOnItemSelectedListener(object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val plans = tracker.compPlans.value
                if (position in plans.indices) {
                    tracker.setActiveComp(plans[position])
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        })
    }

    private fun toggleOverlay() {
        overlayRunning = !overlayRunning
        if (overlayRunning) {
            if (!Settings.canDrawOverlays(this)) {
                overlayRunning = false
                requestOverlayPermission()
                return
            }
            ContextCompat.startForegroundService(
                this,
                Intent(this, OverlayService::class.java)
            )
            if (binding.switchMode.isChecked) {
                startCaptureService()
            }
            binding.buttonOverlay.text = getString(R.string.stop_overlay)
        } else {
            stopService(Intent(this, OverlayService::class.java))
            ContextCompat.startForegroundService(
                this,
                Intent(this, ScreenCaptureService::class.java).apply { action = ScreenCaptureService.ACTION_STOP }
            )
            binding.buttonOverlay.text = getString(R.string.start_overlay)
        }
    }

    private fun startCaptureService() {
        val data = captureData
        if (data != null && captureResultCode != -1) {
            ContextCompat.startForegroundService(
                this,
                Intent(this, ScreenCaptureService::class.java).apply {
                    action = ScreenCaptureService.ACTION_START
                    putExtra(ScreenCaptureService.EXTRA_RESULT_CODE, captureResultCode)
                    putExtra(ScreenCaptureService.EXTRA_DATA, data)
                }
            )
        } else {
            requestScreenCapture()
        }
    }

    private fun requestOverlayPermission() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        }
    }

    private fun requestScreenCapture() {
        val manager = getSystemService(MEDIA_PROJECTION_SERVICE) as android.media.projection.MediaProjectionManager
        val intent = manager.createScreenCaptureIntent()
        projectionLauncher.launch(intent)
    }

    private fun showDisclaimer() {
        AlertDialog.Builder(this)
            .setTitle(R.string.disclaimer_title)
            .setMessage(R.string.disclaimer_message)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }
}
