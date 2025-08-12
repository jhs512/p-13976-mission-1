package com.ll.wiseSaying

import java.util.Scanner

class WiseSayingController(private val service: WiseSayingService, private val scanner: Scanner) {
    fun register() {
        print("명언 : ")
        val content = scanner.nextLine().trim()
        print("작가 : ")
        val author = scanner.nextLine().trim()
        try {
            val ws = service.register(content, author)
            println("${ws.id}번 명언이 등록되었습니다.")
        } catch (e: IllegalArgumentException) { println(e.message) }
    }

    fun list() { listWithPaging(1, null, null) }

    fun listWithPaging(page: Int, keywordType: String?, keyword: String?) {
        val data = if (keywordType != null && keyword != null) service.listWithPaging(page, 5, keywordType, keyword) else service.listWithPaging(page, 5, null, null)
        val totalPages = if (keywordType != null && keyword != null) service.getTotalPages(5, keywordType, keyword) else service.getTotalPages(5, null, null)
        if (keywordType != null && keyword != null) {
            println("----------------------")
            println("검색타입 : $keywordType")
            println("검색어 : $keyword")
            println("----------------------")
        }
        println("번호 / 작가 / 명언")
        println("----------------------")
        data.forEach { println("${it.id} / ${it.author} / ${it.content}") }
        if (totalPages > 1) {
            println("----------------------")
            print("페이지 : ")
            for (i in 1..totalPages) print(if (i == page) "[${i}] " else "$i ")
            println()
        }
    }

    fun delete(command: String) {
        try {
            val parts = command.split("=")
            if (parts.size != 2) { println("잘못된 명령어입니다. 삭제?id=번호 형태로 입력해주세요."); return }
            val id = parts[1].toLong()
            if (service.delete(id)) println("${id}번 명언이 삭제되었습니다.") else println("${id}번 명언은 존재하지 않습니다.")
        } catch (e: NumberFormatException) { println("잘못된 번호입니다.") }
    }

    fun update(command: String) {
        try {
            val parts = command.split("=")
            if (parts.size != 2) { println("잘못된 명령어입니다. 수정?id=번호 형태로 입력해주세요."); return }
            val id = parts[1].toLong()
            val ws = service.findById(id) ?: run { println("${id}번 명언은 존재하지 않습니다."); return }
            println("명언(기존) : ${ws.content}")
            print("명언 : ")
            val content = scanner.nextLine().trim()
            println("작가(기존) : ${ws.author}")
            print("작가 : ")
            val author = scanner.nextLine().trim()
            try {
                service.update(id, content, author)
                println("명언이 수정되었습니다.")
            } catch (e: IllegalArgumentException) { println(e.message) }
        } catch (e: NumberFormatException) { println("잘못된 번호입니다.") }
    }

    fun search(command: String) {
        try {
            val parts = command.split("?")
            if (parts.size != 2) { println("잘못된 검색 명령어입니다."); return }
            val params = parts[1].split("&")
            var keywordType: String? = null
            var keyword: String? = null
            for (p in params) {
                val kv = p.split("=")
                if (kv.size == 2) {
                    if (kv[0] == "keywordType") keywordType = kv[1]
                    else if (kv[0] == "keyword") keyword = kv[1]
                }
            }
            if (keywordType == null || keyword == null) { println("검색 타입과 검색어를 모두 입력해주세요."); return }
            listWithPaging(1, keywordType, keyword)
        } catch (e: Exception) { println("검색 중 오류가 발생했습니다.") }
    }

    fun build() { service.buildDataJson(); println("data.json 파일의 내용이 갱신되었습니다.") }
    fun createSampleData() { service.createSampleData(); println("샘플 데이터가 생성되었습니다.") }
}