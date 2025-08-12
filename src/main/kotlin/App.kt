package com

class App {
    fun run() {
        val repository = WiseSayingRepository()
        val service = WiseSayingService(repository)
        val wiseSayingController = WiseSayingController(service)

        // 샘플 데이터 생성 (최초 실행시에만)
        service.generateSampleData()

        println("== 명언 앱 ==")

        while (true) {
            print("명령) ")
            val input = readln().trim()

            when {
                input == "종료" -> break
                input == "등록" -> wiseSayingController.actionWrite()
                input == "목록" -> wiseSayingController.actionList()
                input == "빌드" -> wiseSayingController.actionBuild()
                input.startsWith("목록?") -> {
                    val params = parseUrlParams(input)
                    val keywordType = params["keywordType"] ?: ""
                    val keyword = params["keyword"] ?: ""
                    val page = params["page"]?.toIntOrNull() ?: 1

                    if (keywordType.isNotEmpty() && keyword.isNotEmpty()) {
                        wiseSayingController.actionSearch(keywordType, keyword, page)
                    } else {
                        wiseSayingController.actionList(page)
                    }
                }
                input.startsWith("삭제?id=") -> {
                    val idStr = input.substringAfter("삭제?id=")
                    val id = idStr.toIntOrNull()
                    if (id != null) {
                        wiseSayingController.actionDelete(id)
                    } else {
                        println("올바른 ID를 입력해주세요.")
                    }
                }
                input.startsWith("수정?id=") -> {
                    val idStr = input.substringAfter("수정?id=")
                    val id = idStr.toIntOrNull()
                    if (id != null) {
                        wiseSayingController.actionModify(id)
                    } else {
                        println("올바른 ID를 입력해주세요.")
                    }
                }
                else -> println("알 수 없는 명령입니다.")
            }
        }
    }

    private fun parseUrlParams(input: String): Map<String, String> {
        val params = mutableMapOf<String, String>()

        if (input.contains("?")) {
            val queryString = input.substringAfter("?")
            queryString.split("&").forEach { param ->
                val keyValue = param.split("=", limit = 2)
                if (keyValue.size == 2) {
                    params[keyValue[0]] = keyValue[1]
                }
            }
        }

        return params
    }
}