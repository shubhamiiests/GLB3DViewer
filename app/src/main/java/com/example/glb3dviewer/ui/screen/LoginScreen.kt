package com.example.glb3dviewer.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.glb3dviewer.domain.AuthRole
import com.example.glb3dviewer.viewmodel.LoginViewModel

@Composable
fun LoginScreen(
    vm: LoginViewModel,
    onLoggedInAdmin: () -> Unit,
    onLoggedInUser: () -> Unit
) {
    val state by vm.state.collectAsState()

    LaunchedEffect(state.role) {
        when (state.role) {
            AuthRole.ADMIN -> { vm.consumeNavigation(); onLoggedInAdmin() }
            AuthRole.USER -> { vm.consumeNavigation(); onLoggedInUser() }
            null -> Unit
        }
    }
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Offline GLB Viewer", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = state.username,
            onValueChange = vm::updateUsername,
            label = { Text("Username (admin / user)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = state.password,
            onValueChange = vm::updatePassword,
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))

        if (state.error != null) {
            Text(state.error!!, color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(8.dp))
        }

        Button(
            onClick = vm::login,
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
            }
            Text("Login")
        }

        Spacer(Modifier.height(18.dp))
        Text(
            "Default creds:\nAdmin: admin / admin123\nUser: user / user123",
            style = MaterialTheme.typography.bodySmall
        )
    }
}