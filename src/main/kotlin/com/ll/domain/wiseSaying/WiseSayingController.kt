package com.ll.domain.wiseSaying

class WiseSayingController {
    private val wiseSayingService = WiseSayingService()

     val ct = wiseSayingService.checkLastId() + 1

    fun register() {
        print("명언 : ")
        val content = readlnOrNull()!!.trim()
        print("작가 : ")
        val author = readlnOrNull()!!.trim()

        wiseSayingService.regitser(ct, content, author)

        println("$ct 번 명언이 등록되었습니다.")

    }

//    fun printList() {
//        println("== 명언 목록 ==")
//        println("번호 | 명언 | 작가")
//        println("---------------------")
//
//    }
}