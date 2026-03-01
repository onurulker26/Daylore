package com.onurulker.daylore

import android.app.Application
import coil.Coil
import coil.ImageLoader
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class DayloreApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Coil'a Wikipedia User-Agent ile özel OkHttp client ver
        val imageLoader = ImageLoader.Builder(this)
            .okHttpClient {
                OkHttpClient.Builder()
                    .addInterceptor { chain ->
                        chain.proceed(
                            chain.request().newBuilder()
                                .addHeader(
                                    "User-Agent",
                                    "DayloreApp/1.0 (https://github.com/daylore; daylore@example.com)"
                                )
                                .addHeader("Accept", "image/webp,image/png,image/jpeg,*/*")
                                .build()
                        )
                    }
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .build()
            }
            .crossfade(true)
            .respectCacheHeaders(false) // Wikipedia CDN cache header'larını yoksay
            .build()

        Coil.setImageLoader(imageLoader)
    }
}
