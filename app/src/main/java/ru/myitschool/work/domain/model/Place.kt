package ru.myitschool.work.domain.model

data class Place(
    val id: Int,
    val name: String,
    val isAvailable: Boolean = true
)