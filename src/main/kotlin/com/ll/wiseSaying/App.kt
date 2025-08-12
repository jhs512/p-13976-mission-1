package com.ll.wiseSaying

import java.util.Scanner

class App(private val controller: WiseSayingController, private val scanner: Scanner) {
    fun run() {
        println("== 명언 앱 ==")
        while (true) {
            print("명령) ")
            val command = scanner.nextLine().trim()
            when {
                command == "종료" -> return
                command == "등록" -> controller.register()
                command == "목록" -> controller.list()
                command.startsWith("삭제?id=") -> controller.delete(command)
                command.startsWith("수정?id=") -> controller.update(command)
                command.startsWith("목록?") -> controller.search(command)
                command.startsWith("목록?page=") -> handlePaging(command)
                command == "빌드" -> controller.build()
                command == "샘플데이터" -> controller.createSampleData()
                else -> println("알 수 없는 명령어입니다.")
            }
        }
    }

    private fun handlePaging(command: String) {
        try {
            val parts = command.split("=")
            if (parts.size != 2) { println("잘못된 페이징 명령어입니다."); return }
            val page = parts[1].toInt()
            controller.listWithPaging(page, null, null)
        } catch (e: NumberFormatException) { println("잘못된 페이지 번호입니다.") }
    }
}