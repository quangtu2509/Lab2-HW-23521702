package com.example.androidapplab2

import android.graphics.Color
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import okhttp3.*
import org.json.JSONObject
import java.io.IOException
import okhttp3.MediaType.Companion.toMediaTypeOrNull

class MainActivity : AppCompatActivity() {

    private val client = OkHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val editText = findViewById<EditText>(R.id.editText)
        val btn = findViewById<Button>(R.id.btnSubmit)
        val resultText = findViewById<TextView>(R.id.resultText)
        val root = findViewById<LinearLayout>(R.id.rootLayout)

        btn.setOnClickListener {
            val text = editText.text.toString()
            sendRequest(text, resultText, root)
        }
    }

    private fun sendRequest(text: String, resultText: TextView, root: LinearLayout) {

        val json = JSONObject()
        json.put("text", text)

        val body = RequestBody.create(
            "application/json".toMediaTypeOrNull(),
            json.toString()
        )

        val request = Request.Builder()
            .url("http://192.168.22.118:5000/predict")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    resultText.text = "Error"
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val res = response.body?.string()
                val jsonObj = JSONObject(res!!)
                val sentiment = jsonObj.getString("sentiment")

                runOnUiThread {
                    if (sentiment == "positive") {
                        resultText.text = "😊 Positive"
                        root.setBackgroundColor(Color.GREEN)
                    } else {
                        resultText.text = "😢 Negative"
                        root.setBackgroundColor(Color.RED)
                    }
                }
            }
        })
    }
}