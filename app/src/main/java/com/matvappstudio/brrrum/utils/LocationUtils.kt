package com.matvappstudio.brrrum.utils

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.location.Location
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.karumi.dexter.Dexter
import com.karumi.dexter.MultiplePermissionsReport
import com.karumi.dexter.PermissionToken
import com.karumi.dexter.listener.PermissionRequest
import com.karumi.dexter.listener.multi.MultiplePermissionsListener
import timber.log.Timber
import java.util.Locale
import kotlin.math.abs

fun Context.getLastUserLocation(onSuccess: (Location?) -> Unit) {
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

    Dexter.withContext(this)
        .withPermissions(
            android.Manifest.permission.ACCESS_FINE_LOCATION,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ).withListener(object : MultiplePermissionsListener {
            @SuppressLint("MissingPermission")
            override fun onPermissionsChecked(p0: MultiplePermissionsReport) {
                if (p0.areAllPermissionsGranted()) {
                    val mLocationRequest = LocationRequest.create()
                    mLocationRequest.interval = 60000
                    mLocationRequest.fastestInterval = 5000
                    mLocationRequest.priority = LocationRequest.PRIORITY_HIGH_ACCURACY

                    fusedLocationClient.lastLocation
                        .addOnSuccessListener { location ->
                            onSuccess(location)
                        }
                }
            }

            override fun onPermissionRationaleShouldBeShown(
                p0: MutableList<PermissionRequest>?,
                p1: PermissionToken?
            ) {

            }

        })

//    com.nabinbhandari.android.permissions.Permissions.check(
//        this,
//        arrayOf(
//            android.Manifest.permission.ACCESS_FINE_LOCATION,
//            android.Manifest.permission.ACCESS_COARSE_LOCATION
//        ),
//        null,
//        null,
//        object : PermissionHandler() {
//            @SuppressLint("MissingPermission")
//            override fun onGranted() {
//                val mLocationRequest = LocationRequest.create()
//                mLocationRequest.interval = 60000
//                mLocationRequest.fastestInterval = 5000
//                mLocationRequest.priority = LocationRequest.PRIORITY_HIGH_ACCURACY
//
//                fusedLocationClient.lastLocation
//                    .addOnSuccessListener { location ->
//                        onSuccess(location)
//                    }
//            }
//
//        })

}

fun Context.requestLocationUpdates(listener: (location: Location?) -> Unit = {}) {
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

    val locationCallback = object : LocationCallback() {
        override fun onLocationResult(locationResult: LocationResult) {
            listener(locationResult.lastLocation)
        }
    }

    Dexter.withContext(this)
        .withPermissions(
            android.Manifest.permission.ACCESS_FINE_LOCATION,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ).withListener(object : MultiplePermissionsListener {
            @SuppressLint("MissingPermission")
            override fun onPermissionsChecked(p0: MultiplePermissionsReport) {
                if (p0.areAllPermissionsGranted()) {
                    val mLocationRequest = LocationRequest.create()
                    mLocationRequest.interval = 60000
                    mLocationRequest.fastestInterval = 5000
                    mLocationRequest.priority = LocationRequest.PRIORITY_HIGH_ACCURACY

                    fusedLocationClient.requestLocationUpdates(
                        mLocationRequest,
                        locationCallback,
                        null
                    )
                    val task = fusedLocationClient.lastLocation
                    task.addOnSuccessListener { location ->
                        listener(location)
                    }
                }
            }

            override fun onPermissionRationaleShouldBeShown(
                p0: MutableList<PermissionRequest>?,
                p1: PermissionToken?
            ) {

            }

        })

//    Permissions.check(
//        this,
//        arrayOf(
//            android.Manifest.permission.ACCESS_FINE_LOCATION,
//            android.Manifest.permission.ACCESS_COARSE_LOCATION
//        ),
//        null,
//        null,
//        object : PermissionHandler() {
//            @SuppressLint("MissingPermission")
//            override fun onGranted() {
//
//            }
//
//        })
}


//

fun Location.geocode(context: Context): String? {
    val geocoder = Geocoder(context, Locale.getDefault())
    return try {
        val addresses = geocoder.getFromLocation(latitude, longitude, 1)
        addresses?.first()?.getStreet()
    } catch (e: Exception) {
        Timber.e(e)
        null
    }
}

fun String.reverseGeocode(context: Context): Address? {
    val geocoder = Geocoder(context, Locale.getDefault())
    val result = geocoder.getFromLocationName(this, 1)
    return if (result?.isEmpty() == true)
        null
    else result?.get(0)
}

fun Address.getAddressName() =
    this.getAddressLine(0) ?: String.format("%s, %s, %s", getStreet(), countryCode, postalCode)

