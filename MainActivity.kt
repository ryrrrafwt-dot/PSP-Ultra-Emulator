package com.pspultra.emulator

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {

    private lateinit var gameList: LinearLayout
    private val games = mutableListOf<Pair<String, String>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val saved = getSharedPreferences("psp_games", MODE_PRIVATE)
            .getStringSet("games", emptySet()) ?: emptySet()

        saved.forEach { item ->
            val parts = item.split("|", limit = 2)
            if (parts.size == 2) games.add(parts[0] to parts[1])
        }
        createInterface()
    }

    private fun createInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 30, 24, 20)
            setBackgroundColor(Color.rgb(13, 17, 30))
        }

        val title = TextView(this).apply {
            text = "🎮 PSP ULTRA"
            textSize = 28f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "مكتبة ألعاب PSP الخاصة بك"
            textSize = 15f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 18)
        }

        val addButton = Button(this).apply {
            text = "＋ إضافة لعبة ISO / CSO"
            textSize = 16f
            setOnClickListener { selectGames() }
        }

        val heading = TextView(this).apply {
            text = "مكتبة الألعاب"
            textSize = 22f
            setTextColor(Color.WHITE)
            setPadding(0, 22, 0, 14)
        }

        gameList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val scroll = ScrollView(this).apply { addView(gameList) }

        root.addView(title)
        root.addView(subtitle)
        root.addView(addButton)
        root.addView(heading)
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        setContentView(root)
        refreshGames()
    }

    private fun selectGames() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        }
        startActivityForResult(intent, 100)
    }

    @Deprecated("Use Activity Result APIs in a future update")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != 100 || resultCode != RESULT_OK) return

        val uris = mutableListOf<Uri>()
        data?.clipData?.let { clip ->
            for (i in 0 until clip.itemCount) uris.add(clip.getItemAt(i).uri)
        } ?: data?.data?.let { uris.add(it) }

        uris.forEach { uri ->
            try {
                contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                val name = getFileName(uri)
                val extension = name.substringAfterLast(".", "").lowercase()
                if (extension == "iso" || extension == "cso") {
                    val entry = name to uri.toString()
                    if (!games.contains(entry)) games.add(entry)
                }
            } catch (_: Exception) {
                Toast.makeText(this, "تعذر استيراد الملف", Toast.LENGTH_SHORT).show()
            }
        }
        saveGames()
        refreshGames()
    }

    private fun getFileName(uri: Uri): String {
        var name = "لعبة غير معروفة"
        contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME),
            null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) name = cursor.getString(0)
        }
        return name
    }

    private fun saveGames() {
        val saved = games.map { "${it.first}|${it.second}" }.toSet()
        getSharedPreferences("psp_games", MODE_PRIVATE)
            .edit().putStringSet("games", saved).apply()
    }

    private fun refreshGames() {
        gameList.removeAllViews()
        if (games.isEmpty()) {
            val empty = TextView(this).apply {
                text = "لم تضف أي ألعاب بعد 🎮\nاضغط على زر إضافة لعبة للبدء"
                textSize = 17f
                setTextColor(Color.LTGRAY)
                gravity = Gravity.CENTER
                setPadding(10, 40, 10, 40)
            }
            gameList.addView(empty)
            return
        }

        games.forEach { game ->
            val card = TextView(this).apply {
                text = "🎮  ${game.first}"
                textSize = 16f
                setTextColor(Color.WHITE)
                setPadding(18, 22, 18, 22)
                setBackgroundColor(Color.rgb(35, 45, 68))
            }
            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 12) }
            gameList.addView(card, params)
        }
    }
}
