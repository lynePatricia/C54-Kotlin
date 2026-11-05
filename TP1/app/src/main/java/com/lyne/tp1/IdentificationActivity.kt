package com.lyne.tp1

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Page d'identification
 * l'utilisateur rentre son nom et son prénom
 * et décide s'il veut oui ou non une photo de profil
 * en cliquant sur photo de profil il est dirigé vers l'appareil photo
 * et un boomerang le renvoie à la page d'identification
 * sa photo et ses informations sont ensuite sauvegardés dans la classe Identification
 */
class IdentificationActivity : AppCompatActivity() {
    lateinit var champNom: EditText
    lateinit var champPrenom: EditText
    lateinit var onImage: Button
    lateinit var onConfirmation: Button
    lateinit var bitmap: Bitmap
    var lanceur : ActivityResultLauncher<Intent>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_identification)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        champNom = findViewById(R.id.nom)
        champPrenom = findViewById(R.id.prenom)
        onImage = findViewById(R.id.photo)
        onConfirmation = findViewById(R.id.confirmer)

        lanceur = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult(),
            CallBackPhoto())

        onImage.setOnClickListener {
            val i = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            lanceur!!.launch(i)
        }
        onConfirmation.setOnClickListener {
            val retour = Intent()
            var id = Identification(champPrenom.text.toString(), champNom.text.toString())
            retour.putExtra("id", id)
            //Si une photo a été prise, on l'ajoute à part dans l'Intent
            if (::bitmap.isInitialized) {
                retour.putExtra("photo", bitmap)
            }
            setResult(RESULT_OK, retour)
            finish()
        }
    }
    inner class CallBackPhoto : ActivityResultCallback<ActivityResult> {
        override fun onActivityResult(result: ActivityResult) {
            val photo = result.data!!.extras
            bitmap = photo!!.get("data") as Bitmap
        }

    }
}