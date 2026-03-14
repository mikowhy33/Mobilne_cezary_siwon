package pl.wsei.pam.lab02

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
// Prawdopodobnie ten import zadziała (sprawdź co podpowiada Alt+Enter):
import pl.wsei.pam.lab01.R

class Lab02Activity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // To ładuje Twój layout XML
        setContentView(R.layout.activity_lab02)
    }
}