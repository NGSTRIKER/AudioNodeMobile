package com.audionode.mobile.core.util

import android.util.Log

object AppLogger {
    private const val TAG = "AudioNodeMobile"

    fun d(message: String) = Log.d(TAG, message)
    fun e(message: String, throwable: Throwable? = null) = Log.e(TAG, message, throwable)
    fun i(message: String) = Log.i(TAG, message)
}
