package com.example.glb3dviewer.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.glb3dviewer.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminHomeScreen(
    vm: AdminViewModel,
    onOpenViewer: (String) -> Unit,
    onLogout: () -> Unit
) {
    val models by vm.models.collectAsState()

    val ui by vm.ui.collectAsState()

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            vm.importGlb(uri)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin: Manage Models") },
                actions = {
                    TextButton(onClick = onLogout) { Text("Logout") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = ui.nameInput,
                onValueChange = vm::updateNameInput,
                label = { Text("Model name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            Row(Modifier.fillMaxWidth()) {
                Button(
                    onClick = { picker.launch(arrayOf("*/*")) },
                    enabled = !ui.isImporting,
                    modifier = Modifier.weight(1f)
                ) {
                    if (ui.isImporting) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                    }
                    Text("Import .glb")
                }
                Spacer(Modifier.width(12.dp))
                OutlinedButton(
                    onClick = onLogout,
                    modifier = Modifier.wrapContentWidth()
                ) { Text("Exit") }
            }

            if (ui.error != null) {
                Spacer(Modifier.height(10.dp))
                Text(ui.error!!, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(16.dp))
            Text("Saved Models", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(models, key = { it.id }) { item ->
                    Card {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(item.name, style = MaterialTheme.typography.titleSmall)
                                Text(item.fileName, style = MaterialTheme.typography.bodySmall)
                            }
                            Row {
                                IconButton(onClick = { onOpenViewer(item.id) }) {
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open")
                                }
                                IconButton(onClick = { vm.deleteModel(item.id, item.fileName) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}