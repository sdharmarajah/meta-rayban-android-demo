package com.meta.wearable.dat.externalsampleapps.cameraaccess.utils

object Constants {
    const val MAX_IMAGE_SIZE_MB = 5
    const val IMAGE_QUALITY = 85
    const val MAX_IMAGE_WIDTH = 1920
    const val MAX_IMAGE_HEIGHT = 1920

    object ContentTypes {
        const val JPEG = "image/jpeg"
        const val PNG = "image/png"
        const val WEBP = "image/webp"

        val SUPPORTED_TYPES = listOf(JPEG, PNG, WEBP)
    }
}