package com.example.tftguide.overlay

import android.app.Service
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import com.example.tftguide.R
import com.example.tftguide.TftGuideApp
import com.example.tftguide.databinding.OverlayBubbleBinding
import com.example.tftguide.databinding.OverlayPanelBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class OverlayService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var windowManager: WindowManager
    private lateinit var bubbleBinding: OverlayBubbleBinding
    private lateinit var panelBinding: OverlayPanelBinding
    private var bubbleView: View? = null
    private var panelView: View? = null
    private var isPanelVisible = false
    private val suggestions = mutableListOf(
        "Economy tip will appear here",
        "Shop tip will appear here",
        "Augment tip will appear here"
    )

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        createBubble()
        createPanel()
        observeSuggestions()
    }

    override fun onDestroy() {
        super.onDestroy()
        bubbleView?.let { windowManager.removeView(it) }
        panelView?.let { windowManager.removeView(it) }
        scope.cancel()
    }

    private fun createBubble() {
        val inflater = LayoutInflater.from(this)
        bubbleBinding = OverlayBubbleBinding.inflate(inflater)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 50
            y = 200
        }
        bubbleBinding.root.setOnClickListener {
            togglePanel()
        }
        bubbleBinding.root.setOnTouchListener(createDragListener(params))
        bubbleView = bubbleBinding.root
        windowManager.addView(bubbleBinding.root, params)
    }

    private fun createPanel() {
        val inflater = LayoutInflater.from(this)
        panelBinding = OverlayPanelBinding.inflate(inflater)
        panelBinding.tabSections.addTab(panelBinding.tabSections.newTab().setText("Round"))
        panelBinding.tabSections.addTab(panelBinding.tabSections.newTab().setText("Shop"))
        panelBinding.tabSections.addTab(panelBinding.tabSections.newTab().setText("Augment"))
        panelBinding.tabSections.addOnTabSelectedListener(object : com.google.android.material.tabs.TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: com.google.android.material.tabs.TabLayout.Tab) {
                val index = tab.position.coerceIn(0, suggestions.lastIndex)
                panelBinding.textSuggestion.text = suggestions[index]
            }
            override fun onTabUnselected(tab: com.google.android.material.tabs.TabLayout.Tab) {}
            override fun onTabReselected(tab: com.google.android.material.tabs.TabLayout.Tab) {
                onTabSelected(tab)
            }
        })
        panelBinding.buttonCopy.setOnClickListener {
            val text = panelBinding.textSuggestion.text?.toString() ?: ""
            if (text.isNotEmpty()) {
                copyToClipboard(text)
            }
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 120
            y = 300
        }
        panelView = panelBinding.root
        panelBinding.root.visibility = View.GONE
        windowManager.addView(panelBinding.root, params)
    }

    private fun observeSuggestions() {
        val tracker = (application as TftGuideApp).tracker
        scope.launch {
            tracker.suggestions.collectLatest { list ->
                if (list.isNotEmpty()) {
                    for (i in suggestions.indices) {
                        suggestions[i] = list.getOrNull(i) ?: suggestions[i]
                    }
                    val index = panelBinding.tabSections.selectedTabPosition.coerceAtLeast(0)
                    panelBinding.textSuggestion.text = suggestions.getOrNull(index) ?: suggestions.first()
                }
            }
        }
    }

    private fun togglePanel() {
        val view = panelView ?: return
        isPanelVisible = !isPanelVisible
        view.visibility = if (isPanelVisible) View.VISIBLE else View.GONE
    }

    private fun createDragListener(params: WindowManager.LayoutParams): View.OnTouchListener {
        return object : View.OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var initialTouchX = 0f
            private var initialTouchY = 0f

            override fun onTouch(view: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = (initialX + (event.rawX - initialTouchX)).toInt()
                        params.y = (initialY + (event.rawY - initialTouchY)).toInt()
                        windowManager.updateViewLayout(view, params)
                        return true
                    }
                }
                return false
            }
        }
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("tft-guide", text))
        Toast.makeText(this, getString(R.string.copy), Toast.LENGTH_SHORT).show()
    }
}
