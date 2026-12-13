package com.primepc.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var selectedFile: TextView

    private val pickFile = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val navy = 0xFF0B1020.toInt()
        val panel = 0xFF17233D.toInt()
        val white = 0xFFF5F7FF.toInt()
        val blue = 0xFF4D8DFF.toInt()
        val muted = 0xFFB7C4DA.toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 30, 22, 24)
            setBackgroundColor(navy)
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scroll.addView(content)

        content.addView(label("PRIME PC", 30f, white, true))
        content.addView(label("Windows compatibility for Android", 14f, muted))
        content.addView(space(22))

        val statusCard = card(panel)
        statusCard.addView(label("SYSTEM STATUS", 12f, muted, true))
        status = label("App interface ready", 19f, white, true)
        statusCard.addView(status)
        statusCard.addView(label(
            "Windows runtime: not installed\nCPU translation: not installed\nGraphics engine: not installed",
            13f, muted
        ))
        content.addView(statusCard)
        content.addView(space(16))

        content.addView(label("MY LIBRARY", 18f, white, true))
        content.addView(space(8))

        val libraryCard = card(panel)
        libraryCard.addView(label("No games added yet", 16f, white, true))
        selectedFile = label(
            "Choose a Windows installer or game file to add it to your library. Selecting a file does not run it yet.",
            13f, muted
        )
        libraryCard.addView(selectedFile)
        libraryCard.addView(space(10))
        libraryCard.addView(actionButton("Choose EXE / MSI file", blue) {
            openFilePicker()
        })
        content.addView(libraryCard)
        content.addView(space(16))

        content.addView(label("PERFORMANCE PROFILE", 18f, white, true))
        content.addView(space(8))
        val profileCard = card(panel)
        profileCard.addView(label(
            "Adaptive mode\nPrime PC will later select compatible graphics and translation settings based on device capabilities.",
            14f, muted
        ))
        content.addView(profileCard)
        content.addView(space(16))

        content.addView(label("TOOLS", 18f, white, true))
        content.addView(space(8))
        val toolsCard = card(panel)
        toolsCard.addView(actionButton("Runtime information", blue) {
            Toast.makeText(
                this,
                "The Windows runtime is a later development phase.",
                Toast.LENGTH_LONG
            ).show()
        })
        toolsCard.addView(space(8))
        toolsCard.addView(actionButton("About Prime PC", blue) {
            status.text = "Prime PC version 0.1.0"
        })
        content.addView(toolsCard)
        content.addView(space(22))
        content.addView(label(
            "Prototype 0.1.0 • This app is a launcher prototype, not yet a Windows emulator.",
            12f, muted
        ))

        root.addView(scroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        setContentView(root)
    }

    private fun openFilePicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        startActivityForResult(intent, pickFile)
    }

    @Deprecated("Use Activity Result APIs in a later iteration")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == pickFile && resultCode == RESULT_OK) {
            val uri: Uri = data?.data ?: return
            val name = uri.lastPathSegment ?: "Selected file"
            selectedFile.text = "Selected: $name\nFile added for future compatibility testing. It has not been executed."
            status.text = "File selected"
        }
    }

    private fun label(
        text: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ) = TextView(this).apply {
        this.text = text
        textSize = size
        setTextColor(color)
        if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
        setPadding(0, 6, 0, 8)
    }

    private fun card(color: Int) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(16, 14, 16, 14)
        setBackgroundColor(color)
    }

    private fun actionButton(text: String, color: Int, action: () -> Unit) =
        Button(this).apply {
            this.text = text
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(color)
            setOnClickListener { action() }
            isAllCaps = false
        }

    private fun space(height: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, height)
    }
}
