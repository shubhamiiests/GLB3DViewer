package com.example.glb3dviewer.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.glb3dviewer.viewmodel.ViewerViewModel
import io.github.sceneview.Scene
import io.github.sceneview.node.ModelNode
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberEnvironmentLoader
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberNodes
import io.github.sceneview.rememberRenderer
import io.github.sceneview.rememberScene
import io.github.sceneview.rememberView
import java.io.File


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewerScreen(
    modelId: String,
    vm: ViewerViewModel,
    onBack: () -> Unit
) {
    val state by vm.state.collectAsState()

    LaunchedEffect(modelId) {
        vm.load(modelId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.title.ifBlank { "3D Viewer" }) },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Back") }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            if (state.error != null) {
                Column(Modifier.fillMaxSize().padding(16.dp)) {
                    Text(state.error!!, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = onBack) { Text("Go back") }
                }
            } else {
                val file = state.file
                if (file != null) {
                    ModelViewer(file = file)
                } else {
                    Column(Modifier.fillMaxSize().padding(16.dp)) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(10.dp))
                        Text("Loading model...")
                    }
                }
            }
        }
    }
}


@Composable
private fun ModelViewer(file: File) {
    val engine = rememberEngine()
    val view = rememberView(engine)
    val renderer = rememberRenderer(engine)
    val scene = rememberScene(engine)

    val modelLoader = rememberModelLoader(engine)
    val environmentLoader = rememberEnvironmentLoader(engine)



    val nodes = rememberNodes { }
    var modelNode by remember { mutableStateOf<ModelNode?>(null) }

    LaunchedEffect(file.absolutePath) {
        val instance = modelLoader.createModelInstance(file)
        modelNode = ModelNode(
            modelInstance = instance,
            scaleToUnits = 1.0f
        )
    }

    LaunchedEffect(modelNode) {
        nodes.clear()
        modelNode?.let { nodes.add(it) }
    }


    DisposableEffect(file.absolutePath) {
        onDispose {
            nodes.clear()
            modelNode?.destroy()   // <-- important (native cleanup)
            modelNode = null
        }
    }

    Scene(
        modifier = Modifier.fillMaxSize(),
        engine = engine,
        view = view,
        renderer = renderer,
        scene = scene,
        modelLoader = modelLoader,
        environmentLoader = environmentLoader,
        childNodes = nodes
    )
}