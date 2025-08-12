package com.ll.domain.wiseSaying

class WiseSayingRepository {

    fun findLastId(): String? {
        val file = java.io.File("db/wiseSaying/lastId.txt")
        return if (file.exists()) {
            file.readText().trim()
        } else {
            null
        }
    }

    fun saveWiseSayingToFile(id: Int, content: String, author: String) {
        val json = """
        {
            "id": $id,
            "content": "$content",
            "author": "$author"
        }
        """.trimIndent()
        val file = java.io.File("db/wiseSaying/${id}.json")
        file.parentFile.mkdirs()
        file.writeText(json)

        val lastIdFile = java.io.File("db/wiseSaying/lastId.txt")
        lastIdFile.parentFile.mkdirs()
        lastIdFile.writeText(id.toString())
    }
}