package com.medremind.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.medremind.app.ui.navigation.MedRemindNavGraph
import com.medremind.app.ui.theme.MedRemindTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as MedRemindApp
        setContent {
            MedRemindTheme {
                MedRemindNavGraph(app = app)
            }
        }
    }
}
