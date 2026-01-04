package com.example.glb3dviewer.ui.nav

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.glb3dviewer.di.AppModule
import com.example.glb3dviewer.ui.screen.AdminHomeScreen
import com.example.glb3dviewer.ui.screen.LoginScreen
import com.example.glb3dviewer.ui.screen.UserHomeScreen
import com.example.glb3dviewer.ui.screen.ViewerScreen
import com.example.glb3dviewer.viewmodel.*

@Composable
fun AppNavGraph(
    module: AppModule,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Routes.Login,
        modifier = modifier
    ) {
        composable(Routes.Login) {
            val vm = LoginViewModel(module.authRepository)
            LoginScreen(
                vm = vm,
                onLoggedInAdmin = {
                    navController.navigate(Routes.AdminHome) {
                        popUpTo(Routes.Login) { inclusive = true }
                    }
                },
                onLoggedInUser = {
                    navController.navigate(Routes.UserHome) {
                        popUpTo(Routes.Login) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.AdminHome) {
            val vm = AdminViewModel(module.modelDao, module.modelStorage)
            AdminHomeScreen(
                vm = vm,
                onOpenViewer = { modelId ->
                    navController.navigate(Routes.viewer(modelId))
                },
                onLogout = {
                    navController.navigate(Routes.Login) {
                        popUpTo(0)
                    }
                }
            )
        }
        composable(Routes.UserHome) {
            val vm = UserViewModel(module.modelDao)
            UserHomeScreen(
                vm = vm,
                onOpenViewer = { modelId ->
                    navController.navigate(Routes.viewer(modelId))
                },
                onLogout = {
                    navController.navigate(Routes.Login) {
                        popUpTo(0)
                    }
                }
            )
        }
        composable(
            route = Routes.Viewer,
            arguments = listOf(navArgument("modelId") { type = NavType.StringType })
        ) { backStackEntry ->
            val modelId = backStackEntry.arguments?.getString("modelId").orEmpty()
            val vm = ViewerViewModel(module.modelDao, module.modelStorage)
            ViewerScreen(
                modelId = modelId,
                vm = vm,
                onBack = { navController.popBackStack() }
            )
        }
    }
}