package com.example.bootstrap.ml

import org.tensorflow.lite.Interpreter
import javax.inject.Inject
import kotlin.math.abs

class TensorFlowLiteAnalyzer @Inject constructor() {

    fun defaultMessage(): String = "Compose, Hilt, and ML are ready to go!"

    fun describeModel(latestMessage: String): String {
        val options = Interpreter.Options().apply {
            setNumThreads(1)
        }
        val tokenCount = latestMessage.split(" ").size
        val sampleScore = abs(latestMessage.hashCode() % 100) / 100f
        return "TF Lite ready • tokens=$tokenCount • confidence=${"%.2f".format(sampleScore)} • threads=${options.numThreads}"
    }
}
