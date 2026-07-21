package com.traveloop.app

import android.app.Application
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class TraveloopApp : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            // Safe initialization of Firebase.
            // If google-services.json is missing, this will fail or do nothing, which we handle in DynamicAuthService
            FirebaseApp.initializeApp(this)
        } catch (e: Exception) {
            // Firebase setup failed or missing configuration file. Silent fallback.
        }
    }
}
