package com.domain.wiseSaying.service

import com.domain.wiseSaying.entity.WiseSaying
import com.global.bean.SingletonScope

class WiseSayingService {
    private val wiseSayingRepository = SingletonScope.wiseSayingRepository

    fun write(content: String, author: String): WiseSaying {
        return wiseSayingRepository.save(WiseSaying(author, content))
    }

    fun isEmpty(): Boolean {
        return wiseSayingRepository.isEmpty()
    }

    fun findAll(): List<WiseSaying> {
        return wiseSayingRepository.findAll()
    }

    fun findbyId(id: Int): WiseSaying? {
        return wiseSayingRepository.findById(id)
    }

    fun delete(wiseSaying: WiseSaying) {
        wiseSayingRepository.delete(wiseSaying)
    }

    fun update(wiseSaying: WiseSaying, author: String, content: String) {
        wiseSaying.update(author, content)
        wiseSayingRepository.save(wiseSaying)
    }
}