package com.lyne.exa1correction

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.get
import java.io.BufferedReader
import java.io.FileNotFoundException
import java.io.InputStreamReader
import java.io.ObjectInputStream
import java.io.ObjectOutputStream

class MainActivity : AppCompatActivity() {
    lateinit var spinner: Spinner
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        Toast.makeText(this,"PremiÃ¨re utilisation",Toast.LENGTH_LONG).show()
        spinner = findViewById(R.id.spinner)
        spinner.adapter = ArrayAdapter(this,android.R.layout.simple_list_item_1,remplireArrayList())

        var entier = desirialization()

        spinner.setSelection(entier)

    }

    fun remplireArrayList() : ArrayList<String> {
        val arrayList = ArrayList<String>()
        val liste_finale = ArrayList<String>()
        try {

            val opi = openFileInput("pl.txt")
            val isr = InputStreamReader(opi)
            val buffer = BufferedReader(isr)
            buffer.use {
                buffer.forEachLine { ligne -> arrayList.add(ligne) }
            }
            for(ligne in arrayList){
                if(ligne.isNotEmpty()){
                    val colonnes = ligne.split(",")
                    val mot = colonnes[0].trim()
                    liste_finale.add(mot)
                }
            }

        } catch (e: FileNotFoundException) {
            val toast = Toast.makeText(this, "languages existe pas", Toast.LENGTH_LONG)
            toast.show()
            finish()
        }
        return liste_finale
    }
    //partie qui manque :

    override fun onStop() {
        super.onStop()
        var index = spinner.selectedItemPosition
        var opf = openFileOutput("fichier.ser", MODE_PRIVATE)
        var buffer = ObjectOutputStream(opf)

        buffer.use{
            buffer.write(index)
        }

    }

    fun desirialization(): Int {
        var entier : Int
        try {
            var opf = openFileInput("fichier.ser")
            var buffer = ObjectInputStream(opf)

            buffer.use{
                entier = buffer.read()
            }

        } catch (e: Exception) {
            entier = 0
        }
        return entier
    }

}