package com.yousaf.pingbooster

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnPing = findViewById<Button>(R.id.btnPing)
        val txtResult = findViewById<TextView>(R.id.txtResult)

        btnPing.setOnClickListener {
            txtResult.text = "पिंग चेक हो रहा है, ज़रा इंतज़ार करें..."
            thread {
                val pingResult = checkPing("8.8.8.8")
                runOnUiThread {
                    txtResult.text = pingResult
                }
            }
        }
    }

    private fun checkPing(host: String): String {
        return try {
            val process = Runtime.getRuntime().exec("/system/bin/ping -c 3 $host")
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val output = StringBuilder()
            var line: String?

            while (reader.readLine().also { line = it } != null) {
                if (line!!.contains("time=") || line!!.contains("rtt") || line!!.contains("avg")) {
                    output.append(line).append("\n")
                }
            }
            reader.close()
            process.waitFor()

            if (output.isEmpty()) "सर्वर से जवाब नहीं मिला। इंटरनेट चेक करें।"
            else "नतीजा:\n$output"
        } catch (e: Exception) {
            "मसला आया: ${e.message}"
        }
    }
}
