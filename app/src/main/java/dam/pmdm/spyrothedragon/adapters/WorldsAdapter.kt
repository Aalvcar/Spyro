package dam.pmdm.spyrothedragon.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import dam.pmdm.spyrothedragon.R
import dam.pmdm.spyrothedragon.SpyroVideoActivity
import dam.pmdm.spyrothedragon.models.World

class WorldsAdapter(
    private val list: List<World>
) : RecyclerView.Adapter<WorldsAdapter.WorldsViewHolder>() {

    private val worldImages = mapOf(
        "sunny_beach" to R.drawable.sunny_beach,
        "midday_gardens" to R.drawable.midday_gardens,
        "autumn_plains" to R.drawable.autumn_plains,
        "glimmer" to R.drawable.glimmer,
        "cloud_spires" to R.drawable.cloud_spires,
        "hurricane_halls" to R.drawable.hurricane_halls,
        "frozen_altars" to R.drawable.frozen_altars,
        "lost_fleet" to R.drawable.lost_fleet,
        "sunset_beach" to R.drawable.sunset_beach
    )

    private var lastWorldId: Int = -1
    private var tapCount = 0
    private var lastTapTime: Long = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WorldsViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.cardview, parent, false)
        return WorldsViewHolder(view)
    }

    override fun onBindViewHolder(holder: WorldsViewHolder, position: Int) {
        val world = list[position]
        holder.nameTextView.text = world.name

        val drawableRes = worldImages[world.image] ?: R.drawable.placeholder
        holder.imageImageView.setImageResource(drawableRes)

        // CLICK en el mundo, llamo a funcion y hago el count, si no es el mismo o ha pasado 1sec lo reseteo
        holder.itemView.setOnClickListener {
            onWorldClicked(holder.itemView, position)
        }
    }

    override fun getItemCount(): Int = list.size

    private fun onWorldClicked(view: View, worldId: Int) {
        val now = System.currentTimeMillis()

        if (worldId == lastWorldId && now - lastTapTime < 1000) {
            tapCount++
        } else {
            tapCount = 1
        }

        lastWorldId = worldId
        lastTapTime = now

        if (tapCount == 3) {
            tapCount = 0
            openSpyroEasterEgg(view)
        }
    }

    private fun openSpyroEasterEgg(view: View) {
        val context = view.context
        val intent = Intent(context, SpyroVideoActivity::class.java)
        context.startActivity(intent)
    }

    class WorldsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nameTextView: TextView = itemView.findViewById(R.id.name)
        val imageImageView: ImageView = itemView.findViewById(R.id.image)
    }
}