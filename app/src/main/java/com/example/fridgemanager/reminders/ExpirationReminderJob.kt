package com.example.fridgemanager.reminders

import android.app.job.JobParameters
import android.app.job.JobService
import com.example.fridgemanager.data.FirebaseAccountStore
import com.example.fridgemanager.data.FirebaseFoodStore
import com.google.firebase.FirebaseApp
import java.util.Calendar

class ExpirationReminderJob : JobService() {
    private var running: JobParameters? = null

    override fun onStartJob(params: JobParameters): Boolean {
        if (!ExpirationNotifications.isEnabled(this) || FirebaseApp.initializeApp(this) == null) return false
        val account = FirebaseAccountStore.session?.takeUnless { it.isAnonymous } ?: return false
        running = params
        FirebaseFoodStore.loadFoods().addOnCompleteListener { result ->
            if (running !== params) return@addOnCompleteListener
            running = null
            if (result.isSuccessful && FirebaseAccountStore.session == account) {
                ExpirationNotifications.show(this, account.uid, result.result, Calendar.getInstance())
            }
            // El trabajo periódico volverá a consultar cuando Android lo ejecute de nuevo.
            jobFinished(params, false)
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        if (running === params) running = null
        return false
    }
}
