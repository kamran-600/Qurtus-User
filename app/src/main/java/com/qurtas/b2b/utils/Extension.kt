package com.qurtas.b2b.utils

import android.annotation.SuppressLint
import android.app.Activity
import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.ContentResolver
import android.content.Context
import android.content.Context.RECEIVER_NOT_EXPORTED
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Looper
import android.provider.OpenableColumns
import android.provider.Settings
import android.text.InputFilter
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.util.Log
import android.util.Patterns
import android.view.View
import android.view.WindowManager
import android.webkit.MimeTypeMap
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat.getString
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.qurtas.b2b.R
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.util.Locale

//fun Context.downloadPdf(pdfUrl: String,fileName:String) {
//    val request = DownloadManager.Request(Uri.parse(pdfUrl)).apply {
//        setTitle("Qurtas File Downloading....")
//        setDescription("Downloading....")
//        setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
//        setDestinationInExternalPublicDir(
//            Environment.DIRECTORY_DOWNLOADS,
//            "Qurtas $fileName${System.currentTimeMillis()}.pdf"
//        )
//    }
//
//    val downloadManager = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
//    downloadManager.enqueue(request)
//
//    val downloadReceiver = object : BroadcastReceiver() {
//        override fun onReceive(context: Context?, intent: Intent?) {
//            val action = intent?.action
//            if (DownloadManager.ACTION_DOWNLOAD_COMPLETE == action) {
//                Toast.makeText(context, "Download Successful!", Toast.LENGTH_SHORT).show()
//            }
//        }
//    }
//
//    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//        registerReceiver(
//            downloadReceiver,
//            IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
//            RECEIVER_NOT_EXPORTED
//        )
//    }
//}


fun Context.downloadPdf(pdfUrl: String, fileName: String, progressBar: ProgressBar) {
    val request = DownloadManager.Request(Uri.parse(pdfUrl)).apply {
        setTitle("Qurtas $fileName")
        setDescription("Downloading PDF file")
        setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        setDestinationInExternalPublicDir(
            Environment.DIRECTORY_DOWNLOADS,
            "Qurtas_Wallet_transaction${System.currentTimeMillis()}.pdf"
        )
    }

    val downloadManager = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
    val downloadId = downloadManager.enqueue(request)

    progressBar.isVisible = true

    val downloadReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val action = intent?.action
            if (DownloadManager.ACTION_DOWNLOAD_COMPLETE == action) {
                val query = DownloadManager.Query()
                query.setFilterById(downloadId)
                val cursor = downloadManager.query(query)
                if (cursor.moveToFirst()) {
                    val status =
                        cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                    if (status == DownloadManager.STATUS_SUCCESSFUL) {
                        Toast.makeText(context, "Download Successful!", Toast.LENGTH_SHORT).show()
                    }
                }
                cursor.close()
                progressBar.isVisible = false
            }
        }
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        registerReceiver(
            downloadReceiver,
            IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
            RECEIVER_NOT_EXPORTED
        )
    }
}


fun Context.isDeveloperModeEnabled(): Boolean {
    return try {
        Settings.Global.getInt(
            this.contentResolver,
            Settings.Global.DEVELOPMENT_SETTINGS_ENABLED
        ) == 1
    } catch (e: Settings.SettingNotFoundException) {
        false
    }
}

fun Context.openDeveloperSettings() {
    val intent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    startActivity(intent)
}

@SuppressLint("MissingPermission")
fun Context.getLatLong(callback: (Double?, Double?) -> Unit) {
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
    val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000).build()
    val locationCallback = object : LocationCallback() {
        override fun onLocationResult(locationResult: LocationResult) {
            val location: Location? = locationResult.lastLocation
            if (location != null) {
                callback(location.latitude, location.longitude)
                fusedLocationClient.removeLocationUpdates(this) // Stop updates after getting location
            } else {
                callback(null, null)
            }
        }
    }

    fusedLocationClient.requestLocationUpdates(
        locationRequest, locationCallback, Looper.getMainLooper()
    )
}


fun Context.isGpsEnabled(): Boolean {
    val locationManager = this.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
}


inline fun <reified T> AppCompatActivity.getParcelableExtra(name: String): T? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        this.intent?.getParcelableExtra(name, T::class.java)
    } else {
        this.intent?.getParcelableExtra(name) as? T
    }
}


fun Fragment.showToast(message: String) {
    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
}


fun String.isValidEmail(): Boolean =
    this.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(this).matches()


fun Fragment.replaceFragment(fragment: Fragment) {
    requireActivity().supportFragmentManager.beginTransaction()
        .replace(R.id.fragment_container, fragment).addToBackStack(null).commit()
}

fun AppCompatActivity.replaceFragment(fragment: Fragment) {
    supportFragmentManager.beginTransaction().replace(R.id.fragment_container, fragment)
        .addToBackStack(null).commit()
}

