package com.hilgers.domain.character

data class Character(
    val id: String,
    val name: String,
    val episodeCount: Int,
    val imageUrl: String? = null,
    val species: String? = null,
    val status: String? = null,
    val originName: String? = null,
)
