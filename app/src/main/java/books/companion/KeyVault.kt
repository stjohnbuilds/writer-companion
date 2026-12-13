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

// Only called from the model settings worker. Neither the key nor ciphertext belongs in drafts.
internal class KeyVault(app: Application) {
    private val file = AtomicFile(File(app.noBackupFilesDir, "openrouter.v1"))
    private val alias = "writer.openrouter.v1"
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
        return try { plain.decodeToString().also { check(validKey(it)) } } finally { plain.fill(0) }
    }

    fun save(value: String) {
        require(validKey(value))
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
        store.deleteEntry(alias)
        file.delete()
        check(!file.baseFile.exists())
    }
}
