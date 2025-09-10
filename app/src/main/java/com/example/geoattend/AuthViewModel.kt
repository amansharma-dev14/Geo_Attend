package com.example.geoattend

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.Rect
import android.location.Location
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.geoattend.utils.FaceNetHelper
//import com.example.geoattend.utils.compareFaces
import com.google.android.gms.location.LocationServices
import io.github.jan.supabase.gotrue.gotrue
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.postgrest.query.FilterOperator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.net.HttpURLConnection
import java.net.URL
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel
import kotlin.math.sqrt
//-----------------------------------------------
// imports (add to top of file)

import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.tasks.await
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime


class AuthViewModel : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Unauthenticated)
    val authState: StateFlow<AuthState> = _authState

    init {
        checkAuthStatus()
    }

    fun checkAuthStatus() {
        viewModelScope.launch {
            val user = supabaseClient.gotrue.currentUserOrNull()
            _authState.value = if (user != null) AuthState.Authenticated else AuthState.Unauthenticated
        }
    }

    fun signUp(email: String, password: String) {
        viewModelScope.launch {
            try {
                supabaseClient.gotrue.signUpWith(Email) {
                    this.email = email
                    this.password = password
                }
                _authState.value = AuthState.Authenticated
                //fetchUserProfile()
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Signup failed")
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            try {
                //supabaseClient.gotrue.login(email = email, password = password)
                supabaseClient.gotrue.loginWith(Email) {
                    this.email = email
                    this.password = password
                }
                _authState.value = AuthState.Authenticated
                fetchUserProfile()
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Login failed")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            supabaseClient.gotrue.logout()
            _authState.value = AuthState.Unauthenticated
        }
    }

    suspend fun checkUserProfileExists(): Boolean {
        val userId = supabaseClient.gotrue.currentUserOrNull()?.id ?: return false
        Log.d("SupabaseDebug", "Current user ID: $userId")

        return try {
            val result = supabaseClient
                .postgrest["profile"]
                .select() {
                    eq("id", userId) // this is critical
                    filter("id", FilterOperator.EQ, userId)
                }
                .decodeList<UserProfile>()

            Log.d("SupabaseDebug", "Profile query result: $result")
            result.isNotEmpty()
        } catch (e: Exception) {
            Log.e("SupabaseDebug", "Error checking profile: ${e.localizedMessage}")
            false
        }
    }

    //Fetching user profile
    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile

    fun fetchUserProfile() {
        viewModelScope.launch {
            try {
                val userId = supabaseClient.gotrue.currentUserOrNull()?.id ?: return@launch

                val result = supabaseClient
                    .postgrest["profile"]
                    .select {
                        eq("id", userId)
                    }
                    .decodeSingle<UserProfile>()

                _userProfile.value = result
            } catch (e: Exception) {
                Log.e("Supabase", "Failed to fetch profile: ${e.localizedMessage}")
            }
        }
    }

    fun getPublicProfileImageUrl(fullName: String, id: String): String {
        val bucketName = "profile-images"
        val sanitizedFullName = fullName.replace(" ", "_")
        val fileName = "${id}_${sanitizedFullName}.jpg"
        return "https://uqtwrfxslsoyevqktkoq.supabase.co/storage/v1/object/public/$bucketName/$fileName"
    }


    @OptIn(ExperimentalCoroutinesApi::class)
    suspend fun getCurrentLocation(context: Context): Location? {
            return suspendCancellableCoroutine { cont ->
                val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
                if (ActivityCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    // TODO: Consider calling
                    //    ActivityCompat#requestPermissions
                    // here to request the missing permissions, and then overriding
                    //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                    //                                          int[] grantResults)
                    // to handle the case where the user grants the permission. See the documentation
                    // for ActivityCompat#requestPermissions for more details.
                    return@suspendCancellableCoroutine
                }
                fusedLocationClient.lastLocation
                    .addOnSuccessListener { location ->
                        cont.resume(location, null)
                    }
                    .addOnFailureListener { e ->
                        cont.resume(null, null)
                    }
            }
    }

    /*suspend fun matchFaceWithSupabase(capturedBitmap: Bitmap): Boolean {
        val userId = supabaseClient.gotrue.currentUserOrNull()?.id ?: return false
        val imageUrl = getProfileImageUrl(userId) ?: return false


        val storedBitmap = downloadImageFromUrl(imageUrl) ?: return false
        return compareFaces(capturedBitmap, storedBitmap)
    }

     */

    /*suspend fun matchFaceWithSupabase(capturedBitmap: Bitmap): Boolean {
        val user = supabaseClient.gotrue.currentUserOrNull() ?: return false
        val userId = user.id
        val fullName = getFullNameFromSupabase(userId) ?: return false

        val imageUrl = getPublicProfileImageUrl(fullName, userId)
        val storedBitmap = downloadImageFromUrl(imageUrl) ?: return false

        return compareFaces(capturedBitmap, storedBitmap)

    }

     */
    /*suspend fun matchFaceWithSupabase(context: Context, capturedBitmap: Bitmap): Boolean {
        val faceNet = FaceNetHelper(context)

        val user = supabaseClient.gotrue.currentUserOrNull() ?: return false
        val userId = user.id
        val fullName = getFullNameFromSupabase(userId) ?: return false

        val imageUrl = getPublicProfileImageUrl(fullName, userId)
        val storedBitmap = downloadImageFromUrl(imageUrl) ?: return false

        // Extract embeddings
        val capturedEmbedding = faceNet.getFaceEmbedding(capturedBitmap)
        val storedEmbedding = faceNet.getFaceEmbedding(storedBitmap)


        val distance = faceNet.compareEmbeddings(capturedEmbedding, storedEmbedding)
        Log.d("FaceMatch", "Distance: $distance")

        return distance  // Threshold (tune between 0.8 and 1.2)
    }*/

    /*suspend fun matchFaceWithSupabase(capturedBitmap: Bitmap): Boolean {
        val user = supabaseClient.gotrue.currentUserOrNull() ?: return false
        val userId = user.id
        val fullName = getFullNameFromSupabase(userId) ?: return false

        val imageUrl = getPublicProfileImageUrl(fullName, userId)
        val storedBitmap = downloadImageFromUrl(imageUrl) ?: return false

        // Detect face in captured bitmap
        val capturedFace = detectFace(capturedBitmap)
        val storedFace = detectFace(storedBitmap)

        if (capturedFace == null || storedFace == null) {
            return false // Face not detected in one of the images
        }

        // Basic comparison: check bounding box sizes and position similarity
        val box1 = capturedFace.boundingBox
        val box2 = storedFace.boundingBox

        val sizeSimilarity = abs(box1.width() - box2.width()) < 100 &&
                abs(box1.height() - box2.height()) < 100

        return sizeSimilarity
    }*/

    suspend fun matchFaceWithSupabase(context: Context, capturedBitmap: Bitmap): Boolean {
        val faceNet = FaceNetHelper(context)
        val user = supabaseClient.gotrue.currentUserOrNull() ?: return false
        val userId = user.id
        val fullName = getFullNameFromSupabase(userId) ?: return false

        val imageUrl = getPublicProfileImageUrl(fullName, userId)
        val storedBitmap = downloadImageFromUrl(imageUrl) ?: return false

        // Load FaceNet model
        val assetFileDescriptor = context.assets.openFd("facenet.tflite")
        val inputStream = FileInputStream(assetFileDescriptor.fileDescriptor)
        val modelBuffer = inputStream.channel.map(
            FileChannel.MapMode.READ_ONLY,
            assetFileDescriptor.startOffset,
            assetFileDescriptor.declaredLength
        )
        val interpreter = Interpreter(modelBuffer)

        // Extract embeddings
        val embCaptured = getFaceEmbedding(capturedBitmap, interpreter)
        val embStored = getFaceEmbedding(storedBitmap, interpreter)

        // Compare
        return isSamePerson(embCaptured, embStored, threshold = 1.0f)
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

    fun getFaceEmbedding(bitmap: Bitmap, interpreter: Interpreter): FloatArray {
        val inputBuffer = preprocessImage(bitmap)
        val embeddings = Array(1) { FloatArray(128) } // FaceNet output size is 128
        interpreter.run(inputBuffer, embeddings)
        return embeddings[0]
    }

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

    suspend fun getFullNameFromSupabase(userId: String): String? {
        return try {
            val result = supabaseClient
                .postgrest["profile"]
                .select {
                    eq("id", userId)
                }
                .decodeSingle<UserProfile>()

            result.fullName
        } catch (e: Exception) {
            Log.e("Supabase", "Failed to fetch full name: ${e.message}")
            null
        }
    }

    suspend fun downloadImageFromUrl(url: String): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.doInput = true
            connection.connect()
            val input = connection.inputStream
            BitmapFactory.decodeStream(input)
        } catch (e: Exception) {
            null
        }
    }
    fun cropFace(bitmap: Bitmap, boundingBox: Rect): Bitmap {
        return Bitmap.createBitmap(
            bitmap,
            boundingBox.left.coerceAtLeast(0),
            boundingBox.top.coerceAtLeast(0),
            boundingBox.width().coerceAtMost(bitmap.width - boundingBox.left),
            boundingBox.height().coerceAtMost(bitmap.height - boundingBox.top)
        )
    }


    /*suspend fun markAttendance(type: String, location: Location?) {
        val userId = supabaseClient.gotrue.currentUserOrNull()?.id ?: return
        val currentTime = Clock.System.now().toString()

        val lat = location?.latitude ?: 0.0
        val lng = location?.longitude ?: 0.0

        val insideOffice = isInsideGeofence(lat, lng)

        val attendanceData = mapOf(
            "user_id" to userId,
            "type" to type,
            "timestamp" to currentTime,
            "latitude" to lat,
            "longitude" to lng,
            "is_in_office" to insideOffice
        )

        supabaseClient.postgrest["attendance"].insert(attendanceData)
    }

     */

    suspend fun markAttendance(type: String, location: Location?) {
        val userId = supabaseClient.gotrue.currentUserOrNull()?.id ?: return
        val currentTime = Clock.System.now().toLocalDateTime(TimeZone.UTC).toString()


        val lat = location?.latitude ?: 0.0
        val lng = location?.longitude ?: 0.0
        val insideOffice = isInsideGeofence(lat, lng)
        val now = Clock.System.now()
        val currentDate = now.toLocalDateTime(TimeZone.UTC).date.toString()

        val attendanceRecord = AttendanceRecord(
            //user_id = userId,
            type = type,
            timestamp = currentTime,
            date = currentDate,
            latitude = lat,
            longitude = lng,
            is_in_office = insideOffice
        )

        try {
            supabaseClient
                .postgrest["attendance"]
                .insert(listOf(attendanceRecord))

            Log.d("Supabase", "✅ Attendance marked successfully")
        } catch (e: Exception) {
            Log.e("Supabase", "❌ Insert failed: ${e.message}", e)
        }
    }






    fun isInsideGeofence(lat: Double, lng: Double): Boolean {
        val officeLat = 28.6100
        val officeLng = 77.2300
        val radiusMeters = 100.0

        val result = FloatArray(1)
        Location.distanceBetween(lat, lng, officeLat, officeLng, result)

        return result[0] <= radiusMeters
    }

    //--------------------------------------------------



    // constants
    private val FACE_NET_INPUT_SIZE = 160
    private val EMBEDDING_SIZE = 128
    private val FACE_DISTANCE_THRESHOLD = 0.9f // experiment: 0.6-1.0

    // load interpreter (call once and reuse)
    private fun loadInterpreterFromAssets(context: Context, assetName: String = "facenet.tflite"): Interpreter {
        val afd = context.assets.openFd(assetName)
        val fis = FileInputStream(afd.fileDescriptor)
        val fc = fis.channel
        val buffer = fc.map(FileChannel.MapMode.READ_ONLY, afd.startOffset, afd.declaredLength)
        val options = Interpreter.Options().apply {
            // enable NNAPI or threads if needed:
            // setNumThreads(4)
        }
        return Interpreter(buffer, options)
    }

    /**
     * Detect first face bounding box using ML Kit (high-accuracy).
     * Returns bounding box Rect in image coordinates or null if no face.
     */
    private suspend fun detectFirstFaceBoundingBox(context: Context, bitmap: Bitmap): Rect? = withContext(Dispatchers.Default) {
        // high-accuracy options (you can tune)
        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .setMinFaceSize(0.1f)
            .enableTracking() // optional
            .build()

        val detector = FaceDetection.getClient(options)

        val image = InputImage.fromBitmap(bitmap, 0)
        try {
            val faces = detector.process(image).await()
            detector.close()
            if (faces.isNotEmpty()) {
                return@withContext faces.first().boundingBox
            }
        } catch (e: Exception) {
            Log.e("FaceDetect", "MLKit detect error: ${e.message}")
        }
        null
    }

    /**
     * Return a square-cropped face Bitmap from the given bounding box.
     * Adds padding so face is centered in square.
     */
    private fun cropToSquareFace(bitmap: Bitmap, box: Rect, paddingFactor: Float = 0.2f): Bitmap {
        val cx = box.left + box.width() / 2
        val cy = box.top + box.height() / 2
        // choose half side = max(width, height)/2 * (1 + paddingFactor)
        val halfSide = ((maxOf(box.width(), box.height()) / 2f) * (1f + paddingFactor)).toInt()

        val left = (cx - halfSide).coerceAtLeast(0)
        val top = (cy - halfSide).coerceAtLeast(0)
        val right = (cx + halfSide).coerceAtMost(bitmap.width)
        val bottom = (cy + halfSide).coerceAtMost(bitmap.height)

        val width = (right - left).coerceAtLeast(1)
        val height = (bottom - top).coerceAtLeast(1)

        val cropped = Bitmap.createBitmap(bitmap, left, top, width, height)

        // ensure square: if not square due to edge clipping, scale/crop center to square
        val side = minOf(cropped.width, cropped.height)
        val x = (cropped.width - side) / 2
        val y = (cropped.height - side) / 2
        return Bitmap.createBitmap(cropped, x, y, side, side)
    }

    /** Resize & normalize to ByteBuffer expected by FaceNet. */
    private fun bitmapToFaceNetInputByteBuffer(bitmap: Bitmap): ByteBuffer {
        val resized = Bitmap.createScaledBitmap(bitmap, FACE_NET_INPUT_SIZE, FACE_NET_INPUT_SIZE, true)
        val byteBuffer = ByteBuffer.allocateDirect(4 * FACE_NET_INPUT_SIZE * FACE_NET_INPUT_SIZE * 3)
        byteBuffer.order(ByteOrder.nativeOrder())

        val intValues = IntArray(FACE_NET_INPUT_SIZE * FACE_NET_INPUT_SIZE)
        resized.getPixels(intValues, 0, resized.width, 0, 0, resized.width, resized.height)
        var i = 0
        while (i < intValues.size) {
            val value = intValues[i++]
            // normalize to [-1, 1] as typical FaceNet: (pixel - 128)/128 or (pixel-127.5)/128
            val r = ((value shr 16 and 0xFF) - 127.5f) / 128f
            val g = ((value shr 8 and 0xFF) - 127.5f) / 128f
            val b = ((value and 0xFF) - 127.5f) / 128f
            byteBuffer.putFloat(r)
            byteBuffer.putFloat(g)
            byteBuffer.putFloat(b)
        }
        byteBuffer.rewind()
        return byteBuffer
    }

    /** Run the interpreter and return a float[128] embedding */
    private fun runFaceNet(interpreter: Interpreter, inputBuffer: ByteBuffer): FloatArray {
        val output = Array(1) { FloatArray(EMBEDDING_SIZE) }
        interpreter.run(inputBuffer, output)
        val embedding = output[0]
        // Optionally L2-normalize:
        val norm = kotlin.math.sqrt(embedding.fold(0.0) { acc, v -> acc + (v * v) }.toFloat())
        if (norm > 0f) {
            for (i in embedding.indices) embedding[i] = embedding[i] / norm
        }
        return embedding
    }

    /** Euclidean distance between two embeddings */
    private fun embeddingDistance(e1: FloatArray, e2: FloatArray): Float {
        var sum = 0f
        for (i in e1.indices) {
            val d = e1[i] - e2[i]
            sum += d * d
        }
        return sqrt(sum)
    }

    /**
     * MAIN: match captured face to stored image in Supabase.
     * - `capturedBitmap`: real-time photo from camera (ensure front camera orientation correct)
     * - returns true if same person (distance < FACE_DISTANCE_THRESHOLD)
     */
    suspend fun matchFaceWithSupabaseUsingFaceNet(context: Context, capturedBitmap: Bitmap): Boolean = withContext(Dispatchers.Default) {
        try {
            val flippedCapturedBitmap = Bitmap.createBitmap(
                capturedBitmap,
                0,
                0,
                capturedBitmap.width,
                capturedBitmap.height,
                Matrix().apply { preScale(-1f, 1f) },
                true
            )
            // 1) prepare captured face
            val capBox = detectFirstFaceBoundingBox(context, flippedCapturedBitmap)
                ?: run {
                    Log.d("FaceMatch", "No face detected in captured image")
                    return@withContext false
                }
            val croppedCaptured = cropToSquareFace(capturedBitmap, capBox)
            val inputCaptured = bitmapToFaceNetInputByteBuffer(croppedCaptured)

            // 2) download stored image (use your getPublicProfileImageUrl or existing function)
            val user = supabaseClient.gotrue.currentUserOrNull() ?: return@withContext false
            val userId = user.id
            val fullName = userProfile.value?.fullName ?: getFullNameFromSupabase(userId) ?: return@withContext false
            val storedUrl = getPublicProfileImageUrl(fullName, userId)

            val storedBitmap = downloadImageFromUrl(storedUrl) ?: run {
                Log.d("FaceMatch", "Failed to download stored image")
                return@withContext false
            }

            val storeBox = detectFirstFaceBoundingBox(context, storedBitmap)
                ?: run {
                    Log.d("FaceMatch", "No face detected in stored image")
                    return@withContext false
                }
            val croppedStored = cropToSquareFace(storedBitmap, storeBox)
            val inputStored = bitmapToFaceNetInputByteBuffer(croppedStored)

            // 3) load interpreter (reuse if you already loaded)
            val interpreter = loadInterpreterFromAssets(context)


            // 4) run model
            val embCaptured = runFaceNet(interpreter, inputCaptured)
            val embStored = runFaceNet(interpreter, inputStored)

            // 5) compare
            val distance = embeddingDistance(embCaptured, embStored)
            Log.d("FaceMatch", "Distance = $distance")
            return@withContext distance < FACE_DISTANCE_THRESHOLD

        } catch (e: Exception) {
            Log.e("FaceMatch", "Error during face match: ${e.message}")
            return@withContext false
        }
    }

}

sealed class AuthState {
    object Authenticated : AuthState()
    object Unauthenticated : AuthState()
    object Loading : AuthState()
    data class Error(val message: String) : AuthState()
}

