package books.companion

import android.app.Application
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

internal fun validKey(value: String) = Regex("sk-or-v1-[a-fA-F0-9]{64}").matches(value)

// Access only on background workers. Neither the key nor ciphertext belongs in drafts.
internal class KeyVault(app: Application, private val local: Boolean = false) {
    private val name = if (local) "local.v1" else "openrouter.v1"
    private fun accepts(value: String) = if (local) runCatching { LocalServers.parse(value) }.isSuccess else validKey(value)
    private val prefs = app.getSharedPreferences("chat", 0)
    private fun resetContext() {
        check(prefs.edit().putString(if (local) "localAccount" else "account", java.util.UUID.randomUUID().toString()).remove("approved").commit())
    }
    private val file = AtomicFile(File(app.noBackupFilesDir, name))
    private val alias = "writer.$name"
    private val store get() = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
    private fun secret() = store.getKey(alias, null) as? SecretKey
    private fun cipher() = Cipher.getInstance("AES/GCM/NoPadding")

    fun read(): String? {
        if (!file.baseFile.exists()) return null
        val data = file.readFully()
        require(data.size > 28)
        val decoder = cipher()
        decoder.init(Cipher.DECRYPT_MODE, requireNotNull(secret()), GCMParameterSpec(128, data, 0, 12))
        val plain = decoder.doFinal(data, 12, data.size - 12)
        return try { plain.decodeToString().also { check(accepts(it)) } } finally { plain.fill(0) }
    }

    fun save(value: String) {
        require(accepts(value))
        val key = secret() ?: KeyGenerator.getInstance("AES", "AndroidKeyStore").apply {
            init(KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256).build())
        }.generateKey()
        val encoder = cipher()
        encoder.init(Cipher.ENCRYPT_MODE, key)
        check(encoder.iv.size == 12)
        val plain = value.encodeToByteArray()
        val encrypted = try { encoder.doFinal(plain) } finally { plain.fill(0) }
        resetContext()
        val out = file.startWrite()
        try {
            out.write(encoder.iv)
            out.write(encrypted)
            file.finishWrite(out)
        } catch (e: Exception) {
            file.failWrite(out)
            throw e
        }
        check(read() == value)
    }
    fun remove() {
        resetContext()
        store.deleteEntry(alias)
        file.delete()
        check(!file.baseFile.exists())
    }
}
