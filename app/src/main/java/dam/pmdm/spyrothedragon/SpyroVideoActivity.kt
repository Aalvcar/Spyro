package dam.pmdm.spyrothedragon

import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import dam.pmdm.spyrothedragon.databinding.ActivitySpyroVideoBinding
import androidx.core.net.toUri

class SpyroVideoActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySpyroVideoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySpyroVideoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val videoUri = "android.resource://${packageName}/${R.raw.spyro_trailer}".toUri()
        binding.videoView.setVideoURI(videoUri)
        binding.videoView.setOnCompletionListener {
            finish()
        }
        binding.videoView.start()

        binding.btnSkipVideo.setOnClickListener {
            finish()
        }

        binding.btnPauseVideo.setOnClickListener {
            binding.videoView.pause()
        }

        binding.btnPlayVideo.setOnClickListener {
            binding.videoView.start()
        }
    }
}