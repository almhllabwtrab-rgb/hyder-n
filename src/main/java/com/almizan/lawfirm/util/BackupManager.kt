package com.almizan.lawfirm.util

import android.content.Context
import android.util.Base64
import com.almizan.lawfirm.data.local.LawFirmDatabase
import com.google.gson.Gson
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

object BackupManager {
    private val gson = Gson()

    suspend fun exportEncryptedJson(context: Context, passphrase: String): String {
        val dao = LawFirmDatabase.getInstance(context).dao()
        val payload = mapOf(
            "cases" to dao.getAllCasesSnapshot(),
            "sessions" to dao.getAllSessionsSnapshot(),
            "payments" to dao.getAllPaymentsSnapshot(),
            "documents" to dao.getAllDocumentsSnapshot()
        )
        val json = gson.toJson(payload)
        val keyBytes = MessageDigest.getInstance("SHA-256").digest(passphrase.toByteArray())
        val keySpec = SecretKeySpec(keyBytes, "AES")
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, keySpec)
        val encrypted = cipher.doFinal(json.toByteArray(Charsets.UTF_8))
        val ivBase64 = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
        val dataBase64 = Base64.encodeToString(encrypted, Base64.NO_WRAP)
        return gson.toJson(mapOf("iv" to ivBase64, "cipher" to dataBase64))
    }

    fun decryptJson(encryptedPackage: String, passphrase: String): String {
        @Suppress("UNCHECKED_CAST")
        val map = gson.fromJson(encryptedPackage, Map::class.java) as Map<String, String>
        val iv = Base64.decode(map["iv"], Base64.NO_WRAP)
        val data = Base64.decode(map["cipher"], Base64.NO_WRAP)
        val keyBytes = MessageDigest.getInstance("SHA-256").digest(passphrase.toByteArray())
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(keyBytes, "AES"), GCMParameterSpec(128, iv))
        return String(cipher.doFinal(data), Charsets.UTF_8)
    }
}
