package com.vocabapp.data.local

import java.security.MessageDigest

/**
 * 密码前置哈希工具
 * 在客户端对密码做 SHA-256 哈希后再传输，避免明文密码在网络中暴露。
 * 服务端收到哈希值后会再用 bcrypt 存储，实现双重保护。
 */
object PasswordHasher {

    /**
     * 对密码进行 SHA-256 哈希
     * @param password 原始密码
     * @return 64位十六进制哈希字符串
     */
    fun sha256(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
