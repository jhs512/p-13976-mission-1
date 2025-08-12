package com.domain.wiseSaying.controller

import com.domain.wiseSaying.service.WiseSayingService

class WiseSayingController {
    private val wiseSayingService = WiseSayingService()

    fun actionWrite() {
        print("명언 : ")
        val content = readlnOrNull()
        print("작가 : ")
        val author = readlnOrNull()

        val ws = wiseSayingService.write(content!!, author!!)
        println("${ws.id}번 명언이 등록되었습니다.")
    }

    fun actionList(command: String = "목록") {
        val params = parseParams(command)
        val keywordType = params["keywordType"]
        val keyword = params["keyword"]

        if (keywordType != null && keyword != null) {
            println("----------------------")
            println("검색타입 : $keywordType")
            println("검색어 : $keyword")
            println("----------------------")
        }

        val wiseSayings = if (keywordType != null && keyword != null) {
            wiseSayingService.search(keywordType, keyword)
        } else {
            wiseSayingService.findAll()
        }

        if (wiseSayings.isEmpty()) {
            if (keywordType != null && keyword != null) {
                println("검색 결과가 없습니다.")
            } else {
                println("등록된 명언이 없습니다.")
            }
            return
        }

        println("번호 / 작가 / 명언")
        println("----------------------")
        wiseSayings.forEach {
            println("${it.id} / ${it.author} / ${it.content}")
        }
    }

    fun actionDelete(targetId: Int) {
        val ws = wiseSayingService.findById(targetId)

        if (ws == null) {
            println("${targetId}번 명언은 존재하지 않습니다.")
            return
        }

        wiseSayingService.delete(ws)

        println("${targetId}번 명언을 삭제하였습니다.")
    }

    fun actionModify(targetId: Int) {
        val ws = wiseSayingService.findById(targetId)

        if (ws == null) {
            println("${targetId}번 명언은 존재하지 않습니다.")
            return
        }

        println("명언(기존) : ${ws.content}")
        print("명언 : ")
        val content = readlnOrNull()!!.trim()
        println("작가(기존) : ${ws.author}")
        print("작가 : ")
        val author = readlnOrNull()!!.trim()

        wiseSayingService.modify(ws, content, author)
    }

    private fun parseParams(command: String): Map<String, String> {
        val params = mutableMapOf<String, String>()

        if (command.contains("?")) {
            val queryString = command.split("?")[1]
            val pairs = queryString.split("&")

            for (pair in pairs) {
                val keyValue = pair.split("=")
                if (keyValue.size == 2) {
                    params[keyValue[0]] = keyValue[1]
                }
            }
        }

        return params
    }
}