package com.domain.wiseSaying.entity

data class WiseSaying(
    var content: String,
    var author: String
) {
    var id: Int = 0

    fun isNew(): Boolean {
        return id == 0
    }
}