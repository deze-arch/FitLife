package com.dennis.fitlife.utils

import android.net.Uri
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback

object CloudinaryHelper {

    /**
     * Generates an optimized Cloudinary delivery URL with auto format and auto quality.
     */
    fun getOptimizedUrl(publicIdOrUrl: String): String {
        if (publicIdOrUrl.startsWith("http")) {
            return publicIdOrUrl
        }
        return try {
            MediaManager.get().url().secure(true).generate(publicIdOrUrl)
        } catch (e: Exception) {
            publicIdOrUrl
        }
    }

    /**
     * Uploads an image to Cloudinary securely using an Unsigned Upload Preset.
     * Never exposes the Cloudinary API Secret in client-side code.
     */
    fun uploadImage(
        imageUri: Uri,
        uploadPreset: String = "fitlife_preset",
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            MediaManager.get().upload(imageUri)
                .unsigned(uploadPreset)
                .callback(object : UploadCallback {
                    override fun onStart(requestId: String) {}
                    override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {}
                    override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                        val secureUrl = resultData["secure_url"] as? String ?: ""
                        onSuccess(secureUrl)
                    }
                    override fun onError(requestId: String, error: ErrorInfo) {
                        onError(error.description)
                    }
                    override fun onReschedule(requestId: String, error: ErrorInfo) {}
                })
                .dispatch()
        } catch (e: Exception) {
            onError(e.localizedMessage ?: "Upload failed")
        }
    }
}
