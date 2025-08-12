package com.ll.domain.wiseSaying

class App {
    private val wiseSayingController = WiseSayingController()

    fun run() {
        println("== 명언 앱 ==")

        while (true) {
            print("명령) ")
            val input = readlnOrNull()?.trim() ?: continue

            when {
                input == "등록" -> wiseSayingController.register()
                input == "목록" -> wiseSayingController.list()
                input.startsWith("목록?") -> {
                    val params = parseQueryString(input.substring("목록?".length))
                    wiseSayingController.list(params)
                }
                input.startsWith("수정?id=") -> {
                    val idStr = input.substring("수정?id=".length)
                    wiseSayingController.update(idStr)
                }
                input.startsWith("삭제?id=") -> {
                    val idStr = input.substring("삭제?id=".length)
                    wiseSayingController.delete(idStr)
                }
                input == "빌드" -> wiseSayingController.build()
                input == "종료" -> break
                else -> println("알 수 없는 명령입니다.")
            }
        }
    }

    private fun parseQueryString(queryString: String): Map<String, String> {
        val params = mutableMapOf<String, String>()

        queryString.split("&").forEach { param ->
            val parts = param.split("=", limit = 2)
            if (parts.size == 2) {
                val key = parts[0].trim()
                val value = parts[1].trim()
                params[key] = value
            }
        }

        return params
    }
}