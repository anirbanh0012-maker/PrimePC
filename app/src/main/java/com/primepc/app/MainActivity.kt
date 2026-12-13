package com.primepc.app

import android.app.Activity
import android.app.ActivityManager
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.graphics.Typeface
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("prime_pc_settings", MODE_PRIVATE) }
    private val selectedFiles = linkedMapOf<String, Uri>()
    private lateinit var profileSummary: TextView
    private lateinit var libraryList: LinearLayout
    private lateinit var runtimeSummary: TextView
    private val profiles = listOf("Low", "Balanced", "High")
    private val pickerRequest = 2002
    private val blue = 0xFF397BFF.toInt()
    private val navy = 0xFF090F1F.toInt()
    private val panel = 0xFF151F38.toInt()
    private val white = 0xFFF4F7FF.toInt()
    private val muted = 0xFFB6C3DC.toInt()
    private val green = 0xFF36D399.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
    }

    private fun render() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(24), dp(18), dp(20))
            setBackgroundColor(navy)
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)

        content.addView(txt("PRIME PC", 30f, white, true))
        content.addView(txt("ANDROID • WINDOWS COMPATIBILITY PROJECT", 11f, muted, true))
        content.addView(gap(18))

        val hero = card()
        hero.addView(txt("VERSION 0.2.0", 11f, green, true))
        hero.addView(txt("Your portable PC hub", 21f, white, true))
        hero.addView(txt("Manage compatible Windows installers and configure device profiles.", 13f, muted))
        content.addView(hero)
        content.addView(gap(14))

        content.addView(section("PERFORMANCE PROFILE"))
        val perf = card()
        profileSummary = txt("", 13f, muted)
        perf.addView(profileSummary)
        perf.addView(gap(8))
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        profiles.forEach { profile ->
            row.addView(Button(this).apply {
                text = profile
                textSize = 12f
                isAllCaps = false
                setOnClickListener { setProfile(profile) }
            }, LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginEnd = dp(4) })
        }
        perf.addView(row)
        content.addView(perf)
        updateProfile()

        content.addView(gap(14))
        content.addView(section("WINDOWS FILE LIBRARY"))
        val library = card()
        library.addView(txt("Supported file types: .EXE and .MSI", 13f, muted))
        library.addView(gap(8))
        library.addView(actionButton("＋  Add EXE / MSI installer") { pickInstaller() })
        library.addView(gap(8))
        libraryList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        library.addView(libraryList)
        content.addView(library)
        refreshLibrary()

        content.addView(gap(14))
        content.addView(section("DEVICE INFORMATION"))
        val runtime = card()
        runtimeSummary = txt("", 13f, muted)
        runtime.addView(runtimeSummary)
        runtime.addView(gap(8))
        runtime.addView(actionButton("↻  Refresh device information") { updateRuntime() })
        content.addView(runtime)
        updateRuntime()

        content.addView(gap(14))
        content.addView(section("TOOLS"))
        val tools = card()
        tools.addView(actionButton("Runtime details") { showRuntime() })
        tools.addView(gap(8))
        tools.addView(actionButton("About Prime PC") { showAbout() })
        content.addView(tools)

        content.addView(gap(18))
        content.addView(txt("Prototype 0.2.0 • EXE/MSI files are catalogued only. Windows runtime and game execution are not installed yet.", 11f, muted))
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun setProfile(value: String) {
        prefs.edit().putString("profile", value).apply()
        updateProfile()
        Toast.makeText(this, "$value profile selected", Toast.LENGTH_SHORT).show()
    }

    private fun updateProfile() {
        val p = prefs.getString("profile", "Balanced") ?: "Balanced"
        val description = when (p) {
            "Low" -> "Prioritizes lower resource use; intended for entry-level devices."
            "High" -> "Allows higher resource use on capable devices; may increase heat and battery use."
            else -> "Balances resource use and visual quality for everyday testing."
        }
        profileSummary.text = "ACTIVE: $p\n$description\nSaved on this device. Does not yet tune a Windows runtime."
    }

    private fun pickInstaller() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        startActivityForResult(intent, pickerRequest)
    }

    @Deprecated("Kept for compatibility with this starter project")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != pickerRequest || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        val name = getDisplayName(uri) ?: uri.lastPathSegment ?: "Selected file"
        val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
        if (ext !in listOf("exe", "msi")) {
            Toast.makeText(this, "Unsupported file. Choose an .EXE or .MSI file.", Toast.LENGTH_LONG).show()
            return
        }
        selectedFiles[name] = uri
        try {
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (_: Exception) { }
        refreshLibrary()
        Toast.makeText(this, "$name added", Toast.LENGTH_SHORT).show()
    }

    private fun getDisplayName(uri: Uri): String? = try {
        contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                val i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (i >= 0) c.getString(i) else null
            } else null
        }
    } catch (_: Exception) { null }

    private fun refreshLibrary() {
        if (!::libraryList.isInitialized) return
        libraryList.removeAllViews()
        if (selectedFiles.isEmpty()) {
            libraryList.addView(txt("No EXE or MSI installers added yet.", 13f, muted))
            return
        }
        selectedFiles.keys.toList().forEach { name ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
            }
            row.addView(txt("▣  $name", 13f, white), LinearLayout.LayoutParams(0, -2, 1f))
            row.addView(Button(this).apply {
                text = "Remove"
                textSize = 11f
                isAllCaps = false
                setOnClickListener { selectedFiles.remove(name); refreshLibrary() }
            })
            libraryList.addView(row)
        }
        libraryList.addView(gap(6))
        libraryList.addView(txt("Files are catalogued for future testing. They are not executed.", 11f, muted))
    }

    private fun deviceInfo(): String {
        val manager = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        val memory = ActivityManager.MemoryInfo()
        manager.getMemoryInfo(memory)
        val total = memory.totalMem / (1024L * 1024L)
        val available = memory.availMem / (1024L * 1024L)
        return "Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\n" +
            "Manufacturer: ${Build.MANUFACTURER}\nDevice: ${Build.MODEL}\n" +
            "Supported ABIs: ${Build.SUPPORTED_ABIS.joinToString(", ")}\n" +
            "Total RAM: $total MB\nAvailable RAM: $available MB\n" +
            "CPU cores: ${Runtime.getRuntime().availableProcessors()}"
    }

    private fun updateRuntime() {
        if (::runtimeSummary.isInitialized) runtimeSummary.text = deviceInfo()
    }

    private fun showRuntime() {
        AlertDialog.Builder(this).setTitle("Prime PC • Device information")
            .setMessage(deviceInfo()).setPositiveButton("Close", null).show()
    }

    private fun showAbout() {
        AlertDialog.Builder(this).setTitle("About Prime PC")
            .setMessage("Prime PC 0.2.0\n\nAn Android project exploring local Windows application compatibility.\n\nIncluded:\n• Saved performance profile selection\n• Device and memory information\n• EXE/MSI file cataloguing\n\nNot included yet: Wine, CPU translation, DirectX translation or Windows program execution.")
            .setPositiveButton("OK", null).show()
    }

    private fun section(value: String) = txt(value, 16f, white, true)
    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(14), dp(14), dp(14), dp(14))
        setBackgroundColor(panel)
    }
    private fun actionButton(value: String, action: () -> Unit) = Button(this).apply {
        text = value
        textSize = 13f
        isAllCaps = false
        setTextColor(white)
        setBackgroundColor(blue)
        setOnClickListener { action() }
    }
    private fun txt(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(3), 0, dp(5))
        }
    private fun gap(height: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(height))
    }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
