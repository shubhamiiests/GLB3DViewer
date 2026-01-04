package com.example.glb3dviewer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Surface
import com.example.glb3dviewer.ui.nav.AppNavGraph
import com.example.glb3dviewer.ui.theme.GLB3DViewerTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val module = (application as App).module

        enableEdgeToEdge()
        setContent {
            GLB3DViewerTheme {
                Surface {
                    AppNavGraph(module = module)
                }
            }
        }
    }
}

