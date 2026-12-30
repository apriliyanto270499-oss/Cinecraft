package com.example.util

import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.example.BuildConfig

private const val TAG = "AppCheckHelper"

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
        val debugToken = intent?.getStringExtra("FIREBASE_APPCHECK_DEBUG_TOKEN")
        if (!debugToken.isNullOrEmpty()) {
            val prefs = context.getSharedPreferences("com.google.firebase.appcheck.debug.pref", Context.MODE_PRIVATE)
            prefs.edit().putString("com.google.firebase.appcheck.debug.DEBUG_TOKEN_STAFF", debugToken).commit()
            Log.d(TAG, "Injected App Check debug token from intent.")
        }
        Firebase.appCheck.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
        Log.d(TAG, "App Check initialized successfully with Debug provider.")
    } catch (e: Exception) {
        Log.w(TAG, "App Check initialization skipped or failed safely: ${e.message}")
    }
}
