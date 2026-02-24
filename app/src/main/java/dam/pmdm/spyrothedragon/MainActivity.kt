package dam.pmdm.spyrothedragon

import android.media.MediaPlayer
import android.os.Bundle
import android.view.*
import android.widget.Button
import android.widget.FrameLayout
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import dam.pmdm.spyrothedragon.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private var soundNext: MediaPlayer? = null
    private var soundComplete: MediaPlayer? = null
    private lateinit var binding: ActivityMainBinding
    private var navController: NavController? = null

    private var guideStep = 0

    companion object {
        private const val PULSE_DURATION = 4000L
        private const val RING_DELAY = 800L
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(false)

        val navHostFragment: Fragment? =
            supportFragmentManager.findFragmentById(R.id.navHostFragment)

        soundNext = MediaPlayer.create(this, R.raw.gem_chests)
        soundComplete = MediaPlayer.create(this, R.raw.fireball_attack)

        navHostFragment?.let {
            navController = NavHostFragment.findNavController(it)
            NavigationUI.setupWithNavController(binding.navView, navController!!)
            NavigationUI.setupActionBarWithNavController(this, navController!!)
        }

        binding.navView.setOnItemSelectedListener { menuItem ->
            selectedBottomMenu(menuItem)
        }

        navController?.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.navigation_characters,
                R.id.navigation_worlds,
                R.id.navigation_collectibles -> {
                    supportActionBar?.setDisplayHomeAsUpEnabled(false)
                }
                else -> supportActionBar?.setDisplayHomeAsUpEnabled(true)
            }
        }

        binding.guide.btnNextGuide.setOnClickListener {
            soundNext?.start()
            guideStep++
            showGuideStep()
        }

        binding.guide.btnSkipGuide.setOnClickListener {
            soundComplete?.start()
            completeGuide()
        }

        if (!hasCompletedGuide()) {
            guideStep = 0
            showGuideStep()
        } else {
            hideGuide()
        }

        binding.guide.root.setOnClickListener { }
    }

    // Animacion del anillo triple
    private fun startPulse(view: View, delay: Long) {
        val duration = PULSE_DURATION - delay

        view.animate()
            .cancel()

        view.scaleX = 1.6f
        view.scaleY = 1.6f
        view.alpha = 1f

        view.animate()
            .scaleX(0.3f)
            .scaleY(0.3f)
            .alpha(0.1f)
            .setStartDelay(delay)
            .setDuration(duration)
            .withEndAction {
                startPulse(view, delay)
            }
            .start()
    }

    private fun startTriplePulse(ring1: View, ring2: View,ring3: View) {
        startPulse(ring1, 0)
        startPulse(ring2, RING_DELAY)
        startPulse(ring3, RING_DELAY+RING_DELAY)
    }

    // Guia pasos por paso, llama a mostrar guia, pasando el texto y la pos del boton
    private fun showGuideStep() {
        when (guideStep) {
            0 -> showGuide(R.id.nav_characters, "Aquí podrás explorar a todos los personajes del mundo de Spyro.")
            1 -> showGuide(R.id.nav_worlds, "Explora los diferentes mundos y descubre los secretos de Spyro.")
            2 -> showGuide(R.id.nav_collectibles, "Descubre los coleccionables y recompensas ocultas en Spyro.")
            3 -> showGuideActionBarInfo("Pulsa aquí para obtener información sobre la aplicación y sus créditos.")
            4 -> {
                soundComplete?.start()
                showGuideSummary()
            }
            else -> completeGuide()
        }
    }

    private fun showGuide(buttonId: Int, text: String) {
        val overlay = binding.guide.root
        val txt = binding.guide.txtGuide
        val ring1 = binding.guide.imgHighlight
        val ring2 = binding.guide.imgHighlight2
        val ring3 = binding.guide.imgHighlight3


        overlay.visibility = View.VISIBLE
        txt.text = text

        binding.navView.selectedItemId = buttonId

        overlay.post {
            val button = binding.navView.findViewById<View>(buttonId)
            positionHighlightOverView(button, ring1)
            positionHighlightOverView(button, ring2)
            positionHighlightOverView(button, ring3)

            ring1.visibility = View.VISIBLE
            ring2.visibility = View.VISIBLE
            ring3.visibility = View.VISIBLE
            startTriplePulse(ring1, ring2,ring3)
        }

        animateText(txt)
    }

    private fun showGuideActionBarInfo(text: String) {
        val overlay = binding.guide.root
        val txt = binding.guide.txtGuide
        val ring1 = binding.guide.imgHighlight
        val ring2 = binding.guide.imgHighlight2
        val ring3 = binding.guide.imgHighlight3

        overlay.visibility = View.VISIBLE
        txt.text = text

        val toolbar = binding.toolbar
        toolbar.post {
            val infoView = toolbar.findViewById<View>(R.id.action_info)
            infoView?.let { target ->
                positionHighlightOverView(target, ring1)
                positionHighlightOverView(target, ring2)
                positionHighlightOverView(target, ring3)


                ring1.visibility = View.VISIBLE
                ring2.visibility = View.VISIBLE
                ring3.visibility = View.VISIBLE
                startTriplePulse(ring1, ring2,ring3)
            }
        }

        animateText(txt)
    }

    private fun animateText(txt: View) {
        txt.alpha = 0f
        txt.scaleX = 1.8f
        txt.scaleY = 1.8f
        txt.animate().alpha(0.8f).scaleX(1f).scaleY(1f).setDuration(1000).start()
    }

    private fun showGuideSummary() {
        val overlay = binding.guide.root
        val txt = binding.guide.txtGuide

        overlay.visibility = View.VISIBLE
        binding.guide.imgHighlight.visibility = View.GONE
        binding.guide.imgHighlight2.visibility = View.GONE
        binding.guide.imgHighlight3.visibility = View.GONE


        txt.text = getString(R.string.guide_summary)
        binding.guide.btnNextGuide.visibility = View.GONE
        binding.guide.btnSkipGuide.visibility = View.GONE

        val button = Button(this).apply {
            text = context.getString(R.string.comenzar)
            textSize = 16f
            setTextColor(resources.getColor(android.R.color.white, theme))
            setBackgroundResource(R.drawable.bg_guide_button)
            setPadding(40, 20, 40, 20)
            setOnClickListener { completeGuide() }
        }

        val overlayGroup = overlay as ViewGroup
        overlayGroup.addView(button)

        val params = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT
        )
        params.gravity = Gravity.CENTER or Gravity.BOTTOM
        params.bottomMargin = 120
        button.layoutParams = params

        txt.alpha = 0f
        txt.scaleX = 1.8f
        txt.scaleY = 1.8f
        txt.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(1000).start()
    }

    private fun positionHighlightOverView(target: View, highlight: View) {
        val overlay = binding.guide.root

        val targetLocation = IntArray(2)
        target.getLocationOnScreen(targetLocation)

        val overlayLocation = IntArray(2)
        overlay.getLocationOnScreen(overlayLocation)

        highlight.x =
            targetLocation[0] - overlayLocation[0] + target.width / 2f - highlight.width / 2f
        highlight.y =
            targetLocation[1] - overlayLocation[1] + target.height / 2f - highlight.height / 2f
    }

    private fun hideGuide() {
        binding.guide.root.visibility = View.GONE
    }

    private fun hasCompletedGuide(): Boolean =
        getSharedPreferences("prefs", MODE_PRIVATE)
            .getBoolean("guide_completed", false)

    private fun setGuideCompleted() =
        getSharedPreferences("prefs", MODE_PRIVATE)
            .edit { putBoolean("guide_completed", true) }

    private fun completeGuide() {
        hideGuide()
        setGuideCompleted()

        // volver al primer tab (Characters)
        binding.navView.selectedItemId = R.id.nav_characters
    }

    // Navegacion
    private fun selectedBottomMenu(menuItem: MenuItem): Boolean {
        when (menuItem.itemId) {
            R.id.nav_characters -> navController?.navigate(R.id.navigation_characters)
            R.id.nav_worlds -> navController?.navigate(R.id.navigation_worlds)
            R.id.nav_collectibles -> navController?.navigate(R.id.navigation_collectibles)
            else -> navController?.navigate(R.id.navigation_characters)
        }
        return true
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.about_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return if (item.itemId == R.id.action_info) {
            showInfoDialog()
            true
        } else super.onOptionsItemSelected(item)
    }

    private fun showInfoDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.title_about)
            .setMessage(R.string.text_about)
            .setPositiveButton(R.string.accept, null)
            .show()
    }
}