fun AppCompatActivity.moveActivity(activity: AppCompatActivity) {
    startActivity(Intent(this, activity::class.java))
}


fun AppCompatActivity.enableTranslateActivityAnimation() {

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        overrideActivityTransition(
            Activity.OVERRIDE_TRANSITION_OPEN,
            R.anim.activity_slide_in, // Activity A
            R.anim.activity_slide_out
        )  // Activity B
    } else overridePendingTransition(
        R.anim.activity_slide_in,
        R.anim.activity_slide_out
    )

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        overrideActivityTransition(
            Activity.OVERRIDE_TRANSITION_CLOSE,
            R.anim.activity_slide_in_reverse,  // Activity A
            R.anim.activity_slide_out_reverse  // Activity B
        )
    } else {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                finish()
                overridePendingTransition(
                    R.anim.activity_slide_in_reverse,
                    R.anim.activity_slide_out_reverse
                )
            }

        })
    }

}


fun AppCompatActivity.drawerAnimation() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        overrideActivityTransition(
            Activity.OVERRIDE_TRANSITION_OPEN,
            R.anim.activity_slide_in_reverse, // Activity A
            R.anim.activity_slide_out_reverse
        )  // Activity B
    } else overridePendingTransition(
        R.anim.activity_slide_in_reverse,
        R.anim.activity_slide_out_reverse
    )

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        overrideActivityTransition(
            Activity.OVERRIDE_TRANSITION_CLOSE,
            R.anim.activity_slide_in,  // Activity A
            R.anim.activity_slide_out  // Activity B
        )
    } else {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                finish()
                overridePendingTransition(R.anim.activity_slide_in, R.anim.activity_slide_out)
            }

        })
    }
}


fun Fragment.moveActivity(activity: AppCompatActivity) {
    startActivity(Intent(requireContext(), activity::class.java))
}


fun Double?.formatTwoDigits(): Double {
    return when {
        this == null -> {
            0.0
        }

        this % 1.0 == 0.0

        -> {
            // No decimal point needed
            String.format(Locale.getDefault(), "%.0f", this).toDouble()
        }

        this * 10 % 1.0 == 0.0 -> {
            // One decimal point (e.g., 2.5 -> "2.5")
            String.format(Locale.getDefault(), "%.1f", this).toDouble()
        }

        else -> {
            // Two decimal points (e.g., 2.53 -> "2.53")
            String.format(Locale.getDefault(), "%.2f", this).toDouble()
        }
    }
}

fun Context.showToast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}


fun log(message: String) {
    Log.d("TAG", "Your msg: $message")
}


fun EditText.onSearch(action: (String) -> Unit) {

    this.addTextChangedListener(afterTextChanged = {
        if (it.isNullOrEmpty()) {
            action("")
        }
    })
    this.setOnEditorActionListener { _, _, _ ->

        val query = this.text.toString().trim()
        action(query)
        true
    }
}


fun hasPermissionInManifest(context: Context, permissionName: String): Boolean {
    val packageName = context.packageName
    try {
        val packageInfo =
            context.packageManager.getPackageInfo(packageName, PackageManager.GET_PERMISSIONS)
        val declaredPermissions = packageInfo.requestedPermissions
        if (!declaredPermissions.isNullOrEmpty()) {
            return declaredPermissions.contains(permissionName)
        }
    } catch (e: PackageManager.NameNotFoundException) {
        return false
    }
    return false
}


fun getFileSize(context: Context, uri: Uri): Long {
    var fileSize: Long = -1
    context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)
        ?.use { cursor ->
            if (cursor.moveToFirst()) {
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (sizeIndex != -1) {
                    fileSize = cursor.getLong(sizeIndex)
                }
            }
        }
    Log.d("TAG", "file size $fileSize")
    return fileSize
}


suspend fun getFileMultiPart(
    context: Context,
    contentResolver: ContentResolver,
    fileUri: Uri,
    key: String,
): MultipartBody.Part? {

    val file = createLocalFileFromUri(context, contentResolver, fileUri) ?: return null

    val fileType = contentResolver.getType(fileUri)

    val fileRequestBody = file.asRequestBody(fileType?.toMediaTypeOrNull())
    val filePart = MultipartBody.Part.createFormData(
        key, file.name, fileRequestBody
    )
    return filePart
}

