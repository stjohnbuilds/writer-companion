package books.companion

import android.content.Context
import android.content.pm.PackageManager
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.URL
import java.security.MessageDigest
import javax.net.ssl.HttpsURLConnection

internal data class Release(val version: String, val size: Long, val sha: String)

internal fun newerVersion(remote: String, installed: String): Boolean {
    fun parts(v: String): List<Int> {
        require(v.matches(Regex("[0-9]{1,8}\\.[0-9]{1,8}\\.[0-9]{1,8}")))
        return v.split('.').map(String::toInt)
    }
    return parts(remote).zip(parts(installed)).firstOrNull { it.first != it.second }
        ?.let { it.first > it.second } ?: false
}

internal class ReleaseSource(private val app: Context) {
    private val repo = "stjohnbuilds/writer-companion"
    private val name = "Writer-Companion.apk"
    private val directory = File(app.cacheDir, "updates")
    val installer = File(directory, name)

    private companion object { val fileLock = Any() }

    @Suppress("DEPRECATION")
    fun cleanInstalledPackage() {
        synchronized(fileLock) {
            if (!installer.isFile) return
            val archive = app.packageManager.getPackageArchiveInfo(installer.path, 0) ?: return
            if (archive.packageName == app.packageName && archive.longVersionCode <= BuildConfig.VERSION_CODE) {
                installer.delete()
            }
        }
    }

    private fun open(address: String): HttpsURLConnection {
        var url = URL(address)
        repeat(4) {
            require(url.protocol == "https" && url.port in listOf(-1,443) &&
                url.host in setOf("api.github.com", "github.com", "release-assets.githubusercontent.com",
                    "objects.githubusercontent.com"))
            val conn = url.openConnection() as HttpsURLConnection
            try {
                conn.instanceFollowRedirects = false
                conn.connectTimeout = 15000
                conn.readTimeout = 30000
                conn.useCaches = false
                conn.setRequestProperty("User-Agent", "Writer-Companion/" + BuildConfig.VERSION_NAME)
                when (conn.responseCode) {
                    200 -> return conn
                    301,302,303,307,308 -> url = URL(url, requireNotNull(conn.getHeaderField("Location")))
                    else -> throw IOException()
                }
            } catch (e: Exception) {
                conn.disconnect()
                throw e
            }
            conn.disconnect()
        }
        throw IOException()
    }

    fun latest(): Release? {
        val conn = open("https://api.github.com/repos/$repo/releases/latest")
        val data = try {
            conn.inputStream.bufferedReader().use { JSONObject(it.readText()) }
        } finally { conn.disconnect() }
        check(!data.getBoolean("draft") && !data.getBoolean("prerelease"))
        val tag = data.getString("tag_name")
        require(tag.startsWith("v"))
        val version = tag.drop(1)
        if (!newerVersion(version, BuildConfig.VERSION_NAME)) return null
        val assets = data.getJSONArray("assets")
        val apk = (0 until assets.length()).map { assets.getJSONObject(it) }
            .single { it.getString("name") == name && it.getString("state") == "uploaded" }
        val sha = apk.getString("digest").removePrefix("sha256:")
        val size = apk.getLong("size")
        require(sha.matches(Regex("[a-f0-9]{64}")) && size in 1L..1_000_000_000L)
        return Release(version,size,sha)
    }

    suspend fun download(release: Release, progress: (Int) -> Unit) {
        directory.mkdirs()
        val part = File(directory, "pending.apk")
        check(directory.usableSpace > release.size)
        val digest = MessageDigest.getInstance("SHA-256")
        val conn = open("https://github.com/$repo/releases/download/v${release.version}/$name")
        try {
            var count = 0L
            conn.inputStream.use { input ->
                part.outputStream().use { output ->
                    val buffer = ByteArray(65536)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val n = input.read(buffer)
                        if (n < 0) break
                        count += n
                        check(count <= release.size)
                        output.write(buffer,0,n)
                        digest.update(buffer,0,n)
                        progress((100L * count / release.size).toInt())
                    }
                    output.fd.sync()
                }
            }
            check(count == release.size)
            check(digest.digest().joinToString("") { "%02x".format(it) } == release.sha)
            verify(part, release.version)
            currentCoroutineContext().ensureActive()
            synchronized(fileLock) { check(part.renameTo(installer)) }
        } finally {
            conn.disconnect()
            part.delete()
        }
    }

    @Suppress("DEPRECATION")
    private fun verify(file: File, version: String) {
        val flags = PackageManager.GET_SIGNING_CERTIFICATES
        val pm = app.packageManager
        val candidate = requireNotNull(pm.getPackageArchiveInfo(file.path, flags))
        val installed = pm.getPackageInfo(app.packageName, flags)
        check(candidate.packageName == installed.packageName && candidate.versionName == version)
        check(candidate.longVersionCode > installed.longVersionCode)
        val signer = requireNotNull(installed.signingInfo).apkContentsSigners.single()
        check(requireNotNull(candidate.signingInfo).apkContentsSigners.single() == signer)
    }
}
