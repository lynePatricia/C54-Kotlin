package com.lyne.examfinal

import android.os.Bundle
import android.widget.Toast
import android.widget.Toast.LENGTH_LONG
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val queue = Volley.newRequestQueue(this)
        val url = "https://www.ericlabonte.com/cadeaux.json"

        val jsonRequest = JsonObjectRequest(Request.Method.GET,
            url,
            null,
            {response -> val tab = response.getJSONArray("cadeaux")
                decomposerReponse(tab)},
            { Toast.makeText(this, "ne marche pas", LENGTH_LONG).show()}
        )

        queue.add(jsonRequest)


    }
    fun decomposerReponse(tab : JSONArray){
        val remplir = ArrayList<HashMap<String, Any>>()

        for( i in 0..tab.length()-1){
            val temp = HashMap<String, Any>()
            temp.put("nom", tab.getJSONObject(i).getString("nom"))
            temp.put("provenance", tab.getJSONObject(i).getString("provenance"))

            remplir.add(temp)
        }
    }
}