suspend fun createLocalFileFromUri(
    context: Context, contentResolver: ContentResolver, fileUri: Uri
): File? {

    val mimeType = contentResolver.getType(fileUri)
    val fileTypeExtension = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)
    Log.d("TAG---", fileTypeExtension.toString())


    val file = File(
        context.getExternalFilesDir(null),
        "${getString(context, R.string.app_name)} ${System.currentTimeMillis()}.$fileTypeExtension"
    )


    try {

        val fileSize = getFileSize(context, fileUri)

        if (fileSize < 1024 * 1024L) {
            // Open an InputStream for the selected/captured file Uri
            contentResolver.openInputStream(fileUri).use { inputStream ->
                file.outputStream().use {
                    inputStream?.copyTo(it)
                }
            }

        } else {
            val imageCompressor = ImageCompressor(context)

            val compressedBytes = imageCompressor.compressImage(fileUri, 1024 * 1024L)
            compressedBytes?.let { bytesArray ->
                file.outputStream().use {
                    it.write(bytesArray)
                }
            }

            Log.d("TAG", "updated fileSize : ${file.length()}")

        }

    } catch (e: Exception) {
        e.printStackTrace()
        return null
    }

    return file
}


fun Context.openAppInfo() {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
    val uri = Uri.fromParts("package", this.packageName, null)
    intent.data = uri
    this.startActivity(intent)
}

fun Context.isPermissionGranted(permission: String): Boolean {
    return checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
}

fun AppCompatActivity.addFragment(fragment: Fragment) {
    val fragmentManager: FragmentManager = supportFragmentManager
    val transaction: FragmentTransaction = fragmentManager.beginTransaction()
    transaction.add(R.id.fragment_container, fragment)
    transaction.addToBackStack(null)
    transaction.commit()
}

fun Fragment.addFragment(fragment: Fragment) {
    val fragmentManager: FragmentManager = requireActivity().supportFragmentManager
    val transaction: FragmentTransaction = fragmentManager.beginTransaction()
    transaction.add(R.id.fragment_container, fragment)
    transaction.addToBackStack(null)
    transaction.commit()
}

fun Fragment.moveToPreviousPage(fragment: Fragment) {
    requireActivity().onBackPressedDispatcher.addCallback(
        viewLifecycleOwner,
        object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                requireActivity().supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, fragment).commit()
            }
        })
}

fun Context.viewPagerTransformation(page: View, position: Float) {
    if (position < -1) {
        page.alpha = 0f
    } else if (position <= 0) {
        page.alpha = 1f
        page.translationX = 0f
        page.scaleX = 1f
        page.scaleY = 1f
    } else if (position <= 1) {
        page.alpha = 1 - position
        page.translationX = page.width * -position
        page.scaleX = 1 - 0.25f * position
        page.scaleY = 1 - 0.25f * position
    } else {
        page.alpha = 0f
    }
}

fun AppCompatActivity.statusBarTransparent() {
    window.apply {
        statusBarColor = Color.TRANSPARENT
        clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
        addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
    }
}

fun AppCompatActivity.statusBarTransparentBlack() {
    window.apply {
        statusBarColor = Color.TRANSPARENT
        clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
        addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
    }
}


val nameInputFilter = InputFilter { source, start, _, dest, dStart, dEnd ->
    // Check if the current text (dest) is empty and the new input starts with a space
    if (dest.isEmpty() && source.startsWith(" ")) {
        // Reject the input (don't allow space at the start)
        return@InputFilter ""
    }

    if (dest.isNotEmpty() && dEnd > 0 && dest[dEnd - 1] == ' ' && source?.startsWith(" ") == true) {
        //reject double space in between
        return@InputFilter ""
    }

    if (dest.isNotEmpty() && start == dStart && source.startsWith(" ")) {
        // Reject the input (don't allow space at the start)
        return@InputFilter ""
    }

    // Allow only alphabetic characters (both uppercase and lowercase) and space
    val allowedChars = Regex("^[a-zA-Z ]+$")

    if (allowedChars.matches(source)) {
        // Valid character
        return@InputFilter null
    }

    // Reject invalid input
    ""
}

val spaceInputFilter = InputFilter { source, _, _, _, _, _ ->

    if (source != " ") {
        // Valid character
        return@InputFilter null
    }

    // Reject invalid input
    " "
}

val emailInputFilter = InputFilter { source, _, _, dest, _, _ ->

    // Allow only alphabetic characters (both uppercase and lowercase), number, @, ., _, -
    // Allowed characters for an email address
    val allowedChars = Regex("^[a-zA-Z0-9@._-]+$")

    if (allowedChars.matches(source)) {
        // Valid character
        return@InputFilter null
    }

    // Reject invalid input
    ""
}

fun TextView.setSpannableText(text: String, target: String) {
    val spannable = SpannableString(text)
    text.indexOf(target).takeIf { it != -1 }?.let {
        spannable.setSpan(StyleSpan(Typeface.BOLD), it, it + target.length, 0)
        spannable.setSpan(
            ForegroundColorSpan(android.graphics.Color.BLACK),
            it,
            it + target.length,
            0
        )
    }
    this.text = spannable
}