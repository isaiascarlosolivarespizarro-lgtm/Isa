package com.pasajero.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException
import com.pasajero.app.BuildConfig
import com.pasajero.app.R
import com.pasajero.app.data.repository.AuthRepository
import com.pasajero.app.databinding.ActivityWelcomeBinding
import com.pasajero.app.ui.main.MainActivity
import com.pasajero.app.util.gone
import com.pasajero.app.util.visible
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Modern welcome screen with entrance animations and Google Sign-In.
 * Falls back to DEMO sign-in when no real Web Client ID is configured.
 */
class WelcomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWelcomeBinding
    private lateinit var auth: AuthRepository

    private val googleLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            auth.handleGoogleAccount(account)
            goToMain()
        } catch (e: ApiException) {
            // Common when no real OAuth client is configured: fall back to demo.
            setLoading(false)
            Toast.makeText(this, "Usando modo DEMO", Toast.LENGTH_SHORT).show()
            auth.signInDemo()
            goToMain()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWelcomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        auth = AuthRepository(this)

        animateEntrance()

        binding.btnGoogle.setOnClickListener { startSignIn() }
    }

    private fun animateEntrance() {
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        binding.logo.startAnimation(fadeIn)
        binding.title.animate().alpha(1f).setStartDelay(150).setDuration(500).start()
        binding.subtitle.animate().alpha(0.85f).setStartDelay(300).setDuration(500).start()
        binding.btnGoogle.apply {
            alpha = 0f
            translationY = 60f
            animate().alpha(1f).translationY(0f).setStartDelay(450).setDuration(500).start()
        }
    }

    private fun startSignIn() {
        setLoading(true)
        val configured = !BuildConfig.GOOGLE_WEB_CLIENT_ID.startsWith("YOUR_")
        if (configured) {
            googleLauncher.launch(auth.googleSignInClient().signInIntent)
        } else {
            // DEMO mode: simulate a short sign-in then continue.
            lifecycleScope.launch {
                delay(900)
                auth.signInDemo()
                goToMain()
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        if (loading) {
            binding.progress.visible()
            binding.btnGoogle.text = ""
            binding.btnGoogle.isEnabled = false
        } else {
            binding.progress.gone()
            binding.btnGoogle.setText(R.string.sign_in_google)
            binding.btnGoogle.isEnabled = true
        }
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
