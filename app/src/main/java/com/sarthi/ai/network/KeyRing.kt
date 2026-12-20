package com.sarthi.ai.network
import java.security.MessageDigest

class KeyRing(private val keys: List<String>) {
    private var active = 0
    fun ordered(): List<String> =
        if (keys.isEmpty()) emptyList()
        else keys.drop(active) + keys.take(active)
    fun markSuccess(key: String) {
        val i = keys.indexOf(key); if (i >= 0) active = i
    }
    val safeActiveId: String?
        get() {
            if (keys.isEmpty()) return null
            val digest = MessageDigest.getInstance("SHA-256").digest(keys[active].toByteArray())
            return "key-" + digest.take(3).joinToString("") { "%02x".format(it) }
        }
}
