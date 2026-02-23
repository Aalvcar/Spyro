package dam.pmdm.spyrothedragon

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.VideoView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri

class SpyroVideoActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY

        setContentView(R.layout.activity_spyro_video)

        val videoView = findViewById<VideoView>(R.id.videoView)

        val uri = "android.resource://$packageName/${R.raw.spyro_trailer}".toUri()
        videoView.setVideoURI(uri)

        videoView.setOnCompletionListener {
            finish()
        }

        videoView.start()
    }
}