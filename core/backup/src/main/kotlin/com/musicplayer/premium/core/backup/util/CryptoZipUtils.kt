package com.musicplayer.premium.core.backup.util

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.security.SecureRandom
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

object CryptoZipUtils {

    private const val DEFAULT_PASS = "AuraMusicBackupPasswordKey2026"
    private const val PBKDF2_ITERATIONS = 10_000
    private const val KEY_SIZE = 256
    private const val GCM_TAG_LENGTH = 128
    private const val SALT_SIZE = 16
    private const val IV_SIZE = 12

    fun zipBytes(jsonContent: String, coverFiles: Map<String, ByteArray>): ByteArray {
        val bos = ByteArrayOutputStream()
        ZipOutputStream(bos).use { zos ->
            // Entry 1: Json Metadata
            val jsonEntry = ZipEntry("backup_data.json")
            zos.putNextEntry(jsonEntry)
            zos.write(jsonContent.toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            // Entry 2..N: Covers
            coverFiles.forEach { (fileName, bytes) ->
                val coverEntry = ZipEntry("covers/$fileName")
                zos.putNextEntry(coverEntry)
                zos.write(bytes)
                zos.closeEntry()
            }
        }
        return bos.toByteArray()
    }

    fun unzipBytes(zipBytes: ByteArray): Pair<String, Map<String, ByteArray>> {
        var jsonContent = ""
        val coverFiles = mutableMapOf<String, ByteArray>()

        ZipInputStream(ByteArrayInputStream(zipBytes)).use { zis ->
            var entry: ZipEntry? = zis.nextEntry
            while (entry != null) {
                val bytes = zis.readBytes()
                if (entry.name == "backup_data.json") {
                    jsonContent = String(bytes, Charsets.UTF_8)
                } else if (entry.name.startsWith("covers/")) {
                    val fileName = entry.name.substringAfter("covers/")
                    if (fileName.isNotBlank()) {
                        coverFiles[fileName] = bytes
                    }
                }
                entry = zis.nextEntry
            }
        }
        return Pair(jsonContent, coverFiles)
    }

    fun encrypt(plainBytes: ByteArray, password: String? = null): ByteArray {
        val pass = if (password.isNullOrBlank()) DEFAULT_PASS else password

        val salt = ByteArray(SALT_SIZE)
        val iv = ByteArray(IV_SIZE)
        val random = SecureRandom()
        random.nextBytes(salt)
        random.nextBytes(iv)

        val secretKey = deriveKey(pass, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val spec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, spec)

        val encryptedBytes = cipher.doFinal(plainBytes)

        val bos = ByteArrayOutputStream()
        bos.write(salt)
        bos.write(iv)
        bos.write(encryptedBytes)
        return bos.toByteArray()
    }

    fun decrypt(encryptedPayload: ByteArray, password: String? = null): ByteArray {
        val pass = if (password.isNullOrBlank()) DEFAULT_PASS else password

        val bis = ByteArrayInputStream(encryptedPayload)
        val salt = ByteArray(SALT_SIZE)
        val iv = ByteArray(IV_SIZE)

        bis.read(salt)
        bis.read(iv)
        val cipherText = bis.readBytes()

        val secretKey = deriveKey(pass, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val spec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
        cipher.init(Cipher.DECRYPT_MODE, secretKey, spec)

        return cipher.doFinal(cipherText)
    }

    private fun deriveKey(password: String, salt: ByteArray): SecretKeySpec {
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_SIZE)
        val keyBytes = factory.generateSecret(spec).encoded
        return SecretKeySpec(keyBytes, "AES")
    }
}
