package com.example.geoattend.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import android.util.Log
import kotlin.math.pow
import kotlin.math.sqrt

class FaceNetHelper(private val context: Context) {

    private val interpreter: Interpreter
    private val inputImageSize = 160  // FaceNet expects 160x160 images
    private val embeddingSize = 128

    init {
        interpreter = Interpreter(loadModelFile("facenet.tflite"))
    }

    private fun loadModelFile(fileName: String): MappedByteBuffer {
        val fileDescriptor = context.assets.openFd(fileName)
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, fileDescriptor.startOffset, fileDescriptor.declaredLength)
    }

    /*fun getFaceEmbedding(bitmap: Bitmap): FloatArray {
        val resizedBitmap = Bitmap.createScaledBitmap(bitmap, inputImageSize, inputImageSize, true)
        val inputBuffer = preprocessImage(resizedBitmap)
        val embedding = Array(1) { FloatArray(embeddingSize) }
        interpreter.run(inputBuffer, embedding)
        return embedding[0]
    }

    private fun preprocessImage(bitmap: Bitmap): ByteBuffer {
        val byteBuffer = ByteBuffer.allocateDirect(4 * inputImageSize * inputImageSize * 3)
        byteBuffer.order(ByteOrder.nativeOrder())
        val intValues = IntArray(inputImageSize * inputImageSize)
        bitmap.getPixels(intValues, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        var pixelIndex = 0
        for (y in 0 until inputImageSize) {
            for (x in 0 until inputImageSize) {
                val pixelValue = intValues[pixelIndex++]
                byteBuffer.putFloat(((pixelValue shr 16 and 0xFF) - 127.5f) / 128f)
                byteBuffer.putFloat(((pixelValue shr 8 and 0xFF) - 127.5f) / 128f)
                byteBuffer.putFloat(((pixelValue and 0xFF) - 127.5f) / 128f)
            }
        }
        return byteBuffer
    }

    fun compareEmbeddings(embedding1: FloatArray, embedding2: FloatArray, threshold: Float = 0.9f): Boolean {
        val distance = calculateEuclideanDistance(embedding1, embedding2)
        return distance < threshold
    }

    private fun calculateEuclideanDistance(vec1: FloatArray, vec2: FloatArray): Float {
        var sum = 0.0
        for (i in vec1.indices) {
            sum += (vec1[i] - vec2[i]).pow(2)
        }
        return sqrt(sum).toFloat()
    }

     */
    fun preprocessImage(bitmap: Bitmap): ByteBuffer {
        val inputSize = 160 // FaceNet standard
        val imageMean = 127.5f
        val imageStd = 127.5f

        val resized = Bitmap.createScaledBitmap(bitmap, inputSize, inputSize, true)
        val byteBuffer = ByteBuffer.allocateDirect(4 * inputSize * inputSize * 3)
        byteBuffer.order(ByteOrder.nativeOrder())

        val intValues = IntArray(inputSize * inputSize)
        resized.getPixels(intValues, 0, resized.width, 0, 0, resized.width, resized.height)

        var pixel = 0
        for (i in 0 until inputSize) {
            for (j in 0 until inputSize) {
                val value = intValues[pixel++]
                byteBuffer.putFloat(((value shr 16 and 0xFF) - imageMean) / imageStd)
                byteBuffer.putFloat(((value shr 8 and 0xFF) - imageMean) / imageStd)
                byteBuffer.putFloat(((value and 0xFF) - imageMean) / imageStd)
            }
        }
        return byteBuffer
    }

    fun getFaceEmbedding(bitmap: Bitmap, interpreter: Interpreter): FloatArray {
        val inputBuffer = preprocessImage(bitmap)
        val embeddings = Array(1) { FloatArray(128) } // FaceNet output size is 128
        interpreter.run(inputBuffer, embeddings)
        return embeddings[0]
    }

    fun calculateDistance(emb1: FloatArray, emb2: FloatArray): Float {
        var sum = 0f
        for (i in emb1.indices) {
            val diff = emb1[i] - emb2[i]
            sum += diff * diff
        }
        return sqrt(sum)
    }

    fun isSamePerson(emb1: FloatArray, emb2: FloatArray, threshold: Float = 1.0f): Boolean {
        val distance = calculateDistance(emb1, emb2)
        Log.d("FaceMatch", "Distance: $distance")
        return distance < threshold
    }



}
