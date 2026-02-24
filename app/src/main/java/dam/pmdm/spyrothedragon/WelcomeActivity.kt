package dam.pmdm.spyrothedragon

import android.app.ActivityOptions
import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import dam.pmdm.spyrothedragon.databinding.ActivityWelcomeBinding

class WelcomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWelcomeBinding
    private var soundPopup: MediaPlayer? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Si la guía ya se completó → ir directo a Main y salir
        if (hasCompletedGuide()) {
            openMainDirect()
            return
        }
        binding = ActivityWelcomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val btn = findViewById<Button>(R.id.btnStart)
        btn.backgroundTintList = null
        soundPopup = MediaPlayer.create(this, R.raw.pause_menu)

        binding.btnStart.setOnClickListener {
            soundPopup?.start()
            startApp()
        }
    }
    private fun hasCompletedGuide(): Boolean =
        getSharedPreferences("prefs", MODE_PRIVATE)
            .getBoolean("guide_completed", false)

    private fun openMainDirect() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
    private fun startApp() {
        val intent = Intent(this, MainActivity::class.java)

        val options = ActivityOptions.makeCustomAnimation(
            this,
            R.anim.fade_in,
            R.anim.fade_out
        )

        startActivity(intent, options.toBundle())
        finish()
    }
}