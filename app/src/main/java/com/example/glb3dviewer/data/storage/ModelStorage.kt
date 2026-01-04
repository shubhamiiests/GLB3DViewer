package com.example.glb3dviewer.data.storage

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID

class ModelStorage(private val context: Context) {

    private val modelsDir: File by lazy {
        File(context.filesDir, "models").apply { mkdirs() }
    }

    fun getModelFile(fileName: String): File = File(modelsDir, fileName)

    /**
     * Copies a picked Uri (from system picker) into internal storage.
     * Returns the stored fileName
     */
    fun importGlbFromUri(uri: Uri): String {
        val newFileName = "${UUID.randomUUID()}.glb"
        val outFile = File(modelsDir, newFileName)

        context.contentResolver.openInputStream(uri).use { input ->
            requireNotNull(input) { "Unable to open input stream for Uri" }
            outFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        return newFileName
    }

    fun deleteFileIfExists(fileName: String) {
        val f = getModelFile(fileName)
        if (f.exists()) f.delete()
    }
}