package com.kharcha.app.ml

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TFLiteModelInterface @Inject constructor() {
    // Placeholder for TensorFlow Lite model integration
    // This provides a clean interface for future ML model integration
    private var isModelLoaded = false

    fun loadModel(): Boolean {
        // TODO: Load TFLite model from assets
        // For now, return false to indicate baseline predictor should be used
        isModelLoaded = false
        return isModelLoaded
    }

    fun predict(features: FloatArray): Float {
        if (!isModelLoaded) {
            throw IllegalStateException("Model not loaded. Use BaselinePredictor instead.")
        }
        // TODO: Run inference with TFLite model
        return 0f
    }

    fun isAvailable(): Boolean = isModelLoaded
}