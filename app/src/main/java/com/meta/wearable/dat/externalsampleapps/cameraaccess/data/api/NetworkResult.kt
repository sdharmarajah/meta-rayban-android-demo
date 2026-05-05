package com.meta.wearable.dat.externalsampleapps.cameraaccess.data.api


sealed class NetworkResult<T>(
    val data: T? = null,
    val message: String? = null,
    val errorCode: String? = null
) {
    class Success<T>(data: T) : NetworkResult<T>(data = data)
    class Error<T>(message: String, errorCode: String? = null) : NetworkResult<T>(message = message, errorCode = errorCode)
    class Loading<T> : NetworkResult<T>()
    class Exception<T>(val throwable: Throwable) : NetworkResult<T>(message = throwable.message)
}