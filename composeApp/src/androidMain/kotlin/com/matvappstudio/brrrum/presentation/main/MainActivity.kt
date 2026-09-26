package com.matvappstudio.brrrum.presentation.main

import android.Manifest
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import com.matvappstudio.brrrum.App
import com.matvappstudio.brrrum.presentation.navigation.AppNavigationEvents
import com.matvappstudio.brrrum.presentation.navigation.AppNavigationRequest
import com.matvappstudio.brrrum.utils.PlatformUtils
import com.matvappstudio.brrrum.utils.ScreenOrientation

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        checkPermissions()
        enableEdgeToEdge()
        publishNotificationNavigation(intent)

        PlatformUtils.onOrientationChange = { orientation ->
            requestedOrientation = when (orientation) {
                ScreenOrientation.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                ScreenOrientation.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                ScreenOrientation.UNSPECIFIED -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }

        PlatformUtils.onOpenEmail = { recipient, subject, body ->
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
                putExtra(Intent.EXTRA_EMAIL, arrayOf(recipient))
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, body)
            }
            try {
                startActivity(intent)
            } catch (e: Exception) {
                // No email client
            }
        }
        
        setContent {
            App()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        publishNotificationNavigation(intent)
    }

    private fun publishNotificationNavigation(intent: Intent?) {
        when (intent?.getStringExtra("extra_route")) {
            "ai_agent" -> {
                val messageId = intent.getLongExtra("extra_message_id", -1L)
                AppNavigationEvents.publish(
                    AppNavigationRequest(
                        destination = AppNavigationRequest.Destination.AI_AGENT,
                        messageId = messageId.takeIf { it >= 0L }
                    )
                )
            }
            "analysis_result" -> {
                val messageId = intent.getLongExtra("extra_message_id", -1L)
                if (messageId >= 0L) {
                    AppNavigationEvents.publish(
                        AppNavigationRequest(
                            destination = AppNavigationRequest.Destination.ANALYSIS_RESULT,
                            messageId = messageId
                        )
                    )
                }
            }
        }
    }

    private fun checkPermissions() {
        val permissions = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissions.add(Manifest.permission.BLUETOOTH_SCAN)
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
        permissions.add(Manifest.permission.CAMERA)
        
        val toRequest = permissions.filter { 
            ActivityCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED 
        }
        if (toRequest.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, toRequest.toTypedArray(), 101)
        }
    }
}
