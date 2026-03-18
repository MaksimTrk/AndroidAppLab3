package com.example.lab2

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ViewActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val textView = TextView(this).apply {
            textSize = 18f
            setPadding(48, 48, 48, 48)
        }
        setContentView(textView)

        try {
            val fileInputStream = openFileInput("lab3_data.txt")
            val content = fileInputStream.bufferedReader().use { it.readText() }
            textView.text = if (content.isEmpty()) "Сховище порожнє" else content
        } catch (e: Exception) {
            textView.text = "Сховище порожнє"
        }
    }
}