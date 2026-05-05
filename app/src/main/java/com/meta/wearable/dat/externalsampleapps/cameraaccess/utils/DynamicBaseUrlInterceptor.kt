package com.meta.wearable.dat.externalsampleapps.cameraaccess.utils

import android.util.Log
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.datastore.SettingsDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Interceptor
import okhttp3.Response

class DynamicBaseUrlInterceptor(
    private val settingsDataStore: SettingsDataStore
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        val skip = originalRequest.header("X-Skip-Dynamic-BaseUrl") == "true"


        if (skip) {
            val requestBuilder = originalRequest.newBuilder()
                .removeHeader("X-Use-Dynamic-BaseUrl")
            return chain.proceed(requestBuilder.build())
        }


        val baseUrl = runBlocking {
            settingsDataStore.backendBaseUrlFlow.first()
        }

        val newUrl = originalRequest.url.newBuilder()
            .scheme(baseUrl.toHttpUrl().scheme)
            .host(baseUrl.toHttpUrl().host)
            .port(baseUrl.toHttpUrl().port)
            .build()

        val newRequest = originalRequest.newBuilder()
            .url(newUrl)
            .build()

        return chain.proceed(newRequest)
    }
}