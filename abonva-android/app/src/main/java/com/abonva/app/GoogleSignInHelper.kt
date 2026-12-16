package com.abonva.app

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException

object GoogleSignInHelper {
    class GoogleSignInException(message: String, cause: Throwable? = null) : Exception(message, cause)

    suspend fun requestIdToken(context: Context): String {
        val webClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID
        if (webClientId.isBlank()) {
            throw GoogleSignInException(
                "Falta abonva.google.web.client.id en local.properties (Client ID tipo Web de Google Cloud).",
            )
        }

        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(webClientId)
            .setAutoSelectEnabled(false)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val manager = CredentialManager.create(context)
        try {
            val result = manager.getCredential(context, request)
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val google = GoogleIdTokenCredential.createFrom(credential.data)
                return google.idToken
            }
            throw GoogleSignInException("Credencial de Google no reconocida")
        } catch (e: GetCredentialCancellationException) {
            throw GoogleSignInException("Inicio con Google cancelado", e)
        } catch (e: NoCredentialException) {
            throw GoogleSignInException(
                "No hay cuenta Google disponible en el dispositivo / emulador.",
                e,
            )
        } catch (e: GoogleIdTokenParsingException) {
            throw GoogleSignInException("No se pudo leer el token de Google", e)
        }
    }
}
