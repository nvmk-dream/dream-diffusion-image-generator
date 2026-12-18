package com.dreamdiffusion.app

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.dreamdiffusion.app.ui.DreamDiffusionApp
import com.dreamdiffusion.app.ui.theme.DreamDiffusionTheme
import com.dreamdiffusion.app.vm.StudioViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: StudioViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        handleIncomingIntent(intent)

        setContent {
            DreamDiffusionTheme {
                DreamDiffusionApp(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        val prompt = intent.getStringExtra("prompt")
            ?: intent.getStringExtra(Intent.EXTRA_TEXT)
        if (!prompt.isNullOrBlank()) {
            viewModel.applyIncomingPrompt(prompt)
        }
        val sourceUrl = intent.getStringExtra("source_url")
            ?: intent.getStringExtra("dream_source_url")
        if (!sourceUrl.isNullOrBlank()) {
            viewModel.applyIncomingSourceUrl(sourceUrl)
        }
        val charId = intent.getStringExtra("character_id")
        val charName = intent.getStringExtra("character_name")
        val faceUrl = intent.getStringExtra("face_url")
        if (!charId.isNullOrBlank() || !charName.isNullOrBlank() || !faceUrl.isNullOrBlank()) {
            viewModel.applyIncomingCharacter(charId, charName, faceUrl)
        }
    }
}
