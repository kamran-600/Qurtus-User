package com.qurtas.b2b.ui.m5

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.widget.Autocomplete
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode
import com.google.android.material.dialog.MaterialAlertDialogBuilder

import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.ActivityMapBinding
import com.qurtas.b2b.utils.isGpsEnabled
import com.qurtas.b2b.utils.isPermissionGranted
import com.qurtas.b2b.utils.openAppInfo
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparentBlack
import okio.IOException
import java.util.Locale

class MapActivity : AppCompatActivity(), OnMapReadyCallback {
    private lateinit var binding: ActivityMapBinding


    private var currentMarker: Marker? = null
    private var latitude: Double? = 0.0
    private var longitude: Double? = 0.0
    private var fullAddress: String? = ""

    private lateinit var map: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient


    override fun onStart() {
        super.onStart()

        checkGPSStatusAndInitializeMap()

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMapBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparentBlack()

        intent?.let {
            latitude = it.getDoubleExtra("lat", 0.0)
            longitude = it.getDoubleExtra("long", 0.0)

            Log.d("TAG--", " $latitude ,$longitude")

        }


        initView()
        initControl()
        observer()

    }

    private fun initView() {
        if (!Places.isInitialized()) {
            Places.initialize(applicationContext, "AIzaSyA4L_dBeJDWuqtBT9ZOOUhjigbh6Lxi43s")
        }

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

    }

    private fun initControl() {
        binding.ivBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        binding.searchLocation.setOnClickListener {
            openPlacePicker()
        }
        binding.ivCurrentLocation.setOnClickListener {


            getCurrentLocation(this) { location: Location? ->
                location?.let {

                    setMarkerOnMap(LatLng(it.latitude, it.longitude))


                }
            }


        }
        binding.tvConfirmL.setOnClickListener {
            val intent = Intent(this, NewAddressActivity::class.java)
            intent.putExtra("fullAddress", fullAddress)
            intent.putExtra("lat", latitude)
            intent.putExtra("long", longitude)
            intent.putExtra("newAddressProfile","newAddressProfile")
            startActivity(intent)
            finish()
        }


    }

