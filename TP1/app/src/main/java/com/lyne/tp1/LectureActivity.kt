package com.lyne.tp1

import android.os.Bundle
import android.os.CountDownTimer
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import android.widget.Toast.LENGTH_LONG
import androidx.activity.enableEdgeToEdge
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

class LectureActivity : AppCompatActivity() {
    lateinit var imgCover: ImageView
    lateinit var nomMusique: TextView
    lateinit var timer: TextView
    lateinit var onPrev: ImageButton
    lateinit var onPlay: ImageButton
    lateinit var onNext: ImageButton
    lateinit var stepBack: ImageButton
    lateinit var moveForward: ImageButton
    lateinit var seekBar: SeekBar
    lateinit var m: MonTimer
    var temps: LocalTime = LocalTime.MIDNIGHT
    val format = DateTimeFormatter.ofPattern("mm:ss")

    var position: Int = 0
    var savedMillisecond: Long = 0L
    private var listes: ArrayList<HashMap<String, Any>>? = null
    var player: ExoPlayer? = null

    lateinit var adapteur: AffichageActivity.Adapter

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

        player = ExoPlayer.Builder(this).build()
        m = MonTimer(0, 0)

        onPrev.setOnClickListener {
            if (player?.hasPreviousMediaItem() == true) {
                player?.seekToPreviousMediaItem()
            }
        }

        onPlay.setOnClickListener {
            if (player?.isPlaying == true)
                player?.pause()
            else
                player?.play()
        }

        onNext.setOnClickListener {
            if (player?.hasNextMediaItem() == true) {
                player?.seekToNextMediaItem()
            }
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

        if(deserialiser())
            posDepart = position
        else{
            listes = intent.getSerializableExtra("liste") as? ArrayList<HashMap<String, Any>>
            posDepart = intent.getIntExtra("position", 0)
            position = posDepart
            savedMillisecond = 0L
            Toast.makeText(this, "1ère Utilisation", LENGTH_LONG).show()
        }
        val currentListes = listes ?: return

        for (elem in currentListes) {
            val url = elem["extrait"].toString()
            println("ma musique " + url)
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
                player?.currentMediaItemIndex?.let { index ->
                    position = index
                    mettreAjourUI()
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
        m.cancel()
        player?.release()
        player = null
    }

    fun mettreAjourUI() {
        val currentListes = listes ?: return
        if (position >= 0 && position < currentListes.size) {
            Glide.with(this)
                .load(currentListes[position]["cover"].toString())
                .override(300, 300)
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
            timer.text = "00:00"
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