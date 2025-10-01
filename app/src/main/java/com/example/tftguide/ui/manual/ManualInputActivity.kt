package com.example.tftguide.ui.manual

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.tftguide.R
import com.example.tftguide.TftGuideApp
import com.example.tftguide.databinding.ActivityManualInputBinding
import com.example.tftguide.state.GameState
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ManualInputActivity : AppCompatActivity() {
    private lateinit var binding: ActivityManualInputBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityManualInputBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val tracker = (application as TftGuideApp).tracker
        lifecycleScope.launch {
            tracker.suggestions.collectLatest { suggestions ->
                binding.textManualSuggestions.text = suggestions.joinToString(separator = "\n")
            }
        }

        binding.buttonGenerate.setOnClickListener {
            val state = GameState(
                round = binding.inputRound.text?.toString().orEmpty(),
                gold = binding.inputGold.text?.toString()?.toIntOrNull() ?: 0,
                level = binding.inputLevel.text?.toString()?.toIntOrNull() ?: 1,
                hp = binding.inputHp.text?.toString()?.toIntOrNull() ?: 100,
                streak = binding.inputStreak.text?.toString()?.toIntOrNull() ?: 0,
                shop = binding.inputShop.text?.toString()?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }
                    ?: emptyList(),
                augmentsOffered = binding.inputAugments.text?.toString()?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }
                    ?: emptyList(),
                itemsOwned = binding.inputItems.text?.toString()?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }
                    ?: emptyList()
            )
            tracker.updateFromManual(state)
        }

        binding.buttonCopyManual.setOnClickListener {
            val text = binding.textManualSuggestions.text?.toString().orEmpty()
            if (text.isNotEmpty()) {
                copyToClipboard(text)
            }
        }
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("tft-guide", text))
        Toast.makeText(this, getString(R.string.copy), Toast.LENGTH_SHORT).show()
    }
}
