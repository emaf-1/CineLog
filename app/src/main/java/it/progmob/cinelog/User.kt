package it.progmob.cinelog.model

data class User(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val role: String = "user",
    val createdAt: Long = 0L
)
