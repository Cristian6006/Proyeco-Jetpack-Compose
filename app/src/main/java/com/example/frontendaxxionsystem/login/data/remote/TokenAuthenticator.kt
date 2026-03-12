package com.example.frontendaxxionsystem.login.data.remote

import com.example.frontendaxxionsystem.data.local.SessionManager
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.request.url.encodedPath.contains("/api/auth/refresh")) {
            SessionManager.limpiarSesion()
            return null
        }

        val refreshCall = RetrofitClient.api.refreshTokenSync()
        val refreshResponse = refreshCall.execute()

        if (refreshResponse.isSuccessful && refreshResponse.body() != null) {
            val newToken = refreshResponse.body()!!.accessToken

            SessionManager.guardarToken(newToken)

            return response.request.newBuilder()
                .header("Authorization", "Bearer $newToken")
                .build()
        } else {
            SessionManager.limpiarSesion()
            return null
        }
    }
}