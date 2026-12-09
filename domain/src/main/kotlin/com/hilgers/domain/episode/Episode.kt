package com.hilgers.domain.episode

import java.time.LocalDate

data class Episode(
    val id: String,
    val name: String,
    val airDate: LocalDate?,
    val code: String,
    val characterIds: List<String>,
)
