package it.progmob.cinelog.model
data class Review(
    val id: String = "",
    val contentId: String = "",
    val contentTitle: String = "",
    val userId: String = "",
    val userDisplayName: String = "",
    val kind: String = "u",
    val rating: Int = 0,
    val text: String = "",
    val reported: Boolean = false,
    val hidden: Boolean = false,
    val createdAt: Long = 0L
)