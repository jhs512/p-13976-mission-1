package com.ll.domain.wiseSaying

class WiseSayingController {
    private val wiseSayingService = WiseSayingService()

    fun register() {
        print("명언 : ")
        val content = readlnOrNull() ?: ""
        print("작가 : ")
        val author = readlnOrNull() ?: ""

        val id = wiseSayingService.register(content, author)
        println("${id}번 명언이 등록되었습니다.")
    }

    fun list(params: Map<String, String> = emptyMap()) {
        val keywordType = params["keywordType"] ?: ""
        val keyword = params["keyword"] ?: ""
        val page = params["page"]?.toIntOrNull() ?: 1
        val isSearchMode = keywordType.isNotEmpty() && keyword.isNotEmpty()

        if (isSearchMode) {
            println("----------------------------------")
            println("검색 타입 : $keywordType")
            println("검색어 : $keyword")
        }

        println("----------------------------------")
        println("번호 / 작가 / 명언")
        println("----------------------")

        val result = if (isSearchMode) {
            wiseSayingService.search(keywordType, keyword, page)
        } else {
            wiseSayingService.getAll(page)
        }

        if (result.items.isEmpty()) {
            val message = if (isSearchMode) "검색 결과가 없습니다." else "등록된 명언이 없습니다."
            println(message)
        } else {
            result.items.forEach { println(it) }
        }

        if (result.totalItems > 0) {
            println("----------------------")
            val pageInfo = buildPageInfo(result.currentPage, result.totalPages)
            println("페이지 : $pageInfo")
        }
    }

    private fun buildPageInfo(currentPage: Int, totalPages: Int): String {
        val pages = mutableListOf<String>()

        for (page in 1..totalPages) {
            if (page == currentPage) {
                pages.add("[$page]")
            } else {
                pages.add(page.toString())
            }
        }

        return pages.joinToString(" / ")
    }

    fun update(idStr: String) {
        val id = idStr.toIntOrNull()

        if (id == null) {
            println("올바른 id를 입력해주세요.")
            return
        }

        val existingWiseSaying = wiseSayingService.findById(id)

        if (existingWiseSaying == null) {
            println("${id}번 명언은 존재하지 않습니다.")
            return
        }

        println("명언(기존) : ${existingWiseSaying.content}")
        print("명언 : ")
        val newContent = readlnOrNull() ?: ""

        println("작가(기존) : ${existingWiseSaying.author}")
        print("작가 : ")
        val newAuthor = readlnOrNull() ?: ""

        wiseSayingService.update(id, newContent, newAuthor)
        println("${id}번 명언이 수정되었습니다.")
    }

    fun delete(idStr: String) {
        val id = idStr.toIntOrNull()

        if (id == null) {
            println("올바른 id를 입력해주세요.")
            return
        }

        val deleted = wiseSayingService.delete(id)

        if (deleted) {
            println("${id}번 명언이 삭제되었습니다.")
        } else {
            println("${id}번 명언은 존재하지 않습니다.")
        }
    }

    fun build() {
        val success = wiseSayingService.buildDataFile()

        if (success) {
            println("data.json 파일의 내용이 갱신되었습니다.")
        } else {
            println("등록된 명언이 없습니다.")
        }
    }
}