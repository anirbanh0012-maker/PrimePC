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
    private lateinit var profileText: TextView
    private lateinit var library: LinearLayout
    private lateinit var deviceText: TextView
    private lateinit var nativeText: TextView
    private lateinit var modeText: TextView
    private val pickerRequest = 2040
    private val blue = 0xFF397BFF.toInt()
    private val navy = 0xFF090F1F.toInt()
    private val panel = 0xFF151F38.toInt()
    private val white = 0xFFF4F7FF.toInt()
    private val muted = 0xFFB6C3DC.toInt()
    private val green = 0xFF36D399.toInt()

    private external fun nativeEngineReport(): String
    companion object {
        private var nativeLoaded = false
        init {
            try { System.loadLibrary("primepc_native"); nativeLoaded = true }
            catch (_: UnsatisfiedLinkError) { nativeLoaded = false }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); render() }

    private fun render() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(22), dp(18), dp(20))
            setBackgroundColor(navy)
        }
        val scroll = ScrollView(this)
        val page = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(page)

        page.addView(txt("PRIME PC", 31f, white, true))
        page.addView(txt("WINDOWS COMPATIBILITY • ANDROID", 11f, muted, true))
        page.addView(gap(14))
        val hero = card()
        hero.addView(txt("VERSION 0.4.0", 11f, green, true))
        hero.addView(txt("Two Windows paths. One hub.", 21f, white, true))
        hero.addView(txt("Manage a Windows app/game compatibility environment and a separate full-desktop virtual-machine path.", 13f, muted))
        page.addView(hero)

        page.addView(gap(14)); page.addView(section("CHOOSE YOUR WINDOWS MODE"))
        val modes = card()
        modeText = txt("", 13f, muted)
        modes.addView(modeText); modes.addView(gap(8))
        modes.addView(action("Windows Apps & Games") { setMode("apps") })
        modes.addView(gap(6))
        modes.addView(action("Full Windows Desktop VM") { setMode("desktop") })
        modes.addView(gap(6))
        modes.addView(action("Both modes") { setMode("both") })
        page.addView(modes)
        updateMode()

        page.addView(gap(14)); page.addView(section("PERFORMANCE PROFILE"))
        val perf = card()
        profileText = txt("", 13f, muted); perf.addView(profileText); perf.addView(gap(8))
        val profileRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("Low", "Balanced", "High").forEach { p ->
            profileRow.addView(Button(this).apply {
                text = p; textSize = 12f; isAllCaps = false
                setOnClickListener { prefs.edit().putString("profile", p).apply(); updateProfile() }
            }, LinearLayout.LayoutParams(0, dp(46), 1f).apply { marginEnd = dp(4) })
        }
        perf.addView(profileRow); page.addView(perf); updateProfile()

        page.addView(gap(14)); page.addView(section("WINDOWS INSTALLER LIBRARY"))
        val files = card()
        files.addView(txt("Add .EXE and .MSI installers for cataloguing. This prototype does not execute them.", 13f, muted))
        files.addView(gap(8)); files.addView(action("＋  Choose EXE / MSI") { pickFile() })
        files.addView(gap(6))
        library = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        files.addView(library); page.addView(files); refreshFiles()

        page.addView(gap(14)); page.addView(section("DEVICE INFORMATION"))
        val device = card()
        deviceText = txt("", 13f, muted); device.addView(deviceText)
        device.addView(gap(6)); device.addView(action("Refresh device information") { updateDevice() })
        page.addView(device); updateDevice()

        page.addView(gap(14)); page.addView(section("NATIVE & VIRTUALIZATION CHECK"))
        val native = card()
        nativeText = txt("", 12f, muted); native.addView(nativeText)
        native.addView(gap(6)); native.addView(action("Refresh native checks") { updateNative() })
        page.addView(native); updateNative()

        page.addView(gap(14)); page.addView(section("ABOUT"))
        val about = card()
        about.addView(action("About Prime PC 0.4.0") {
            AlertDialog.Builder(this).setTitle("About Prime PC")
                .setMessage("Prime PC 0.4.0\n\nThis release adds mode selection and native virtualization capability diagnostics.\n\nIt does not yet bundle Wine, Box64, QEMU, a Windows image, or a graphics translation stack. Neither mode can execute Windows software in this release.")
                .setPositiveButton("Close", null).show()
        })
        page.addView(about)
        page.addView(gap(16))
        page.addView(txt("Prototype 0.4.0 • Runtime integration is the next engineering phase. No Windows software is executed by this build.", 11f, muted))
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun setMode(m: String) { prefs.edit().putString("mode", m).apply(); updateMode() }
    private fun updateMode() {
        val m = prefs.getString("mode", "both") ?: "both"
        val label = when (m) {
            "apps" -> "Selected: Windows Apps & Games\nPlanned stack: Wine + CPU translation + graphics backend."
            "desktop" -> "Selected: Full Windows Desktop VM\nPlanned stack: QEMU + compatible hardware virtualization where available."
            else -> "Selected: Both modes\nApps/games compatibility and a separate full-desktop VM path."
        }
        modeText.text = label + "\nSelection is saved locally; runtime engines are not installed yet."
    }
    private fun updateProfile() {
        val p = prefs.getString("profile", "Balanced") ?: "Balanced"
        val d = when(p) {
            "Low" -> "Lower resource target; useful for testing on constrained devices."
            "High" -> "Higher resource target; can increase heat and battery use."
            else -> "Balanced resource target for general testing."
        }
        profileText.text = "ACTIVE: $p\n$d\nPreference only; does not tune an emulator yet."
    }
    private fun pickFile() {
        val i = Intent(Intent.ACTION_OPEN_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type = "*/*" }
        startActivityForResult(i, pickerRequest)
    }
    @Deprecated("Legacy activity result callback for this starter project")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != pickerRequest || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        val name = displayName(uri) ?: uri.lastPathSegment ?: "Installer"
        val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
        if (ext !in listOf("exe", "msi")) {
            Toast.makeText(this, "Only .EXE and .MSI files are accepted.", Toast.LENGTH_LONG).show(); return
        }
        selectedFiles[name] = uri
        try { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
        refreshFiles()
    }
    private fun displayName(uri: Uri): String? = try {
        contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) { val i = it.getColumnIndex(OpenableColumns.DISPLAY_NAME); if (i >= 0) it.getString(i) else null } else null
        }
    } catch (_: Exception) { null }
    private fun refreshFiles() {
        if (!::library.isInitialized) return
        library.removeAllViews()
        if (selectedFiles.isEmpty()) { library.addView(txt("No installers added.", 12f, muted)); return }
        selectedFiles.keys.toList().forEach { n ->
            val r = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = android.view.Gravity.CENTER_VERTICAL }
            r.addView(txt("▣  $n", 12f, white), LinearLayout.LayoutParams(0, -2, 1f))
            r.addView(Button(this).apply { text = "Remove"; isAllCaps = false; setOnClickListener { selectedFiles.remove(n); refreshFiles() } })
            library.addView(r)
        }
    }
    private fun deviceInfo(): String {
        val am = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo(); am.getMemoryInfo(mi)
        return "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\n" +
            "Device: ${Build.MANUFACTURER} ${Build.MODEL}\nABIs: ${Build.SUPPORTED_ABIS.joinToString()}\n" +
            "RAM: ${mi.totalMem / 1048576} MB total; ${mi.availMem / 1048576} MB available now\n" +
            "CPU cores: ${Runtime.getRuntime().availableProcessors()}"
    }
    private fun updateDevice() { if (::deviceText.isInitialized) deviceText.text = deviceInfo() }
    private fun updateNative() {
        if (!::nativeText.isInitialized) return
        nativeText.text = if (nativeLoaded) try { nativeEngineReport() }
        catch (e: Exception) { "Native diagnostics error: ${e.message}" }
        else "Native library did not load. Check native build output and ABI packaging."
    }
    private fun section(s: String) = txt(s, 16f, white, true)
    private fun card() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(14), dp(14), dp(14)); setBackgroundColor(panel) }
    private fun action(s: String, f: () -> Unit) = Button(this).apply {
        text = s; textSize = 13f; isAllCaps = false; setTextColor(white); setBackgroundColor(blue); setOnClickListener { f() }
    }
    private fun txt(s: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = s; textSize = size; setTextColor(color); if (bold) setTypeface(typeface, Typeface.BOLD); setPadding(0, dp(3), 0, dp(5))
    }
    private fun gap(h: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(h)) }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
