package com.domain.wiseSaying.repository

import com.domain.wiseSaying.entity.WiseSaying

class WiseSayingRepository {
    val wiseSayings = mutableListOf<WiseSaying>()
    var cnt = 0

    fun save(wiseSaying: WiseSaying): WiseSaying {
        if (wiseSaying.isNew()) {
            wiseSaying.id = ++cnt
            wiseSayings.add(wiseSaying)
        }

        return wiseSaying
    }

    fun isEmpty(): Boolean {
        return wiseSayings.isEmpty()
    }

    fun findAll(): List<WiseSaying> {
        return wiseSayings.reversed()
    }

    fun findById(id: Int): WiseSaying? {
        return wiseSayings.firstOrNull { it.id == id }
    }

    fun delete(wiseSaying: WiseSaying) {
        wiseSayings.remove(wiseSaying)
    }

    fun search(keywordType: String, keyword: String): List<WiseSaying> {
        return wiseSayings.filter { wiseSaying ->
            when (keywordType) {
                "content" -> wiseSaying.content.contains(keyword)
                "author" -> wiseSaying.author.contains(keyword)
                else -> false
            }
        }.reversed()
    }
}