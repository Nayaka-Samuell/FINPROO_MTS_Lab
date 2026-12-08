package com.karflex.app.core.network

import android.content.Context
import android.graphics.Bitmap
import android.util.LruCache
import com.android.volley.RequestQueue
import com.android.volley.toolbox.ImageLoader
import com.android.volley.toolbox.Volley

/** One RequestQueue and one ImageLoader for the whole app (ADR-004). */
object VolleyProvider {
    @Volatile
    private var queue: RequestQueue? = null

    @Volatile
    private var imageLoader: ImageLoader? = null

    fun requestQueue(context: Context): RequestQueue =
        queue ?: synchronized(this) {
            queue ?: Volley.newRequestQueue(context.applicationContext).also { queue = it }
        }

    fun imageLoader(context: Context): ImageLoader =
        imageLoader ?: synchronized(this) {
            imageLoader ?: ImageLoader(requestQueue(context), BitmapMemoryCache()).also { imageLoader = it }
        }

    /** In-memory bitmap cache sized to 1/8 of the app's heap; Volley also keeps an HTTP disk cache. */
    private class BitmapMemoryCache :
        LruCache<String, Bitmap>((Runtime.getRuntime().maxMemory() / 1024 / 8).toInt()),
        ImageLoader.ImageCache {
        override fun sizeOf(
            key: String,
            value: Bitmap,
        ): Int = value.byteCount / 1024

        override fun getBitmap(url: String): Bitmap? = get(url)

        override fun putBitmap(
            url: String,
            bitmap: Bitmap,
        ) {
            put(url, bitmap)
        }
    }
}
