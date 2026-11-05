package com.lyne.examen2

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.SimpleAdapter
import android.widget.TextView
import android.widget.Toast
import android.widget.Toast.LENGTH_LONG
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.Request
import com.android.volley.VolleyError
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.beust.klaxon.Klaxon
import org.json.JSONArray

class MainActivity : AppCompatActivity() {
    lateinit var champTitre: TextView
    lateinit var liste: ListView
    lateinit var onVerifier: Button
    val remplir = ArrayList<HashMap<String, Any>>()
    val listeRep = ArrayList<HashMap<String, Any>>()
    var first: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        champTitre = findViewById(R.id.texteTitre)
        liste = findViewById(R.id.liste)
        onVerifier = findViewById(R.id.boutonVerifier)

        val  queue = Volley.newRequestQueue(this)
        val url = "https://ericlabonte.com/questions_kotlin.json"

        val jsonRequest = JsonObjectRequest(Request.Method.GET,
            url,
            null,
            {response ->
                val tab = response.getJSONArray("questions")
                decomposerReponse(tab)

            },
            {Toast.makeText(this, "ne marche pas", LENGTH_LONG).show()}
        )

        //trouvez un moyen d'extraire le contenu de "choix réponses"
        // et le mettre dans une liste
        //afficher dans la listView
        val jsonRequest2 = JsonObjectRequest(Request.Method.GET,
            url,
            null,
            {response ->
                val tab = response.getJSONArray("questions")
                for(i in 0 until tab.length()-1){
                    val temp = HashMap<String, Any>()
                    temp.put("A", tab.getJSONObject(i).get("A"))
                    temp.put("B", tab.getJSONObject(i).get("B"))
                    temp.put("C", tab.getJSONObject(i).get("C"))

                    //listeReponse.add(temp)
                    println(listeRep)
                    //faire le arrayAdapter ici
                    val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, listeRep)
                    liste.adapter = adapter
                }
            },
            {Toast.makeText(this, "ne marche pas", LENGTH_LONG).show()}
        )
        queue.add(jsonRequest)
        //queue.add(jsonRequest2)

        liste.setOnItemClickListener{_, _, position, _ ->
            if(first){
                if(position == 3){
                    onVerifier.isEnabled = true
                    onVerifier.text = "Bonne réponse! cliquez sur le bouton pour passer à la question suivante"
                }else{
                    onVerifier.isEnabled= false
                    onVerifier.text = "Mauvaise réponse ! Essayez de nouveau!"
                }
            }else{
                if(position == 2){
                    onVerifier.isEnabled = true
                    onVerifier.text = "Bonne réponse! cliquez sur le bouton pour passer à la question suivante"
                }else{
                    onVerifier.isEnabled= false
                    onVerifier.text = "Mauvaise réponse ! Essayez de nouveau!"
                }
            }
        }

        onVerifier.setOnClickListener {
            first = false
        }
    }
    fun decomposerReponse(tab : JSONArray){
        for( i in 0..tab.length()-1){
            val temp = HashMap<String, Any>()
            temp.put("libelle", tab.getJSONObject(i).get("libelle"))
            temp.put("choix", tab.getJSONObject(i).get("choix_reponses"))
            remplir.add(temp)
        }
        champTitre.text = remplir.get(0).get("libelle").toString()

        //essaie harcodé
        val t = HashMap<String, Any>()
        t.put("A", "JsonArrayRequest")
        t.put("B", "JsonObjectRequest")
        t.put("C", "StringRequest")
        listeRep.add(t)
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, listeRep)
        liste.adapter = adapter
    }

}