fun Address.getStreet() =
    if (this.thoroughfare != this.featureName)
        String.format("%s %s", this.thoroughfare, this.featureName).replace("null", "")
    else
        String.format("%s", this.thoroughfare).replace("null", "")

fun Location.toLatLng() =
    LatLng(this.latitude, this.longitude)

fun LatLng.toLocation(provider: String) =
    Location(provider).apply {
        latitude = this@toLocation.latitude
        longitude = this@toLocation.longitude
    }

const val ASSUMED_INIT_LAT_LNG_DIFF = 1.0
private const val ACCURACY = 0.01f

fun LatLng.boundsWithLatLngDistance(
    distanceInKm: Float
) = this.boundsWithLatLngDistance(distanceInKm * 1000, distanceInKm * 1000)

fun LatLng.boundsWithLatLngDistance(
    mLatDistanceInMeters: Float,
    mLngDistanceInMeters: Float
): LatLngBounds {
    var latDistanceInMeters = mLatDistanceInMeters
    var lngDistanceInMeters = mLngDistanceInMeters
    latDistanceInMeters /= 2f
    lngDistanceInMeters /= 2f
    val builder = LatLngBounds.builder()
    val distance = FloatArray(1)
    run {
        var foundMax = false
        var foundMinLngDiff = 0.0
        var assumedLngDiff: Double = ASSUMED_INIT_LAT_LNG_DIFF
        do {
            Location.distanceBetween(
                this.latitude,
                this.longitude,
                this.latitude,
                this.longitude + assumedLngDiff,
                distance
            )
            val distanceDiff = distance[0] - lngDistanceInMeters
            if (distanceDiff < 0) {
                if (!foundMax) {
                    foundMinLngDiff = assumedLngDiff
                    assumedLngDiff *= 2.0
                } else {
                    val tmp = assumedLngDiff
                    assumedLngDiff += (assumedLngDiff - foundMinLngDiff) / 2
                    foundMinLngDiff = tmp
                }
            } else {
                assumedLngDiff -= (assumedLngDiff - foundMinLngDiff) / 2
                foundMax = true
            }
        } while (abs(distance[0] - lngDistanceInMeters) > lngDistanceInMeters * ACCURACY)
        val east = LatLng(this.latitude, this.longitude + assumedLngDiff)
        builder.include(east)
        val west = LatLng(this.latitude, this.longitude - assumedLngDiff)
        builder.include(west)
    }
    run {
        var foundMax = false
        var foundMinLatDiff = 0.0
        var assumedLatDiffNorth: Double = ASSUMED_INIT_LAT_LNG_DIFF
        do {
            Location.distanceBetween(
                this.latitude,
                this.longitude,
                this.latitude + assumedLatDiffNorth,
                this.longitude,
                distance
            )
            val distanceDiff = distance[0] - latDistanceInMeters
            if (distanceDiff < 0) {
                if (!foundMax) {
                    foundMinLatDiff = assumedLatDiffNorth
                    assumedLatDiffNorth *= 2.0
                } else {
                    val tmp = assumedLatDiffNorth
                    assumedLatDiffNorth += (assumedLatDiffNorth - foundMinLatDiff) / 2
                    foundMinLatDiff = tmp
                }
            } else {
                assumedLatDiffNorth -= (assumedLatDiffNorth - foundMinLatDiff) / 2
                foundMax = true
            }
        } while (abs(distance[0] - latDistanceInMeters) > latDistanceInMeters * ACCURACY)
        val north = LatLng(this.latitude + assumedLatDiffNorth, this.longitude)
        builder.include(north)
    }
    run {
        var foundMax = false
        var foundMinLatDiff = 0.0
        var assumedLatDiffSouth: Double = ASSUMED_INIT_LAT_LNG_DIFF
        do {
            Location.distanceBetween(
                this.latitude,
                this.longitude,
                this.latitude - assumedLatDiffSouth,
                this.longitude,
                distance
            )
            val distanceDiff = distance[0] - latDistanceInMeters
            if (distanceDiff < 0) {
                if (!foundMax) {
                    foundMinLatDiff = assumedLatDiffSouth
                    assumedLatDiffSouth *= 2.0
                } else {
                    val tmp = assumedLatDiffSouth
                    assumedLatDiffSouth += (assumedLatDiffSouth - foundMinLatDiff) / 2
                    foundMinLatDiff = tmp
                }
            } else {
                assumedLatDiffSouth -= (assumedLatDiffSouth - foundMinLatDiff) / 2
                foundMax = true
            }
        } while (abs(distance[0] - latDistanceInMeters) > latDistanceInMeters * ACCURACY)
        val south = LatLng(this.latitude - assumedLatDiffSouth, this.longitude)
        builder.include(south)
    }
    return builder.build()
}