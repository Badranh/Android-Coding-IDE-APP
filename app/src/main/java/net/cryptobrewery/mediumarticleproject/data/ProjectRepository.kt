package net.cryptobrewery.mediumarticleproject.data

import android.os.Environment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class ProjectRepository(
    private val fileSystem: FileSystem = FileSystem()
) {

    val rootDir: File = File(
        Environment.getExternalStorageDirectory(),
        "projects"
    )

    init {
        fileSystem.createDir(rootDir.path)
    }

    suspend fun listProjects(): List<String> = withContext(Dispatchers.IO) {
        rootDir.listFiles()
            ?.filter { it.isDirectory }
            ?.map { it.name }
            ?: emptyList()
    }

    suspend fun listFiles(projectName: String): List<String> = withContext(Dispatchers.IO) {
        File(rootDir, projectName).listFiles()
            ?.filter { !it.isDirectory }
            ?.map { it.name }
            ?: emptyList()
    }

    fun createProject(name: String): Boolean {
        return fileSystem.createDir(File(rootDir, name).path)
    }

    suspend fun createFile(projectPath: String, fileName: String): Boolean {
        return fileSystem.createFile(fileName, projectPath)
    }

    suspend fun deleteFile(projectPath: String, fileName: String): Boolean {
        return fileSystem.deleteFile(File(projectPath, fileName).path)
    }

    suspend fun readFile(projectPath: String, fileName: String): String {
        return fileSystem.readFile(File(projectPath, fileName))
    }

    suspend fun saveFile(projectPath: String, fileName: String, content: String): Boolean {
        return fileSystem.saveFile(content, projectPath, fileName)
    }

    fun getProjectPath(projectName: String): String {
        return File(rootDir, projectName).path
    }
}
