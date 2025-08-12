package com

class WiseSayingController(private val service: WiseSayingService) {

    fun actionWrite() {
        print("명언 : ")
        val content = readln().trim()

        print("작가 : ")
        val author = readln().trim()

        val id = service.register(content, author)
        println("${id}번 명언이 등록되었습니다.")
    }

    fun actionList(page: Int = 1) {
        val pagedResult = service.findAllPaged(page)

        println("번호 / 작가 / 명언")
        println("----------------------")
        pagedResult.items.forEach { wiseSaying ->
            println("${wiseSaying.id} / ${wiseSaying.author} / ${wiseSaying.content}")
        }
        println("----------------------")
        printPageInfo(pagedResult.currentPage, pagedResult.totalPages)
    }

    fun actionSearch(keywordType: String, keyword: String, page: Int = 1) {
        val pagedResult = service.searchPaged(keywordType, keyword, page)

        println("----------------------")
        println("검색타입 : $keywordType")
        println("검색어 : $keyword")
        println("----------------------")

        println("번호 / 작가 / 명언")
        println("----------------------")
        pagedResult.items.forEach { wiseSaying ->
            println("${wiseSaying.id} / ${wiseSaying.author} / ${wiseSaying.content}")
        }
        println("----------------------")
        printPageInfo(pagedResult.currentPage, pagedResult.totalPages)
    }

    private fun printPageInfo(currentPage: Int, totalPages: Int) {
        val pageInfo = buildString {
            append("페이지 : ")
            for (i in 1..totalPages) {
                if (i == currentPage) {
                    append("[$i]")
                } else {
                    append("$i")
                }
                if (i < totalPages) {
                    append(" / ")
                }
            }
        }
        println(pageInfo)
    }

    fun actionDelete(id: Int) {
        val deleted = service.delete(id)
        if (deleted) {
            println("${id}번 명언이 삭제되었습니다.")
        } else {
            println("${id}번 명언은 존재하지 않습니다.")
        }
    }

    fun actionModify(id: Int) {
        val wiseSaying = service.findById(id)
        if (wiseSaying != null) {
            println("명언(기존) : ${wiseSaying.content}")
            print("명언 : ")
            val newContent = readln().trim()

            println("작가(기존) : ${wiseSaying.author}")
            print("작가 : ")
            val newAuthor = readln().trim()

            service.modify(id, newContent, newAuthor)
        } else {
            println("${id}번 명언은 존재하지 않습니다.")
        }
    }

    fun actionBuild() {
        val success = service.build()
        if (success) {
            println("data.json 파일의 내용이 갱신되었습니다.")
        } else {
            println("data.json 파일 생성에 실패했습니다.")
        }
    }
}