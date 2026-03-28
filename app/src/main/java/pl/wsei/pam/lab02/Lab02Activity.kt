package pl.wsei.pam.lab02

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

import pl.wsei.pam.lab01.R
import android.widget.Button
import android.content.Intent

import pl.wsei.pam.lab03.ui.Lab03Activity

class Lab02Activity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lab02)

        // 1. Łapiemy przyciski z pliku XML
        val btn6x6 = findViewById<Button>(R.id.main_6_6_board)
        val btn4x4 = findViewById<Button>(R.id.main_4_4_board)
        val btn4x3 = findViewById<Button>(R.id.main_4_3_board)
        val btn3x2 = findViewById<Button>(R.id.main_3_2_board)

        // 2. Podpinamy akcje na kliknięcie
        btn6x6.setOnClickListener { openMemoryBoard(6, 6) }
        btn4x4.setOnClickListener { openMemoryBoard(4, 4) }
        btn4x3.setOnClickListener { openMemoryBoard(4, 3) }
        btn3x2.setOnClickListener { openMemoryBoard(3, 2) }
    }

    // 3.  instrukcje (wersja z tablicą)
    private fun openMemoryBoard(rows: Int, cols: Int) {
        val intent = Intent(this, Lab03Activity::class.java)

        // Pakujemy wiersze i kolumny do tablicy [rows, cols]
        val size: IntArray = intArrayOf(rows, cols)

        // Wrzucamy tablicę do bagażnika
        intent.putExtra("size", size)

        // Odpalamy nowy ekran
        startActivity(intent)
    }
}