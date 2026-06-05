package com.pasajero.app.data.repository

import android.content.Context
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.pasajero.app.data.SessionManager
import com.pasajero.app.data.model.UserAccount

/**
 * Handles Google Sign-In and session persistence.
 *
 * In DEMO mode (no real Web Client ID configured) [signInDemo] is used so the
 * flow works end-to-end without a Firebase / Google Cloud project. Real Google
 * Sign-In is fully wired and activates once a valid GOOGLE_WEB_CLIENT_ID is set.
 */
class AuthRepository(context: Context) {

    private val appContext = context.applicationContext
    private val session = SessionManager(appContext)

    fun googleSignInClient(): GoogleSignInClient {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestProfile()
            .build()
        return GoogleSignIn.getClient(appContext, gso)
    }

    fun handleGoogleAccount(account: GoogleSignInAccount): UserAccount {
        val user = UserAccount(
            id = account.id ?: account.email ?: "google_user",
            name = account.displayName ?: "Pasajero",
            email = account.email ?: "",
            photoUrl = account.photoUrl?.toString()
        )
        session.saveUser(user)
        return user
    }

    /** DEMO sign-in used when no real Google project is configured. */
    fun signInDemo(): UserAccount {
        val user = UserAccount(
            id = "demo_user",
            name = "Pasajero Demo",
            email = "demo@pasajero.app",
            photoUrl = null
        )
        session.saveUser(user)
        return user
    }

    fun isLoggedIn(): Boolean = session.isLoggedIn

    fun currentUser(): UserAccount? = session.currentUser()

    fun logout() {
        runCatching { googleSignInClient().signOut() }
        session.logout()
    }
}
