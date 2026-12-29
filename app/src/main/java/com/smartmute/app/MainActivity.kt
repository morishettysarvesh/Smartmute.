package com.smartmute.app

import android.app.Activity
import android.os.Bundle
import android.media.AudioManager
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private lateinit var audio: AudioManager
    private lateinit var status: TextView
    private lateinit var volumeText: TextView
    private lateinit var toggle: Switch

    private var savedVolume: Int? = null
    private var adActive = false
    private var manualOverride = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        audio = getSystemService(AUDIO_SERVICE) as AudioManager

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 40, 32, 32)
            setBackgroundColor(Color.rgb(15, 20, 35))
        }

        fun text(value: String, size: Float): TextView {
            return TextView(this).apply {
                text = value
                textSize = size
                setTextColor(Color.WHITE)
                setPadding(0, 12, 0, 12)
            }
        }

        val title = text("SmartMute", 30f)
        layout.addView(title)

        layout.addView(text("Privacy-first audio control", 16f))

        toggle = Switch(this).apply {
            text = "Enable SmartMute"
            setTextColor(Color.WHITE)
            isChecked = true
            setOnCheckedChangeListener { _, enabled ->
                if (!enabled && adActive) restoreVolume()
                status.text = if (enabled) "SmartMute enabled"
                              else "SmartMute disabled"
            }
        }
        layout.addView(toggle)

        status = text("Ready", 18f)
        layout.addView(status)

        volumeText = text("", 16f)
        layout.addView(volumeText)

        val slider = SeekBar(this).apply {
            max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            progress = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
            setOnSeekBarChangeListener(object :
                SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    bar: SeekBar?, value: Int, user: Boolean
                ) {
                    if (user && !adActive) {
                        audio.setStreamVolume(
                            AudioManager.STREAM_MUSIC,
                            value, 0
                        )
                        updateVolume()
                    }
                }
                override fun onStartTrackingTouch(bar: SeekBar?) {}
                override fun onStopTrackingTouch(bar: SeekBar?) {}
            })
        }
        layout.addView(slider)

        fun button(label: String, action: () -> Unit) {
            layout.addView(Button(this).apply {
                text = label
                setOnClickListener { action() }
            })
        }

        button("Advertisement starts (DEMO)") {
            startAd()
        }

        button("Manual unmute") {
            if (adActive) {
                manualOverride = true
                restoreVolume()
                status.text = "Manual unmute active for this demo ad"
            }
        }

        button("Advertisement ends (DEMO)") {
            if (adActive) restoreVolume()
            adActive = false
            manualOverride = false
            status.text = "Advertisement ended"
        }

        layout.addView(
            text(
                "DEMO ONLY: Advertisement detection is not implemented yet.",
                14f
            )
        )

        layout.addView(
            text(
                "Privacy: No camera, microphone, internet or viewing-history access.",
                14f
            )
        )

        setContentView(layout)
        updateVolume()
    }

    private fun startAd() {
        if (!toggle.isChecked || adActive) return

        savedVolume = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
        adActive = true
        manualOverride = false

        audio.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0)
        status.text = "Demo advertisement: muted"
        updateVolume()
    }

    private fun restoreVolume() {
        savedVolume?.let {
            audio.setStreamVolume(AudioManager.STREAM_MUSIC, it, 0)
        }
        savedVolume = null
        updateVolume()
    }

    private fun updateVolume() {
        val current = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
        val maximum = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        volumeText.text = "Media volume: $current / $maximum"
    }
}
