package com.lyne.tp1

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat


class MainActivity : AppCompatActivity() {
    lateinit var onPopMusic: ImageButton
    lateinit var onRnb: ImageButton
    lateinit var onJazz: ImageButton
    lateinit var style : String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        onPopMusic = findViewById(R.id.popButton)
        onRnb = findViewById(R.id.rnbButton)
        onJazz = findViewById(R.id.jazzButton)

        val ec = Ecouteur()
        val fichierExiste = fileList().contains("fichier.ser")
        if(fichierExiste){
            val intent = Intent(this, LectureActivity::class.java)
            startActivity(intent)
            finish()
            return
        }
        setContentView(R.layout.activity_main)

        onPopMusic.setOnClickListener(ec)
        onRnb.setOnClickListener(ec)
        onJazz.setOnClickListener(ec)

    }
    inner class Ecouteur : View.OnClickListener{
        override fun onClick(v : View?){
            val i = Intent(this@MainActivity, AffichageActivity::class.java)
            if(v == onPopMusic)
                style = "POP"
            else if(v == onRnb)
                style = "RNB"
            else
                style = "JAZZ"

            i.putExtra("style", style)
            startActivity(i)
        }
    }
}