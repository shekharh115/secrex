package com.example.secrexapplication

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.security.KeyStore
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class DirectContact(
    val channelId: String,
    val name: String,
    val pairSecret: String,
    val serverUrl: String,
    val peerFcmToken: String,
    val isNameFixed: Boolean = false
) {
    val channelHash: String
        get() = DirectVault.channelHashFor(channelId)
}

object DirectVault {
    private const val PREFS_NAME = "secrex_keystore_vault"
    private const val KEY_BLOB = "contacts_blob_v1"
    private const val KEY_MY_ALIAS = "my_alias_blob_v1"
    private const val KEYSTORE_ALIAS = "secrex_direct_vault_aes_v1"
    private const val GCM_IV_LEN = 12
    private const val GCM_TAG_BITS = 128

    fun channelHashFor(channelId: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("secrex-direct:${channelId.uppercase()}".toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    @Synchronized
    fun loadMyAlias(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val encrypted = prefs.getString(KEY_MY_ALIAS, null) ?: return null
        return decryptWithKeystore(encrypted)?.takeIf { it.isNotBlank() }
    }

    @Synchronized
    fun saveMyAlias(context: Context, alias: String) {
        val clean = alias.trim().replace("|", "_").replace(",", "_")
        if (clean.isBlank()) return
        val encrypted = encryptWithKeystore(clean) ?: return
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_MY_ALIAS, encrypted)
            .apply()
    }

    @Synchronized
    fun loadContacts(context: Context): List<DirectContact> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val encrypted = prefs.getString(KEY_BLOB, null) ?: return emptyList()
        val jsonText = decryptWithKeystore(encrypted) ?: return emptyList()
        return try {
            val array = JSONArray(jsonText)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val savedName = obj.getString("name")
                    // Existing paired contacts (non-placeholder) default to fixed so reconnects don't overwrite them
                    val fixed = obj.optBoolean("fixed", savedName != "Pending Contact")
                    add(
                        DirectContact(
                            channelId = obj.getString("id"),
                            name = savedName,
                            pairSecret = obj.getString("secret"),
                            serverUrl = obj.getString("url"),
                            peerFcmToken = obj.optString("token", ""),
                            isNameFixed = fixed
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    @Synchronized
    fun saveOrUpdateContact(context: Context, contact: DirectContact): List<DirectContact> {
        val current = loadContacts(context).toMutableList()
        val idx = current.indexOfFirst { it.channelId.equals(contact.channelId, ignoreCase = true) }
        if (idx >= 0) {
            val existing = current[idx]
            val finalName = if (existing.isNameFixed) {
                existing.name
            } else {
                makeUniqueName(current, contact.name, excludeChannelId = contact.channelId)
            }
            current[idx] = contact.copy(
                name = finalName,
                isNameFixed = existing.isNameFixed || contact.isNameFixed
            )
        } else {
            val uniqueName = makeUniqueName(current, contact.name)
            current.add(0, contact.copy(name = uniqueName))
        }
        persistContacts(context, current)
        return current
    }

    /**
     * Renames a Direct contact to a user-chosen unique name and locks it permanently
     * against remote alias overwrites. Returns Pair(updatedContacts, errorMessage).
     */
    @Synchronized
    fun renameContact(
        context: Context,
        channelId: String,
        proposedName: String
    ): Pair<List<DirectContact>?, String?> {
        val clean = proposedName.trim().replace("|", "_").replace(",", "_")
        if (clean.isBlank()) {
            return null to "Enter a name for this contact."
        }
        if (clean.length > 24) {
            return null to "Name must be 24 characters or fewer."
        }

        val current = loadContacts(context).toMutableList()
        val idx = current.indexOfFirst { it.channelId.equals(channelId, ignoreCase = true) }
        if (idx < 0) {
            return null to "Contact not found."
        }

        val duplicate = current.any {
            !it.channelId.equals(channelId, ignoreCase = true) &&
                    it.name.trim().equals(clean, ignoreCase = true)
        }
        if (duplicate) {
            return null to "\"$clean\" is already used by another contact. Pick a unique name."
        }

        current[idx] = current[idx].copy(name = clean, isNameFixed = true)
        persistContacts(context, current)
        return current to null
    }

    /**
     * Silently updates the peer's FCM push token.
     * NEVER overwrites a contact's name once it is fixed.
     */
    @Synchronized
    fun updatePeerDetails(
        context: Context,
        channelId: String,
        fallbackInitialName: String? = null,
        newFcmToken: String? = null
    ): List<DirectContact> {
        val current = loadContacts(context).toMutableList()
        val idx = current.indexOfFirst { it.channelId.equals(channelId, ignoreCase = true) }
        if (idx >= 0) {
            val existing = current[idx]
            val resolvedName = if (!existing.isNameFixed && !fallbackInitialName.isNullOrBlank()) {
                makeUniqueName(current, fallbackInitialName, excludeChannelId = channelId)
            } else {
                existing.name
            }
            val nowFixed = existing.isNameFixed || !fallbackInitialName.isNullOrBlank()
            val updated = existing.copy(
                name = resolvedName,
                isNameFixed = nowFixed,
                peerFcmToken = if (!newFcmToken.isNullOrBlank()) newFcmToken else existing.peerFcmToken
            )
            current[idx] = updated
            persistContacts(context, current)
        }
        return current
    }

    @Synchronized
    fun deleteContact(context: Context, channelId: String): List<DirectContact> {
        val updated = loadContacts(context).filterNot { it.channelId.equals(channelId, ignoreCase = true) }
        persistContacts(context, updated)
        return updated
    }

    fun findByChannelId(context: Context, channelId: String): DirectContact? {
        return loadContacts(context).firstOrNull { it.channelId.equals(channelId, ignoreCase = true) }
    }

    fun findByChannelHash(context: Context, channelHash: String): DirectContact? {
        return loadContacts(context).firstOrNull { it.channelHash.equals(channelHash, ignoreCase = true) }
    }

    private fun makeUniqueName(
        contacts: List<DirectContact>,
        desiredName: String,
        excludeChannelId: String? = null
    ): String {
        val base = desiredName.trim().replace("|", "_").replace(",", "_").ifBlank { "Contact" }
        val taken = contacts
            .filterNot { it.channelId.equals(excludeChannelId, ignoreCase = true) }
            .map { it.name.trim().lowercase() }
            .toSet()
        if (base.lowercase() !in taken) return base
        var suffix = 2
        while ("$base ($suffix)".lowercase() in taken) {
            suffix++
        }
        return "$base ($suffix)"
    }

    private fun persistContacts(context: Context, contacts: List<DirectContact>) {
        val array = JSONArray()
        contacts.forEach { c ->
            array.put(
                JSONObject()
                    .put("id", c.channelId)
                    .put("name", c.name)
                    .put("secret", c.pairSecret)
                    .put("url", c.serverUrl)
                    .put("token", c.peerFcmToken)
                    .put("fixed", c.isNameFixed)
            )
        }
        val encrypted = encryptWithKeystore(array.toString()) ?: return
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_BLOB, encrypted)
            .apply()
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getKey(KEYSTORE_ALIAS, null) as? SecretKey)?.let { return it }

        val keyGen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        val spec = KeyGenParameterSpec.Builder(
            KEYSTORE_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGen.init(spec)
        return keyGen.generateKey()
    }

    private fun encryptWithKeystore(plaintext: String): String? {
        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
            val iv = cipher.iv
            val encrypted = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
            val combined = ByteArray(iv.size + encrypted.size)
            System.arraycopy(iv, 0, combined, 0, iv.size)
            System.arraycopy(encrypted, 0, combined, iv.size, encrypted.size)
            Base64.encodeToString(combined, Base64.NO_WRAP)
        } catch (_: Exception) {
            null
        }
    }

    private fun decryptWithKeystore(encoded: String): String? {
        return try {
            val combined = Base64.decode(encoded, Base64.NO_WRAP)
            if (combined.size <= GCM_IV_LEN) return null
            val iv = combined.copyOfRange(0, GCM_IV_LEN)
            val ciphertext = combined.copyOfRange(GCM_IV_LEN, combined.size)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
            String(cipher.doFinal(ciphertext), Charsets.UTF_8)
        } catch (_: Exception) {
            null
        }
    }
}