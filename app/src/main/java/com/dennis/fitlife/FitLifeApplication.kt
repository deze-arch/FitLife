package com.dennis.fitlife

import android.app.Application
import com.cloudinary.android.MediaManager

class FitLifeApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Cloudinary configuration
        // NOTE: Never include your API Secret in client-side mobile apps!
        // Provide your Cloudinary cloud name below.
        val config = HashMap<String, String>().apply {
            put("cloud_name", "fitlife_unsigned") // Replace with your actual Cloudinary cloud name
        }
        
        try {
            MediaManager.init(this, config)
        } catch (e: IllegalStateException) {
            // MediaManager already initialized
        }
    }
}
