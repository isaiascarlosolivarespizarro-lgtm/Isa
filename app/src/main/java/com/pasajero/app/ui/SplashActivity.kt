package com.pasajero.app.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pasajero.app.data.repository.AuthRepository
import com.pasajero.app.ui.auth.WelcomeActivity
import com.pasajero.app.ui.main.MainActivity

/** Routes the user to Main (if a session exists) or the Welcome screen. */
@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val auth = AuthRepository(this)
        val next = if (auth.isLoggedIn()) {
            MainActivity::class.java
        } else {
            WelcomeActivity::class.java
        }
        startActivity(Intent(this, next))
        finish()
    }
}
