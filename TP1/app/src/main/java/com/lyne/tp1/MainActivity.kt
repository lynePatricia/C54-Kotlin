package com.lyne.tp1

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.File


class MainActivity : AppCompatActivity() {
    lateinit var onPopMusic: ImageButton
    lateinit var onRnb: ImageButton
    lateinit var onJazz: ImageButton
    lateinit var onInscription: Button
    lateinit var champBienvenue : TextView
    lateinit var profil : ImageView
    lateinit var style : String
    lateinit var lanceur: ActivityResultLauncher<Intent>
    var id : Identification?= null

    var isSaved = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        if(isSaved){
            isSaved = false
            val fichierSer = File(filesDir, "fichier.ser")
            if(fichierSer.exists()){
                val i = Intent(this, LectureActivity::class.java)
                startActivity(i)
            }
        }
        onPopMusic = findViewById(R.id.popButton)
        onRnb = findViewById(R.id.rnbButton)
        onJazz = findViewById(R.id.jazzButton)
        onInscription = findViewById(R.id.inscription)
        champBienvenue = findViewById(R.id.welcome)
        profil = findViewById(R.id.profil)

        lanceur = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult(),
            CallBackIdentification()
        )
        val ec = Ecouteur()
        onPopMusic.setOnClickListener(ec)
        onRnb.setOnClickListener(ec)
        onJazz.setOnClickListener(ec)
        onInscription.setOnClickListener {
            lanceur.launch(Intent(this@MainActivity, IdentificationActivity::class.java))
        }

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

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putSerializable("id", id)
    }
    inner class CallBackIdentification: ActivityResultCallback<ActivityResult>{
        override fun onActivityResult(result: ActivityResult) {
            if(result.resultCode == RESULT_OK){
                val intentRetour = result.data
                if(intentRetour != null){
                    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
                        id = intentRetour.getSerializableExtra("id", Identification::class.java)
                    }else{
                        id = intentRetour.getSerializableExtra("id") as Identification
                    }
                    champBienvenue.text = ("Hello, ${id?.prenom} ${id?.nom} !")

                    // Récupération optionnelle de la photo
                    val photoRecuperee = if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
                        intentRetour.getParcelableExtra("photo", android.graphics.Bitmap::class.java)
                    }else{
                        intentRetour.getParcelableExtra("photo") as? android.graphics.Bitmap
                    }

                    // Si la photo existe, on l'affiche, sinon on fait rien (ou image par défaut)
                    if (photoRecuperee != null) {
                        profil.setImageBitmap(photoRecuperee)
                    }
                }
            }
        }

    }
}