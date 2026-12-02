package ru.tisbi.auraspa.data

import java.security.MessageDigest

/**
 * Пароли в базе не хранятся открытым текстом: SHA-256 от пароля и соли приложения.
 * Для курсовой этого достаточно, чтобы пароль нельзя было прочитать из файла БД.
 */
object PasswordHasher {
    private const val SALT = "auraspa-v1"

    fun hash(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest((password + SALT).toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
