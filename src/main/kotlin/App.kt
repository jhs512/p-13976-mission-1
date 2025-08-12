package com

import com.domain.wiseSaying.controller.WiseSayingController

class App {
    fun run() {
        println("== 명언 앱 ==")
        val wiseSayingController = WiseSayingController()

        while(true) {
            print("명령) ")

            var input = readlnOrNull()!!
            var targetId: Int? = null

            if ("?id=" in input) {
                targetId = input.substringAfter("=").toIntOrNull()
                input = input.substringBefore("?")
            }

            val command = if (input.contains("?")) {
                input.substringBefore("?")
            } else {
                input
            }

            when(command) {
                "종료" -> {
                    return
                }
                "등록" -> wiseSayingController.actionWrite()
                "목록" -> wiseSayingController.actionList(input)
                "삭제" -> wiseSayingController.actionDelete(targetId!!)
                "수정" -> wiseSayingController.actionModify(targetId!!)
            }
        }
    }
}