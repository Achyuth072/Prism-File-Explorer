package com.techflyers.compose.file.explorer.screen.main.tab.files.holder

import com.techflyers.compose.file.explorer.App.Companion.globalClass
import com.techflyers.compose.file.explorer.R
import com.techflyers.compose.file.explorer.common.emptyString
import com.techflyers.compose.file.explorer.screen.main.tab.files.misc.ContentCount
import java.io.File

class RootFileHolder : ContentHolder() {
    companion object {
        const val rootDir = "/"
    }

    val virtualRootContent = listOf(
        "/acct", "/apex", "/bin", "/cache", "/config", "/data", "/dev", "/etc",
        "/mnt", "/odm", "/oem", "/proc", "/product", "/sbin", "/sdcard",
        "/storage", "/system", "/vendor"
    )

    var contentsCount = ContentCount()
    val content = arrayListOf<LocalFileHolder>()

    override val uniquePath = rootDir
    override val displayName = globalClass.getString(R.string.root_dir)
    override val isFolder = true
    override val lastModified = 0L
    override val size = 0L
    override val extension = emptyString
    override val canAddNewContent = false
    override val canRead = true
    override val canWrite = false

    override suspend fun listContent(): ArrayList<out ContentHolder> {
        val content = ArrayList<ContentHolder>()
        val seenPaths = HashSet<String>()

        virtualRootContent.forEach { item ->
            File(item).let { file ->
                if (file.exists()) {
                    val holder = LocalFileHolder(file)
                    if (seenPaths.add(holder.uniquePath)) {
                        content.add(holder)
                    }
                } else if (com.techflyers.compose.file.explorer.screen.main.tab.files.shizuku.ShizukuManager.isPrivileged) {
                    val holder = com.techflyers.compose.file.explorer.screen.main.tab.files.shizuku.ShizukuFileHolder.fromPath(item)
                    if (seenPaths.add(holder.uniquePath)) {
                        content.add(holder)
                    }
                }
            }
        }

        // Try listing the actual root directory "/" using Shizuku/root if privileged
        if (com.techflyers.compose.file.explorer.screen.main.tab.files.shizuku.ShizukuManager.isPrivileged) {
            val rootHolder = com.techflyers.compose.file.explorer.screen.main.tab.files.shizuku.ShizukuFileHolder.fromPath("/")
            try {
                rootHolder.listContent().forEach { item ->
                    if (seenPaths.add(item.uniquePath) && content.none { it.displayName == item.displayName }) {
                        content.add(item)
                    }
                }
            } catch (_: Exception) {}
        }

        contentsCount = ContentCount(folders = content.size)

        return content
    }

    override suspend fun getParent() = null
    override suspend fun getContentCount() = contentsCount
    override suspend fun findFile(name: String) = listContent().find { it.displayName == name }
    override suspend fun isValid() = true
}