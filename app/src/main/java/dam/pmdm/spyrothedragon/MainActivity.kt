package dam.pmdm.spyrothedragon

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import dam.pmdm.spyrothedragon.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var navController: NavController? = null

    private var guideStep = 0 // 0=Personajes,1=Mundos,2=Coleccionables

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment: Fragment? =
            supportFragmentManager.findFragmentById(R.id.navHostFragment)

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
        showGuideStep()

        // avanzar guía al tocar overlay
        binding.guide.root.setOnClickListener {
            guideStep++
            showGuideStep()
        }
    }

    // 👇 navegación original intacta
    private fun selectedBottomMenu(menuItem: MenuItem): Boolean {
        when (menuItem.itemId) {
            R.id.nav_characters -> navController?.navigate(R.id.navigation_characters)
            R.id.nav_worlds -> navController?.navigate(R.id.navigation_worlds)
            else -> navController?.navigate(R.id.navigation_collectibles)
        }
        return true
    }

    // 👇 pasos guía
    private fun showGuideStep() {
        when (guideStep) {
            0 -> {
                navController?.navigate(R.id.navigation_characters)
                showGuide(R.id.nav_characters,
                    "Aquí podrás explorar a todos los personajes del mundo de Spyro.")
            }
            1 -> {
                navController?.navigate(R.id.navigation_worlds)
                showGuide(R.id.nav_worlds,
                    "Explora los diferentes mundos y descubre los secretos de Spyro.")
            }
            2 -> {
                navController?.navigate(R.id.navigation_collectibles)
                showGuide(R.id.nav_collectibles,
                    "Descubre los coleccionables y recompensas ocultas en Spyro.")
            }
            else -> hideGuide()
        }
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