package com.domain.wiseSaying.service

import com.domain.Rq
import com.domain.wiseSaying.entity.WiseSaying
import com.domain.wiseSaying.repository.WiseSayingRepository
import com.domain.wiseSaying.service.WiseSayingService.wiseSayingRepository

object WiseSayingService {
    val wiseSayingRepository = WiseSayingRepository()

    var count : Int = 0

    fun clear() {
        wiseSayingRepository.clear()
        count = 0
    }

    fun register(content: String, author: String): Int {
        count++

        val wiseSaying = WiseSaying(count, author, content)

        wiseSayingRepository.save(wiseSaying)
        wiseSayingRepository.saveFile(wiseSaying)
        wiseSayingRepository.saveLastId(count)
        return count
    }

    fun getList(rq: Rq) : Map<Int, List<WiseSaying>> {
        var list: List<WiseSaying> = if (rq.params.containsKey("keywordType") == true) {
            val keywordType = rq.params["keywordType"]?.toString() ?: ""
            val keyword = rq.params["keyword"]?.toString() ?: ""
            wiseSayingRepository.findAllByKeyword(keywordType, keyword)
        } else {
            wiseSayingRepository.findAll()
        }

        val reversedList = list.reversed()

        val map = mutableMapOf<Int, List<WiseSaying>>()
        val pageSize = 5

        reversedList.chunked(pageSize).forEachIndexed { index, pageList ->
            map[index + 1] = pageList // 페이지 번호는 1부터 시작
        }

        return map;
    }

    fun delete(rq: Rq) : String {
        val validationError = validateId(rq)

        if (validationError != null) {
            return validationError
        }

        val id = rq.id
        if (id != null) {
            wiseSayingRepository.deleteById(id)
            return "${id}번 명언이 삭제되었습니다."
        }

        return "명언 삭제에 실패했습니다."
    }

    fun modify(rq: Rq, content: String, author: String) {
        val validationError = validateId(rq)

        if (validationError != null) {
            return
        }

        val id = rq.id
        if (id != null) {
            val wiseSaying = WiseSaying(id, author, content)
            wiseSayingRepository.save(wiseSaying)
            wiseSayingRepository.saveFile(wiseSaying)
        }
    }

    fun validateId(rq: Rq) : String? {
        val id = rq.id

        if (id == null) {
            return "유효하지 않은 id입니다."
        }

        if (wiseSayingRepository.findById(id) == null) {
            return "${id}번 명언은 존재하지 않습니다."
        }

        return null
    }

    fun findById(rq: Rq) : WiseSaying? {
        val id = rq.id
        if (id != null) {
            return wiseSayingRepository.findById(id)
        }

        return null
    }

    fun build() {
        wiseSayingRepository.build()
    }
}