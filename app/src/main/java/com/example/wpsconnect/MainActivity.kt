package com.example.wpsconnect

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.wifi.WifiManager
import android.net.wifi.WpsInfo
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var wifiManager: WifiManager
    private lateinit var statusText: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var connectButton: Button
    private lateinit var openSettingsButton: Button

    private val locationPermissionRequestCode = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        wifiManager = applicationContext.getSystemService(WIFI_SERVICE) as WifiManager

        statusText = findViewById(R.id.statusText)
        progressBar = findViewById(R.id.progressBar)
        connectButton = findViewById(R.id.connectButton)
        openSettingsButton = findViewById(R.id.openSettingsButton)

        connectButton.setOnClickListener { onConnectClicked() }
        openSettingsButton.setOnClickListener { openWifiSettings() }
    }

    private fun onConnectClicked() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            setStatus(getString(R.string.status_unsupported), Color.parseColor("#C62828"))
            openSettingsButton.visibility = android.view.View.VISIBLE
            return
        }

        if (!hasLocationPermission()) {
            requestLocationPermission()
            return
        }

        if (!wifiManager.isWifiEnabled) {
            Toast.makeText(this, "Please enable Wi-Fi first", Toast.LENGTH_SHORT).show()
            return
        }

        startWpsPushButtonConnection()
    }

    private fun startWpsPushButtonConnection() {
        connectButton.isEnabled = false
        progressBar.visibility = android.view.View.VISIBLE
        setStatus(getString(R.string.status_searching), Color.parseColor("#616161"))

        val wpsInfo = WpsInfo()
        wpsInfo.setup = WpsInfo.PBC

        try {
            @Suppress("DEPRECATION")
            wifiManager.startWps(wpsInfo, object : WifiManager.WpsCallback() {
                override fun onStarted(pin: String?) {
                    runOnUiThread {
                        setStatus(getString(R.string.status_searching), Color.parseColor("#616161"))
                    }
                }

                override fun onSucceeded() {
                    runOnUiThread {
                        progressBar.visibility = android.view.View.GONE
                        connectButton.isEnabled = true
                        setStatus(getString(R.string.status_connected), Color.parseColor("#2E7D32"))
                    }
                }

                override fun onFailed(reason: Int) {
                    runOnUiThread {
                        progressBar.visibility = android.view.View.GONE
                        connectButton.isEnabled = true
                        val message = when (reason) {
                            WifiManager.WPS_TIMED_OUT -> getString(R.string.status_timeout)
                            WifiManager.WPS_OVERLAP_ERROR -> getString(R.string.status_overlap)
                            else -> getString(R.string.status_failed)
                        }
                        setStatus(message, Color.parseColor("#C62828"))
                    }
                }
            })
        } catch (e: Exception) {
            progressBar.visibility = android.view.View.GONE
            connectButton.isEnabled = true
            setStatus(getString(R.string.status_failed), Color.parseColor("#C62828"))
        }
    }

    private fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestLocationPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
            locationPermissionRequestCode
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == locationPermissionRequestCode) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                onConnectClicked()
            } else {
                Toast.makeText(
                    this,
                    "Location permission is required by Android to use Wi-Fi APIs",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun openWifiSettings() {
        startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
    }

    private fun setStatus(message: String, color: Int) {
        statusText.text = message
        statusText.setTextColor(color)
    }
}
