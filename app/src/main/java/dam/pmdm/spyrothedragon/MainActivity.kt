package dam.pmdm.spyrothedragon

import android.os.Bundle
import android.view.Gravity
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import dam.pmdm.spyrothedragon.databinding.ActivityMainBinding
import android.media.MediaPlayer
import androidx.core.content.edit

class MainActivity : AppCompatActivity() {


    private var soundNext: MediaPlayer? = null
    private var soundComplete: MediaPlayer? = null
    private lateinit var binding: ActivityMainBinding
    private var navController: NavController? = null

    private var guideStep = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        startPulse(binding.guide.imgHighlight)

        val navHostFragment: Fragment? =
            supportFragmentManager.findFragmentById(R.id.navHostFragment)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(false)
        soundNext = MediaPlayer.create(this, R.raw.gem_chests)
        soundComplete = MediaPlayer.create(this, R.raw.fireball_attack)

        // Botón siguiente
        binding.guide.btnNextGuide.setOnClickListener {
            soundNext?.start()
            guideStep++
            showGuideStep()
        }

        // Botón omitir
        binding.guide.btnSkipGuide.setOnClickListener {
            soundComplete?.start()
            completeGuide()
        }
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

        // iniciar guía
        if (!hasCompletedGuide()) {
            guideStep = 0
            showGuideStep()
        } else {
            hideGuide()
        }
        binding.guide.root.setOnClickListener {
            // no hace nada solo bloquea interacción
        }

    }

    // navegación
    private fun selectedBottomMenu(menuItem: MenuItem): Boolean {
        when (menuItem.itemId) {
            R.id.nav_characters -> navController?.navigate(R.id.navigation_characters)
            R.id.nav_worlds -> navController?.navigate(R.id.navigation_worlds)
            else -> navController?.navigate(R.id.navigation_collectibles)
        }
        return true
    }

    // pasos de la guía
    private fun showGuideStep() {
        when (guideStep) {
            0 -> {
                navController?.navigate(R.id.navigation_characters)
                showGuide(
                    R.id.nav_characters,
                    "Aquí podrás explorar a todos los personajes del mundo de Spyro."
                )
            }

            1 -> {
                navController?.navigate(R.id.navigation_worlds)
                showGuide(
                    R.id.nav_worlds,
                    "Explora los diferentes mundos y descubre los secretos de Spyro."
                )
            }

            2 -> {
                navController?.navigate(R.id.navigation_collectibles)
                showGuide(
                    R.id.nav_collectibles,
                    "Descubre los coleccionables y recompensas ocultas en Spyro."
                )
            }

            3 -> {
                showGuideActionBarInfo(
                    "Pulsa aquí para obtener información sobre la aplicación y sus créditos."
                )
            }

            4 -> {
                soundComplete?.start()
                // Paso final: resumen
                showGuideSummary()
            }

            else -> completeGuide()
        }
    }

    private fun showGuideSummary() {
        val overlay = binding.guide.root
        val txt = binding.guide.txtGuide
        val highlight = binding.guide.imgHighlight

        overlay.visibility = View.VISIBLE
        highlight.visibility = View.GONE

        txt.text = getString(R.string.guide_summary)

        //  ocultar Next y Saltar
        binding.guide.btnNextGuide.visibility = View.GONE
        binding.guide.btnSkipGuide.visibility = View.GONE

        // Crear botón Comenzar
        val button = Button(this).apply {
            text = context.getString(R.string.comenzar)
            textSize = 16f
            setTextColor(resources.getColor(android.R.color.white, theme))
            setBackgroundResource(R.drawable.bg_guide_button)
            setPadding(40, 20, 40, 20)

            setOnClickListener {
                completeGuide()
            }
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

        // Animación
        txt.alpha = 0f
        txt.scaleX = 1.8f
        txt.scaleY = 1.8f
        txt.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(1000)
            .start()
    }

    private fun hasCompletedGuide(): Boolean {
        val prefs = getSharedPreferences("prefs", MODE_PRIVATE)
        return prefs.getBoolean("guide_completed", false)
    }

    private fun setGuideCompleted() {
        val prefs = getSharedPreferences("prefs", MODE_PRIVATE)
        prefs.edit { putBoolean("guide_completed", true) }
    }

    private fun completeGuide() {
        hideGuide()
        setGuideCompleted()
    }

    private fun showGuideActionBarInfo(text: String) {
        val overlay = binding.guide.root
        val txt = binding.guide.txtGuide
        val highlight = binding.guide.imgHighlight

        overlay.visibility = View.VISIBLE
        txt.text = text

        // Obtener el view del MenuItem info directamente desde la toolbar
        val toolbar = binding.toolbar
        toolbar.post {
            val infoView = toolbar.findViewById<View>(R.id.action_info)
            infoView?.let { target ->
                val targetLocation = IntArray(2)
                target.getLocationOnScreen(targetLocation)

                val overlayLocation = IntArray(2)
                overlay.getLocationOnScreen(overlayLocation)

                highlight.x = targetLocation[0] - overlayLocation[0] + target.width / 2f - highlight.width / 2f
                highlight.y = targetLocation[1] - overlayLocation[1] + target.height / 2f - highlight.height / 2f

                // Hacer visible el anillo y animarlo
                highlight.visibility = View.VISIBLE
                startPulse(highlight)
            }
        }

        // Animación del texto
        txt.alpha = 0f
        txt.scaleX = 1.8f
        txt.scaleY = 1.8f
        txt.animate()
            .alpha(0.8f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(1000)
            .start()
    }

    private fun positionHighlightOverView(target: View) {
        val highlight = binding.guide.imgHighlight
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

    private fun startPulse(view: View) {
        view.animate()
            .scaleX(1.0f)
            .scaleY(1.0f)
            .setDuration(0).alpha(0.5f)
            .withEndAction { shrink(view) }
            .start()
    }

    private fun shrink(view: View) {
        view.animate()
            .scaleX(0.6f)
            .scaleY(0.6f)
            .setDuration(1000).alpha(1f)
            .withEndAction { startPulse(view) }
            .start()
    }

    private fun showGuide(buttonId: Int, text: String) {
        val overlay = binding.guide.root
        val txt = binding.guide.txtGuide

        overlay.visibility = View.VISIBLE
        txt.text = text
        // Posicionar highlight
        overlay.post { positionHighlightOverButton(buttonId) }

        // Animación del texto
        txt.alpha = 0f
        txt.scaleX = 1.8f
        txt.scaleY = 1.8f

        txt.animate()
            .alpha(0.8f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(1000)
            .start()
    }

    private fun hideGuide() {
        binding.guide.root.visibility = View.GONE
    }

    private fun positionHighlightOverButton(buttonId: Int) {
        val button = binding.navView.findViewById<View>(buttonId)
        val highlight = binding.guide.imgHighlight
        val overlay = binding.guide.root

        val buttonLocation = IntArray(2)
        button.getLocationOnScreen(buttonLocation)

        val overlayLocation = IntArray(2)
        overlay.getLocationOnScreen(overlayLocation)

        highlight.x =
            buttonLocation[0] - overlayLocation[0] + button.width / 2f - highlight.width / 2f
        highlight.y =
            buttonLocation[1] - overlayLocation[1] + button.height / 2f - highlight.height / 2f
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