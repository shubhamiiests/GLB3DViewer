package com.example.glb3dviewer.ui.nav

object Routes {
    const val Login = "login"
    const val AdminHome = "admin_home"
    const val UserHome = "user_home"
    const val Viewer = "viewer/{modelId}"

    fun viewer(modelId: String) = "viewer/$modelId"
}