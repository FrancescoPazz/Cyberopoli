package com.unibo.cyberopoli.util

import android.util.Log
import kotlinx.coroutines.CoroutineExceptionHandler

/**
 * For coroutines started by ViewModels and repositories: a network error or a request the database
 * refuses is logged, and [onError] can put the screen back in a usable state, instead of the
 * exception reaching the main thread and closing the app.
 */
fun logErrors(
    tag: String,
    onError: (Throwable) -> Unit = {},
) = CoroutineExceptionHandler { _, error ->
    Log.e(tag, "Unhandled error", error)
    onError(error)
}
