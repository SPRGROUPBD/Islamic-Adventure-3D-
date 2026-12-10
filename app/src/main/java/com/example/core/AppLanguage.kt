package com.example.core

enum class AppLanguage(val code: String, val displayName: String) {
    EN("en", "English"),
    BN("bn", "বাংলা")
}

data class LocalizedText(
    val en: String,
    val bn: String
) {
    fun get(language: AppLanguage): String = when (language) {
        AppLanguage.EN -> en
        AppLanguage.BN -> bn
    }
}

fun tr(language: AppLanguage, en: String, bn: String): String =
    if (language == AppLanguage.BN) bn else en
