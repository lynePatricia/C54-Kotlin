package com.lyne.tp1

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import android.widget.Toast.LENGTH_LONG
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.registerForActivityResult
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.bumptech.glide.Glide
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import java.time.LocalTime
import java.time.format.DateTimeFormatter
/**
 * Écran de lecture : diffuse la playlist avec ExoPlayer, affiche la pochette,
 * le titre, la SeekBar et le temps écoulé.
 * L'état (liste, chanson courante, position) est sérialisé dans onStop
 * pour pouvoir reprendre la lecture au même endroit.
 */
class LectureActivity : AppCompatActivity() {
    lateinit var imgCover: ImageView
    lateinit var nomMusique: TextView
    lateinit var timer: TextView
    lateinit var onPrev: ImageButton
    lateinit var onPlay: ImageButton
    lateinit var onNext: ImageButton
    lateinit var stepBack: ImageButton
    lateinit var moveForward: ImageButton
    lateinit var onSearch: Button
    lateinit var seekBar: SeekBar
    lateinit var m: MonTimer
    var temps: LocalTime = LocalTime.MIDNIGHT
    val format = DateTimeFormatter.ofPattern("mm:ss")
    var position: Int = 0
    var savedMillisecond: Long = 0L
    private var listes: ArrayList<HashMap<String, Any>>? = null
    var player: ExoPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lecture)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        imgCover = findViewById(R.id.vue)
        nomMusique = findViewById(R.id.name)
        timer = findViewById(R.id.timer)
        onPrev = findViewById(R.id.previousButton)
        onPlay = findViewById(R.id.play)
        onNext = findViewById(R.id.next)
        stepBack = findViewById(R.id.backButton)
        moveForward = findViewById(R.id.fastButton)
        seekBar = findViewById(R.id.seekBar)
        onSearch = findViewById(R.id.chercher)

        player = ExoPlayer.Builder(this).build()
        m = MonTimer(0, 0)

        onSearch.setOnClickListener {
            val i = Intent(Intent.ACTION_VIEW, Uri.parse("${listes?.get(position)?.get("extrait").toString()}"))
            startActivity(i)
        }

        onPrev.setOnClickListener {
            if (player?.hasPreviousMediaItem() == true)
                player?.seekToPreviousMediaItem()
            else
                Toast.makeText(this, "Début de la playlist", Toast.LENGTH_SHORT).show()
        }

        onPlay.setOnClickListener {
            if (player?.isPlaying == true)
                player?.pause()
            else
                player?.play()
        }

        onNext.setOnClickListener {
            if (player?.hasNextMediaItem() == true)
                player?.seekToNextMediaItem()
            else
                Toast.makeText(this, "Fin de la playlist", Toast.LENGTH_SHORT).show()
        }

        stepBack.setOnClickListener {
            val positionActuelle = player?.currentPosition ?: 0L
            val nouvellePosition = (positionActuelle - 10000).coerceAtLeast(0L)
            player?.seekTo(nouvellePosition)
        }

        moveForward.setOnClickListener {
            val positionActuelle = player?.currentPosition ?: 0L
            val duration = player?.duration ?: 0L
            val nouvellePosition = (positionActuelle + 10000).coerceAtMost(duration)
            player?.seekTo(nouvellePosition)
        }
    }

    override fun onStart() {
        super.onStart()

        var posDepart = 0

        //vérifie si l'utilisateur a cliqué sur une nouvelle liste ou chanson depuis l'accueil
        val intentList = intent.getSerializableExtra("liste") as? ArrayList<HashMap<String, Any>>

        // Nouvelle sélection depuis la liste : on repart de zéro et on supprime
        // l'ancienne sauvegarde, sinon elle écraserait ce choix à la prochaine ouverture.
        if (intentList != null && intentList.isNotEmpty()) {
            // C'est une NOUVELLE sélection : on l'utilise et on écrase/oublie l'ancien fichier
            listes = intentList
            posDepart = intent.getIntExtra("position", 0)
            position = posDepart
            savedMillisecond = 0L

            // Optionnel mais propre : on supprime l'ancienne sauvegarde pour repartir sur du neuf
            deleteFile("fichier.ser")

            Toast.makeText(this, "Nouvelle lecture", Toast.LENGTH_SHORT).show()
        } else {
            // Pas de nouvel intent (reprise de l'appli en arrière-plan), on essaie de désérialiser
            if (deserialiser()) {
                posDepart = position
            } else {
                Toast.makeText(this, "1ère Utilisation", LENGTH_LONG).show()
                posDepart = 0
            }
        }

        val currentListes = listes ?: return
        for (elem in currentListes) {
            val url = elem["extrait"].toString()
            val mediaItem = MediaItem.fromUri(url)
            player?.addMediaItem(mediaItem)
        }

        player?.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    val duration = player?.duration ?: 0L
                    if (duration > 0) {
                        seekBar.max = duration.toInt()
                        GestionTimer(duration)
                    }
                }
            }
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                super.onMediaItemTransition(mediaItem, reason)
                val currentPlayer = player
                if (currentPlayer != null) {
                    position = currentPlayer.currentMediaItemIndex
                    //remet tout à zéro visuellement pour la nouvelle chanson
                    m.cancel()
                    seekBar.progress = 0
                    timer.text = "00:00"
                    mettreAjourUI()
                    //récupère la durée de la nouvelle chanson pour lancer son timer
                    val duration = currentPlayer.duration
                    if (duration > 0) {
                        seekBar.max = duration.toInt()
                        GestionTimer(duration)
                    }
                }
            }
        })

        player?.prepare()
        player?.seekTo(posDepart, savedMillisecond)
        mettreAjourUI()
        player?.play()
    }

    override fun onStop() {
        super.onStop()
        m.cancel()

        try {
            val fos = openFileOutput("fichier.ser", MODE_PRIVATE)
            var oos = ObjectOutputStream(fos)
            oos.use {
                val indexChanson = position
                val positionMilliseconde = player?.currentPosition ?: 0L
                val listeChansons = listes
                oos.writeObject(Etat(indexChanson, positionMilliseconde, listeChansons))

            }
        }catch (e: Exception) {
            e.printStackTrace()
        }
        player?.release()
        player = null
    }

    fun mettreAjourUI() {
        val currentListes = listes ?: return
        if (position >= 0 && position < currentListes.size) {
            val rawUrl = currentListes[position]["cover"].toString()
            val highResUrl = rawUrl.replace("100x100", "600x600")
            Glide.with(this)
                .load(highResUrl)
                .into(imgCover)

            nomMusique.text = currentListes[position]["titre"].toString() + "\n" +
                    currentListes[position]["artiste"].toString()
        }
    }
    fun GestionTimer(duree: Long) {
        m.cancel()
        m = MonTimer(duree, 1000)
        m.start()
    }
    inner class MonTimer(millisInFuture: Long, countDownInterval: Long) :
        CountDownTimer(millisInFuture, countDownInterval) {
        override fun onFinish() {
        }

        override fun onTick(millisUntilFinished: Long) {
            val currentPos = player?.currentPosition ?: 0L
            seekBar.progress = currentPos.toInt()
            val seconds = currentPos / 1000
            temps = LocalTime.ofSecondOfDay(seconds % 86400)
            timer.text = temps.format(format)
        }
    }
    fun deserialiser(): Boolean{
        var isRestored = false
        try{
            var fis = openFileInput("fichier.ser")
            var ois = ObjectInputStream(fis)
            ois.use{
                val objetEtat = ois.readObject() as Etat
                position = objetEtat.indexChanson
                savedMillisecond = objetEtat.positionMilliseconde!!
                listes = objetEtat.listeChansons
                isRestored = true
            }
        }catch (e: Exception) {
            isRestored = false
            Toast.makeText(this, "1ère Utilisation", LENGTH_LONG).show()
        }
        return isRestored
    }
}