package com.domain.wiseSaying.entity

data class WiseSaying (

    var author: String,
    var content: String
) {
    // var id: Int = 0
    var id: Int = 0

    fun update(author: String, content: String) {
        this.author = author
        this.content = content
    }

    fun isNew(): Boolean {
        return id == 0
    }

    // JSON 문자열로 변환하는 프로퍼티
    val jsonStr: String
        get() {
            return """
                {
                    "id": $id,
                    "content": "$content",
                    "author": "$author"
                }
            """.trimIndent()
        }
}