    private fun observer() {

    }


    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        map.uiSettings.isZoomControlsEnabled = false
        map.uiSettings.isMyLocationButtonEnabled = false


        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                1
            )
            return

        }
        map.isMyLocationEnabled = true
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location: Location? ->
                location?.let {
                    val currentLatLng = LatLng(
                        if (latitude == 0.0) location.latitude else latitude!!,
                        if (longitude == 0.0) location.longitude else longitude!!
                    )
                    val cameraPosition = CameraPosition.Builder()
                        .target(currentLatLng)
                        .zoom(15f)
                        .build()

                    map.moveCamera(CameraUpdateFactory.newCameraPosition(cameraPosition))
                    updateAddress(currentLatLng)
                }
            }
        map.setOnCameraIdleListener {
            val centerLatLng = map.cameraPosition.target
            currentMarker?.position = centerLatLng
            updateAddress(centerLatLng)
        }
    }

    private fun openPlacePicker() {
        val fields: List<Place.Field> = listOf(
            Place.Field.ID,
            Place.Field.DISPLAY_NAME,
            Place.Field.LOCATION,
            Place.Field.FORMATTED_ADDRESS
        )
        val intent = Autocomplete.IntentBuilder(
            AutocompleteActivityMode.FULLSCREEN, fields
        ).build(this)
        placePickerLauncher.launch(intent)
    }

    private val placePickerLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == RESULT_OK && it.data != null) {


                val place = Autocomplete.getPlaceFromIntent(it.data!!)
                Log.d(
                    "TAG",
                    "SearchLocationByDefault: " + place.displayName + ", " + place.location + " " + place.formattedAddress
                )


                place.location?.let { latLng ->

                    binding.tvLocation.text = place.formattedAddress

                    val currentLatLng = LatLng(latLng.latitude, latLng.longitude)
                    val cameraPosition = CameraPosition.Builder()
                        .target(currentLatLng)
                        .zoom(15f)
                        .build()
                    map.moveCamera(CameraUpdateFactory.newCameraPosition(cameraPosition))
                    updateAddress(latLng)

                } ?: showToast("Selected Location is not valid")

            }
        }


    private fun updateAddress(latLng: LatLng) {
        val geocoder = Geocoder(this, Locale.getDefault())
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                geocoder.getFromLocation(
                    latLng.latitude,
                    latLng.longitude,
                    1
                ) { addresses: List<Address>? ->

                    if (!addresses.isNullOrEmpty()) {
                        val address = addresses[0].getAddressLine(0)
                        binding.tvLocation.text = address

                        latitude = addresses[0].latitude
                        longitude = addresses[0].longitude
                        fullAddress = address
                    }
                }
            } else {
                val addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)

                if (!addresses.isNullOrEmpty()) {
                    val address = addresses[0].getAddressLine(0)
                    binding.tvLocation.text = address

                    latitude = addresses[0].latitude
                    longitude = addresses[0].longitude
                    fullAddress = address
                }
            }

        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    private fun setMarkerOnMap(latLng: LatLng) {
        try {
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f))
            currentMarker?.position = latLng
            updateAddress(latLng)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    /*
        private fun showMarkerOnMap(address: String?) {
            val geoCoder = Geocoder(this)
            try {
                val addresses = geoCoder.getFromLocationName(address ?: "", 1)
                if (addresses.toString().isNotEmpty()) {
                    val location = LatLng(addresses!![0].latitude, addresses!![0].longitude)
                    city = addresses!![0].locality ?: ""
                    //  mMap.addMarker(MarkerOptions().position(location).title(address))
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 15f))
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    */

    private fun showGPSDisabledAlertToUser() {
        val alertDialogBuilder: android.app.AlertDialog.Builder =
            android.app.AlertDialog.Builder(this)
        alertDialogBuilder.setMessage("it is necessary to turn on gps for high accuracy")
            .setCancelable(false)
            .setPositiveButton("ok") { _, _ ->
                val callGPSSettingIntent = Intent(
                    Settings.ACTION_LOCATION_SOURCE_SETTINGS
                )
                startActivity(callGPSSettingIntent)
            }
        alertDialogBuilder.setNegativeButton("cancel") { dialog, _ -> dialog.cancel() }
        val alert: android.app.AlertDialog = alertDialogBuilder.create()
        alert.show()
    }


    /* private fun checkGPSStatusAndInitializeMap() {
         if (isGpsEnabled()) {
             // GPS is enabled, proceed with your location logic
             val mapFragment = supportFragmentManager
                 .findFragmentById(R.id.selectLocationFrame) as SupportMapFragment
             mapFragment.getMapAsync(this@MapActivity)
             // showToast("Location permission and GPS are both granted.")
         } else {
             // GPS is not enabled, show an alert or prompt the user to enable it
             showGPSDisabledAlertToUser()
         }
     }*/


    private fun checkGPSStatusAndInitializeMap() {


        if (isGpsEnabled()) {
            if (isPermissionGranted(Manifest.permission.ACCESS_FINE_LOCATION) || isPermissionGranted(
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            ) {
                if (::map.isInitialized) return

                val mapFragment =
                    supportFragmentManager.findFragmentById(R.id.selectLocationFrame) as SupportMapFragment
                mapFragment.getMapAsync(this)
            } else {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }

        } else {
            // GPS is not enabled, show an alert or prompt the user to enable it
            showGPSDisabledAlertToUser()
        }
    }


    private val locationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            if (it.containsValue(false)) {
                showToast("Please allow location permission to show Map")
                openAppInfo()
            } else {
                val mapFragment =
                    supportFragmentManager.findFragmentById(R.id.selectLocationFrame) as SupportMapFragment
                mapFragment.getMapAsync(this)
            }
        }

    @SuppressLint("MissingPermission")
    private fun getCurrentLocation(context: Context, updateLocation: (Location?) -> Unit) {
        val fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(context)

        fusedLocationProviderClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                // We have a last known location, update the UI
                updateLocation(location)
            } else {
                // Last location is null, request a new location
                showToast("Please Wait, Location is being fetched")
                fusedLocationProviderClient.getCurrentLocation(
                    Priority.PRIORITY_HIGH_ACCURACY, null
                ).addOnSuccessListener {
                    if (it != null) {
                        // Update the UI with the new location
                        updateLocation(it)
                    }
                }.addOnFailureListener {
                    showToast(
                        "Failed to get current location $it"
                    )
                }
            }

        }.addOnFailureListener {
            showToast(
                "Failed to get current location $it"
            )
        }
    }


}