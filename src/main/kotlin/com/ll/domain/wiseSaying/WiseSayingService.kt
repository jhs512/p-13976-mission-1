package com.ll.domain.wiseSaying

class WiseSayingService {
    private val wiseSayingRepository = WiseSayingRepository()

    fun checkLastId(): Int {
        return wiseSayingRepository.findLastId()?.toIntOrNull() ?: 0
    }

    fun regitser(ct: Int, content: String, author: String) {

        if (content.isBlank() || author.isBlank()) {
            println("명언과 작가는 비워둘 수 없습니다.")
            return
        }
        wiseSayingRepository.saveWiseSayingToFile(ct, content, author)

    }
}