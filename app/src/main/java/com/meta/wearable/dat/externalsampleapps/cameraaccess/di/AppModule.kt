package com.meta.wearable.dat.externalsampleapps.cameraaccess.di


import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.chuckerteam.chucker.api.ChuckerInterceptor
import com.meta.wearable.dat.externalsampleapps.cameraaccess.RayBanApplication
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.datastore.SettingsDataStore
import com.meta.wearable.dat.externalsampleapps.cameraaccess.utils.ImageCompressor
import dagger.hilt.android.qualifiers.ApplicationContext
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.api.ApiService
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.database.RayBanDatabase
import com.meta.wearable.dat.externalsampleapps.cameraaccess.utils.DynamicBaseUrlInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideApplicationContext(@ApplicationContext context: Context): Context = context

    @Provides
    @Singleton
    fun provideSettingsDataStore(@ApplicationContext context: Context): SettingsDataStore {
        return SettingsDataStore(context)
    }

    @Provides
    @Singleton
    fun provideImageCompressor(@ApplicationContext context: Context): ImageCompressor {
        return ImageCompressor(context.contentResolver)
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        @ApplicationContext context: Context,
        settingsDataStore: SettingsDataStore
    ): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(DynamicBaseUrlInterceptor(settingsDataStore))
            .addInterceptor(ChuckerInterceptor(context))
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
    ): Retrofit {
        // Get base URL from settings (with fallback)

        return Retrofit.Builder()
            .baseUrl("https://sample.com/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }

    @Provides
    @Singleton
    fun providePreferencesDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return context.dataStore
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): RayBanDatabase {
        return RayBanDatabase.getDatabase(context)
    }

    @Provides
    @Singleton
    fun provideSessionDao(database: RayBanDatabase) = database.sessionDao()

    @Provides
    @Singleton
    fun provideUploadEventDao(database: RayBanDatabase) = database.uploadEventDao()

}