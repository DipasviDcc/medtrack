package com.zouzixuan.s35799064.medtrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.lifecycleScope
import com.zouzixuan.s35799064.medtrack.data.local.DatabaseInitializer
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var appContainer: MedTrackAppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        appContainer = MedTrackAppContainer(applicationContext)

        lifecycleScope.launch {
            DatabaseInitializer(
                context = applicationContext,
                database = appContainer.database
            ).seedIfNeeded()

            setContent {
                MedTrackApp(
                    appContainer = appContainer
                )
            }
        }
    }
}