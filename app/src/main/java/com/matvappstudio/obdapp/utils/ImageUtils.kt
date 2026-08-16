package com.matvappstudio.obdapp.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory


fun bitmapDescriptorFromVector(context: Context, @DrawableRes vectorResId: Int): BitmapDescriptor {
    val vectorDrawable = ContextCompat.getDrawable(context, vectorResId)
    vectorDrawable!!.setBounds(
        0,
        0,
        vectorDrawable.intrinsicWidth,
        vectorDrawable.intrinsicHeight
    )
    val bitmap = Bitmap.createBitmap(
        vectorDrawable.intrinsicWidth,
        vectorDrawable.intrinsicHeight,
        Bitmap.Config.ARGB_8888
    )
    val canvas = Canvas(bitmap)
    vectorDrawable.draw(canvas)
    return BitmapDescriptorFactory.fromBitmap(bitmap)
}

//fun ImageProxy.getByteArray(): ByteArray {
//    val buffer: ByteBuffer = this.planes[0].buffer
//    buffer.rewind()
//    val bytes = ByteArray(buffer.capacity())
//    buffer.get(bytes)
//    return bytes.clone()
//}

fun ByteArray.toBitmap(): Bitmap {
    return BitmapFactory.decodeByteArray(this, 0, this.size)
}

fun Bitmap.rotate(degree: Float): Bitmap {
    val matrix = Matrix()
    matrix.postRotate(degree)
    val scaledBitmap = Bitmap.createScaledBitmap(this, width, height, true)
    return Bitmap.createBitmap(
        scaledBitmap,
        0,
        0,
        scaledBitmap.width,
        scaledBitmap.height,
        matrix,
        true
    )
}

//@RequiresApi(Build.VERSION_CODES.Q)
//private fun getImageUriApi29(
//    context: Context, bitmap: Bitmap,
//    title: String = BuildConfig.APPLICATION_ID + ".image",
//    description: String? = null
//): Uri? {
//    val subFolder = ""
//    var relativeLocation = Environment.DIRECTORY_PICTURES
//    if (!TextUtils.isEmpty(subFolder)) {
//        relativeLocation += File.separator.toString() + subFolder
//    }
//    val contentValues = ContentValues()
//    contentValues.put(
//        MediaStore.MediaColumns.DISPLAY_NAME,
//        title + System.currentTimeMillis().toString()
//    )
//    contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "image/*")
//    contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, relativeLocation)
//    val resolver = context.contentResolver
//    var stream: OutputStream? = null
//    var uri: Uri? = null
//    return try {
//        val contentUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
//        uri = resolver.insert(contentUri, contentValues)
//        if (uri == null) {
//            throw IOException("Failed to create new MediaStore record.")
//        }
//        stream = resolver.openOutputStream(uri)
//        if (stream == null) {
//            throw IOException("Failed to get output stream.")
//        }
//        if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 95, stream)) {
//            throw IOException("Failed to save bitmap.")
//        }
//        uri
//    } catch (e: IOException) {
//        if (uri != null) {
//            // Don't leave an orphan entry in the MediaStore
//            resolver.delete(uri, null, null)
//        }
//        throw e
//    } finally {
//        stream?.close()
//    }
//}
//
//fun getImageUri(
//    context: Context,
//    image: Bitmap,
//    title: String = BuildConfig.APPLICATION_ID + ".image",
//    description: String? = null
//): Uri? {
//    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
//        getImageUriApi29(context, image, title, description)
//    else getImageUriBeforeApi29(context, image, title, description)
//}
//
//fun getImageUriBeforeApi29(
//    inContext: Context,
//    inImage: Bitmap,
//    title: String = BuildConfig.APPLICATION_ID + ".image",
//    description: String? = null
//): Uri {
//    val bytes = ByteArrayOutputStream()
//    inImage.compress(Bitmap.CompressFormat.JPEG, 100, bytes)
//    val path = MediaStore.Images.Media.insertImage(
//        inContext.contentResolver,
//        inImage,
//        title,
//        description
//    )
//    return Uri.parse(path)
//}
//
//fun ImageView.loadPictureForTrip(tripId: String) {
//    val client = OkHttpClient.Builder()
//    val application: Application = context.applicationContext as Application
//    client.addInterceptor(AuthInterceptor(PrefsRepo(application), client.build()))
//    val picasso = Picasso.Builder(context)
//        .downloader(OkHttp3Downloader(client.build()))
//        .build()
//
//    picasso.load(BuildConfig.API_ENDPOINT + "trips/common/$tripId/picture")
//        .placeholder(R.color.colorTxtInactive)
//        .into(this)
//}
