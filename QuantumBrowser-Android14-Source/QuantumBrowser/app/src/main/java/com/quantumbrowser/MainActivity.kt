package com.quantumbrowser

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 24)
            setBackgroundColor(0xFF101827.toInt())
        }

        val title = TextView(this).apply {
            text = "QUANTUM BROWSER"
            textSize = 24f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER_VERTICAL
        }
        root.addView(title)

        val subtitle = TextView(this).apply {
            text = "Independent Suno workspaces · SoundCloud background playback"
            textSize = 13f
            setTextColor(0xFFB8C4D8.toInt())
            setPadding(0, 8, 0, 20)
        }
        root.addView(subtitle)

        addLaunchButton(root, "Open SoundCloud", SoundCloudActivity::class.java,
            "https://m.soundcloud.com/cvzwk")
        addLaunchButton(root, "Open Suno — Workspace 1", SunoOneActivity::class.java, "https://suno.com/")
        addLaunchButton(root, "Open Suno — Workspace 2", SunoTwoActivity::class.java, "https://suno.com/")
        addLaunchButton(root, "Open Suno — Workspace 3", SunoThreeActivity::class.java, "https://suno.com/")

        val note = TextView(this).apply {
            text = """
                Each workspace runs in a separate Android process and has its own WebView cookie/storage directory. Sign in separately inside each workspace.

                Android may still stop background processes under severe memory pressure or manufacturer battery policies. The playback notification improves process priority but cannot guarantee permanent execution.
            """.trimIndent()
            textSize = 12f
            setTextColor(0xFFB8C4D8.toInt())
            setPadding(0, 20, 0, 0)
        }
        root.addView(note)

        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)
    }

    private fun addLaunchButton(
        parent: LinearLayout,
        label: String,
        activity: Class<out Activity>,
        url: String
    ) {
        val button = Button(this).apply {
            text = label
            isAllCaps = false
            setOnClickListener {
                startActivity(Intent(this@MainActivity, activity).putExtra(BrowserActivity.EXTRA_URL, url))
            }
        }
        parent.addView(button, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 10 })
    }
}
