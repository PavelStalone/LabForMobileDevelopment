package com.example.lab1

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.findNavController
import com.example.lab1.store.room.LocalCacheDB
import com.example.lab1.ui.theme.AppTheme

class MainActivity : LogActivity() {

    override val TAG: String = "MainActivity"

    private var timestamp: Long = 0L
    private var count: Int = 0

    private var toast: Toast? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        onBackPressedDispatcher.addCallback {
            val navController = findNavController(R.id.nav_host_fragment)

            if (navController.previousBackStackEntry == null) {
                if (System.currentTimeMillis() - timestamp <= BACK_TIMEOUT) {
                    count++

                    if (count >= COUNT_TO_EXIT) {
                        finish()
                    }
                } else {
                    count = 1
                }

                timestamp = System.currentTimeMillis()
                toast?.cancel()
                toast = Toast.makeText(
                    applicationContext,
                    "Click ${COUNT_TO_EXIT - count} for exit",
                    Toast.LENGTH_SHORT
                )
                toast?.show()
            } else {
                navController.popBackStack()
            }
        }

        enableEdgeToEdge()
        setContent {
            AppTheme {
                CompositionLocalProvider(
                    LocalCacheDB provides (application as App).db
                ) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { context ->
                            LayoutInflater.from(context).inflate(R.layout.nav_host, null, false)
                        }
                    )
                }
            }
        }
    }

    companion object {

        private const val BACK_TIMEOUT = 5000L
        private const val COUNT_TO_EXIT = 5
    }
}
