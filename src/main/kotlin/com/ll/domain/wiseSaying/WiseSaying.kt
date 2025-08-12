package com.ll.domain.wiseSaying

class WiseSaying (
    val id: Int,
    val content: String,
    val author: String
) {
    override fun toString(): String {
        return "$id / $author / $content"
    }
}