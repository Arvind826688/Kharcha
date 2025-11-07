package com.example.kharcha

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class for Kharcha expense tracker.
 * Initializes Hilt for dependency injection.
 */
@HiltAndroidApp
class KharchaApp : Application()
