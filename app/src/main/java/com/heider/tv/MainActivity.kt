package com.heider.tv

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import com.heider.tv.data.TvRepository
import com.heider.tv.data.local.AppDatabase
import com.heider.tv.data.local.SessionPreferences
import com.heider.tv.ui.HeiderTvApp
import com.heider.tv.ui.HeiderTvTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContent {
            val repository = remember {
                val db = AppDatabase.getInstance(applicationContext)
                val prefs = SessionPreferences(applicationContext)
                TvRepository(
                    channelDao = db.channelDao(),
                    sessionPreferences = prefs
                )
            }

            HeiderTvTheme {
                HeiderTvApp(repository = repository)
            }
        }
    }
}
