package dam.pmdm.spyrothedragon.adapters

import android.graphics.drawable.AnimationDrawable
import android.media.MediaPlayer
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import dam.pmdm.spyrothedragon.R
import dam.pmdm.spyrothedragon.models.Character

class CharactersAdapter(
    private val list: List<Character>
) : RecyclerView.Adapter<CharactersAdapter.CharactersViewHolder>() {

    private val characterImages = mapOf(
        "spyro" to R.drawable.spyro,
        "hunter" to R.drawable.hunter,
        "elora" to R.drawable.elora,
        "ripto" to R.drawable.ripto
    )

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CharactersViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.cardview, parent, false)
        return CharactersViewHolder(view)
    }

    override fun onBindViewHolder(holder: CharactersViewHolder, position: Int) {
        val character = list[position]
        holder.nameTextView.text = character.name

        val drawableRes = characterImages[character.image] ?: R.drawable.placeholder
        holder.imageImageView.setImageResource(drawableRes)

        // Pulsación larga de Ripto
        holder.itemView.setOnTouchListener(object : View.OnTouchListener {
            private var isPressed = false
            private var startTime = 0L

            override fun onTouch(v: View?, event: MotionEvent?): Boolean {
                when (event?.action) {
                    MotionEvent.ACTION_DOWN -> {
                        if (character.image == "ripto") {
                            isPressed = true
                            startTime = System.currentTimeMillis()
                            v?.postDelayed({
                                if (isPressed && System.currentTimeMillis() - startTime >= 2000) {
                                    showRiptoEasterEgg(holder)
                                }
                            }, 2000)
                        }
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        isPressed = false
                    }
                }
                return true
            }
        })
    }

    // Animación usando ImageView de XML
    private fun showRiptoEasterEgg(holder: CharactersViewHolder) {
        val glowView: ImageView = holder.itemView.findViewById(R.id.ivRiptoGlow)
        glowView.visibility = View.VISIBLE

        // Iniciar drawable animado
        val animation = glowView.drawable as? AnimationDrawable
        animation?.start()

        // Reproducir sonido
        val mediaPlayer = MediaPlayer.create(holder.itemView.context, R.raw.gem_chests)
        mediaPlayer.start()

        // Detener animación y sonido después de 3 repeticiones (~1.5s si cada frame dura 150ms)
        holder.itemView.postDelayed({
            animation?.stop()
            glowView.visibility = View.GONE
            mediaPlayer.release()
        }, 1500)
    }

    override fun getItemCount(): Int = list.size

    class CharactersViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nameTextView: TextView = itemView.findViewById(R.id.name)
        val imageImageView: ImageView = itemView.findViewById(R.id.image)
    }
}