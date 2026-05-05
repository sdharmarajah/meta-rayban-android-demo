package com.meta.wearable.dat.externalsampleapps.cameraaccess.utils


object SessionStatusHelper {

    sealed class SessionStatus(val value: String) {
        object Created : SessionStatus("created")
        object Uploading : SessionStatus("uploading")
        object Uploaded : SessionStatus("uploaded")
        object Processing : SessionStatus("processing")
        object Ready : SessionStatus("ready")
        object Publishing : SessionStatus("publishing")
        object Published : SessionStatus("published")
        object Failed : SessionStatus("failed")
    }

    fun getStatusOrder(status: String): Int {
        return when (status) {
            "created" -> 0
            "uploading" -> 1
            "uploaded" -> 2
            "processing" -> 3
            "ready" -> 4
            "publishing" -> 5
            "published" -> 6
            "failed" -> 99
            else -> 100
        }
    }

    fun isTerminalStatus(status: String): Boolean {
        return status == "published" || status == "failed"
    }

    fun canRetry(status: String): Boolean {
        return status == "failed"
    }

    fun getProgressPercentage(status: String): Int {
        return when (status) {
            "created" -> 10
            "uploading" -> 25
            "uploaded" -> 40
            "processing" -> 60
            "ready" -> 80
            "publishing" -> 90
            "published" -> 100
            "failed" -> 100
            else -> 0
        }
    }
}