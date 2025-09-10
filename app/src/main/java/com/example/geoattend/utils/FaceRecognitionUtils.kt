package com.example.geoattend.utils

import android.content.Context
import android.graphics.Bitmap
import android.hardware.camera2.params.Face
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.LifecycleCameraController
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer

@OptIn(ExperimentalCoroutinesApi::class)
suspend fun captureBitmapFromCamera(
    context: Context,
    controller: LifecycleCameraController
): Bitmap {
    val output = ImageCapture.OutputFileOptions.Builder(
        File(context.cacheDir, "temp.jpg")
    ).build()

    return suspendCancellableCoroutine { cont ->
        controller.takePicture(ContextCompat.getMainExecutor(context), object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                val bitmap = image.toBitmap()
                image.close()
                cont.resume(bitmap, null)
            }

            override fun onError(exception: ImageCaptureException) {
                cont.cancel(exception)
            }
        })
    }
}

/*fun compareFaces(bitmap1: Bitmap, bitmap2: Bitmap): Boolean {
    val resized1 = Bitmap.createScaledBitmap(bitmap1, 100, 100, true)
    val resized2 = Bitmap.createScaledBitmap(bitmap2, 100, 100, true)

    val buffer1 = ByteBuffer.allocate(resized1.byteCount)
    resized1.copyPixelsToBuffer(buffer1)

    val buffer2 = ByteBuffer.allocate(resized2.byteCount)
    resized2.copyPixelsToBuffer(buffer2)

    return buffer1.array().contentEquals(buffer2.array())
}*/

suspend fun detectFace(bitmap: Bitmap): com.google.mlkit.vision.face.Face? = withContext(Dispatchers.IO) {
    val image = InputImage.fromBitmap(bitmap, 0)
    val detectorOptions = FaceDetectorOptions.Builder()
        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
        .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
        .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
        .build()

    val detector = FaceDetection.getClient(detectorOptions)
    val faces = detector.process(image).await()
    return@withContext faces.firstOrNull() // Return the first detected face
}



