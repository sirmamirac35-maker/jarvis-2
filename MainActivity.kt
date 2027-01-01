package com.example.jarvis

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.text.Normalizer
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var status: TextView
    private lateinit var log: TextView
    private lateinit var tts: TextToSpeech
    private var torchOn = false
    private val voiceRequest = 100
    private val permissionRequest = 101
    private var pendingContactAction: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildUi()
    }

    private fun buildUi() {
        val bg = 0xFF071321.toInt()
        val cyan = 0xFF42E8F5.toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 36, 24, 24)
            setBackgroundColor(bg)
        }
        val title = TextView(this).apply {
            text = "J.A.R.V.I.S"
            textSize = 30f
            setTextColor(cyan)
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "ANDROID ASSISTANT  •  BUILD 0.1"
            textSize = 11f
            setTextColor(0xFF91AAB8.toInt())
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "Sistem hazır, efendim."
            textSize = 18f
            setTextColor(-1)
            gravity = Gravity.CENTER
            setPadding(8, 28, 8, 24)
        }
        val speak = Button(this).apply {
            text = "🎙  JARVIS'E KONUŞ"
            setOnClickListener { startVoiceInput() }
        }
        val apps = Button(this).apply {
            text = "Uygulama listesi"
            setOnClickListener { showApps() }
        }
        val torch = Button(this).apply {
            text = "Feneri aç / kapat"
            setOnClickListener { toggleTorch() }
        }
        val help = Button(this).apply {
            text = "Komut örnekleri"
            setOnClickListener {
                respond("Uygulama aç, feneri aç, annemi ara veya mesaj yaz diyebilirsiniz.")
            }
        }
        log = TextView(this).apply {
            text = "Komut geçmişi burada görünecek."
            textSize = 14f
            setTextColor(0xFFB8CBD5.toInt())
            setPadding(8, 20, 8, 8)
        }
        root.addView(title)
        root.addView(subtitle)
        root.addView(status)
        listOf(speak, apps, torch, help).forEach {
            root.addView(it, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 10 })
        }
        root.addView(log)
        setContentView(ScrollView(this).apply { addView(root) })
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) tts.language = Locale("tr", "TR")
    }

    private fun startVoiceInput() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "tr-TR")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Efendim, sizi dinliyorum.")
        }
        try { startActivityForResult(intent, voiceRequest) }
        catch (_: Exception) { respond("Bu cihazda sesli tanıma hizmeti bulunamadı.") }
    }

    @Deprecated("Legacy activity result API used for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == voiceRequest && resultCode == RESULT_OK) {
            val spoken = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (spoken != null) handleCommand(spoken)
        }
    }

    private fun normalize(value: String): String {
        val noMarks = Normalizer.normalize(value.lowercase(Locale("tr", "TR")), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
        return noMarks.replace("ı", "i").replace(Regex("[^a-z0-9 ]"), " ")
            .replace(Regex("\\s+"), " ").trim()
    }

    private fun handleCommand(raw: String) {
        val cmd = normalize(raw)
        log.text = "Sen: $raw"
        when {
            cmd.contains("fener") && (cmd.contains("ac") || cmd.contains("yak")) -> toggleTorch(true)
            cmd.contains("fener") && (cmd.contains("kapat") || cmd.contains("sondur")) -> toggleTorch(false)
            cmd.startsWith("ara ") || cmd.contains(" ara") -> {
                val name = cmd.removePrefix("jarvis ").substringBefore(" ara").trim()
                    .ifBlank { cmd.removePrefix("ara ").trim() }
                callContact(name)
            }
            cmd.contains("mesaj") -> {
                respond("Mesajı göndermeden önce telefonunun mesajlaşma uygulamasında kontrol etmenizi sağlayacağım. Kişi adını ve mesaj metnini bu ilk sürümde ekrandan girmeniz gerekiyor.")
                openSmsComposer()
            }
            cmd.contains("ac") || cmd.contains("başlat") -> {
                val target = cmd.replace("jarvis", "").replace("uygulamasini", "")
                    .replace("uygulamasi", "").replace("uygulamasını", "")
                    .replace("uygulamasini ac", "").replace("ac", "").trim()
                openApp(target)
            }
            else -> respond("Komutu henüz tanıyamadım. Uygulama aç, feneri aç veya ara komutlarını deneyin.")
        }
    }

    private fun openApp(spokenName: String) {
        val apps = packageManager.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0
        )
        val aliases = mapOf(
            "insta" to listOf("instagram"),
            "instagrami" to listOf("instagram"),
            "vatsap" to listOf("whatsapp"),
            "whatsap" to listOf("whatsapp"),
            "yutub" to listOf("youtube"),
            "youtube" to listOf("youtube"),
            "roblox" to listOf("roblox")
        )
        val key = normalize(spokenName)
        val terms = aliases[key] ?: listOf(key)
        val match = apps.firstOrNull { info ->
            val label = normalize(info.loadLabel(packageManager).toString())
            terms.any { term -> label.contains(term) || term.contains(label) }
        }
        if (match != null) {
            val launch = packageManager.getLaunchIntentForPackage(match.activityInfo.packageName)
            if (launch != null) {
                startActivity(launch)
                respond("${match.loadLabel(packageManager)} açılıyor.")
                return
            }
        }
        respond("Bu isimle bir uygulama bulamadım. Uygulama listesini açabilirsiniz.")
    }

    private fun showApps() {
        val apps = packageManager.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0
        ).map { it.loadLabel(packageManager).toString() }.distinct().sorted()
        respond("Telefonda ${apps.size} başlatılabilir uygulama buldum.")
        log.text = apps.joinToString("\n")
    }

    private fun toggleTorch(force: Boolean? = null) {
        try {
            val manager = getSystemService(CAMERA_SERVICE) as CameraManager
            val cameraId = manager.cameraIdList.firstOrNull { id ->
                manager.getCameraCharacteristics(id)
                    .get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
            if (cameraId == null) { respond("Bu cihazda fener bulunamadı."); return }
            torchOn = force ?: !torchOn
            manager.setTorchMode(cameraId, torchOn)
            respond(if (torchOn) "Fener açıldı." else "Fener kapatıldı.")
        } catch (_: Exception) { respond("Fener kontrol edilemedi. Kamera erişimini kontrol edin.") }
    }

    private fun callContact(name: String) {
        if (checkSelfPermission(Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            pendingContactAction = name
            requestPermissions(arrayOf(Manifest.permission.READ_CONTACTS), permissionRequest)
            return
        }
        val number = findNumber(name)
        if (number == null) { respond("$name kişisini rehberde bulamadım."); return }
        startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
        respond("$name için arama ekranı açıldı. Aramayı siz başlatabilirsiniz.")
    }

    private fun findNumber(name: String): String? {
        val cursor = contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER, ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME),
            null, null, null
        ) ?: return null
        cursor.use {
            while (it.moveToNext()) {
                val contact = normalize(it.getString(1) ?: "")
                if (contact.contains(name) || name.contains(contact)) return it.getString(0)
            }
        }
        return null
    }

    private fun openSmsComposer() {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:"))
        try { startActivity(intent) } catch (_: Exception) { respond("Mesajlaşma uygulaması açılamadı.") }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, results: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, results)
        if (requestCode == permissionRequest && results.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            pendingContactAction?.let { callContact(it) }
            pendingContactAction = null
        } else if (requestCode == permissionRequest) {
            respond("Rehber izni verilmediği için kişiyi bulamıyorum.")
        }
    }

    private fun respond(message: String) {
        status.text = "Efendim, $message"
        log.text = message
        if (::tts.isInitialized) tts.speak("Efendim, $message", TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }

    override fun onDestroy() {
        if (::tts.isInitialized) { tts.stop(); tts.shutdown() }
        super.onDestroy()
    }
}
