import java.util.zip.ZipInputStream
import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction

abstract class DownloadSatoshiTask : DefaultTask() {
    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun download() {
        val destDir = outputDirectory.get().asFile
        destDir.mkdirs()
        val url = java.net.URI("https://api.fontshare.com/v2/fonts/download/satoshi").toURL()
        
        url.openStream().use { input ->
            ZipInputStream(input).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory && entry.name.endsWith(".ttf") && !entry.name.contains("Italic") && entry.name.lowercase().contains("satoshi")) {
                        // e.g. Satoshi-Regular.ttf
                        val fileName = entry.name.substringAfterLast("/")
                        val newFileName = fileName.lowercase().replace("-", "_")
                        val outFile = java.io.File(destDir, newFileName)
                        outFile.outputStream().use { output ->
                            zis.copyTo(output)
                        }
                    }
                    entry = zis.nextEntry
                }
            }
        }
    }
}

val downloadSatoshiTask = tasks.register<DownloadSatoshiTask>("downloadSatoshi") {
    outputDirectory.set(project.layout.projectDirectory.dir("src/main/res/font"))
}

// Hook it up so that standard builds automatically run this and fonts are present
tasks.named("preBuild") {
    dependsOn(downloadSatoshiTask)
}

