package com.domain.wiseSaying.controller

import com.domain.Rq
import com.domain.wiseSaying.service.WiseSayingService
import java.util.Scanner

class WiseSayingController {

    fun register(scanner: Scanner) {
        print("명언 : ")
        val content = scanner.nextLine();
        print("작가 : ")
        val author = scanner.nextLine();

        val count = WiseSayingService.register(content, author)
        println("${count}번 명언이 등록되었습니다.")
    }

    fun getList(rq: Rq) {
        val map = WiseSayingService.getList(rq);

        val currentPageNumber : Int = rq.params.get("page")?.toString()?.toIntOrNull() ?: 1
        val totalPages = map.size

        println(" ---------------- ")
        println("번호 / 작가 / 명언")
        println(" ---------------- ")
        println("검색타입 : ${rq.params.get("keywordType")?.toString()}")
        println("검색어 : ${rq.params.get("keyword")?.toString()}")
        println(" ---------------- ")

        val pageList = map[currentPageNumber] ?: emptyList()
        if (pageList.isEmpty()) {
            println("해당 페이지에는 명언이 없습니다.")
        } else {
            for (item in pageList) {
                println("${item.id} / ${item.author} / ${item.content}")
            }
        }

        println(" ---------------- ")
        print("페이지 : ")
        for (i in 1..totalPages) {
            if (i == currentPageNumber) {
                print("[${i}] ")
            } else {
                print("${i} ")
            }
        }
        println("")
    }

    fun delete(rq: Rq) {
        val validationError = WiseSayingService.validateId(rq)

        if (validationError != null) {
            // 검증에 실패하면 오류 메시지를 출력하고 함수를 종료.
            println(validationError)
            return
        }

        // 검증을 통과한 경우에만 삭제 로직을 실행.
        val response = WiseSayingService.delete(rq)
        println(response)
    }

    fun modify(rq: Rq, scanner: Scanner) {
        val validationError = WiseSayingService.validateId(rq)

        if (validationError != null) {
            // 검증에 실패하면 오류 메시지를 출력하고 함수를 종료.
            println(validationError)
            return
        }

        WiseSayingService.findById(rq)?.let{ wiseSaying ->
            print("명언(기존) : ${wiseSaying.content}\n명언 : ")
            val newContent = scanner.nextLine().trim()
            print("작가(기존) : ${wiseSaying.author}\n작가 : ")
            val newAuthor = scanner.nextLine().trim()

            WiseSayingService.modify(rq, newContent, newAuthor)
        }
    }

    fun build() {
        WiseSayingService.build()
        println("data.json 파일의 내용이 갱신되었습니다.")
    }
}