package net.cryptobrewery.mediumarticleproject.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

class FileSystem {

    companion object {
        private const val TAG = "FileSystem"
    }

    suspend fun readFile(file: File): String = withContext(Dispatchers.IO) {
        try {
            file.readText()
        } catch (e: IOException) {
            Log.e(TAG, "Failed to read file: ${file.path}", e)
            ""
        }
    }

    suspend fun saveFile(content: String, directoryPath: String, fileName: String): Boolean =
        withContext(Dispatchers.IO) {
            try {
                File(directoryPath, fileName).writeText(content)
                true
            } catch (e: IOException) {
                Log.e(TAG, "Failed to save file: $directoryPath/$fileName", e)
                false
            }
        }

    suspend fun createFile(fileName: String, directoryPath: String): Boolean =
        withContext(Dispatchers.IO) {
            val file = File(directoryPath, fileName)
            if (file.exists()) return@withContext false
            try {
                file.createNewFile()
            } catch (e: IOException) {
                Log.e(TAG, "Failed to create file: ${file.path}", e)
                false
            }
        }

    fun createDir(path: String): Boolean {
        val dir = File(path)
        return if (!dir.exists()) dir.mkdirs() else false
    }

    suspend fun deleteFile(filePath: String): Boolean = withContext(Dispatchers.IO) {
        val file = File(filePath)
        if (!file.exists()) {
            Log.w(TAG, "File does not exist: $filePath")
            return@withContext false
        }
        file.delete()
    }
}
