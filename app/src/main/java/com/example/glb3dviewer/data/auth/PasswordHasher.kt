package com.example.glb3dviewer.data.auth

import java.security.MessageDigest

object PasswordHasher {
    fun sha256(text: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(text.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}