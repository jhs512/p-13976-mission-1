package com.ll.wiseSaying

class WiseSayingController(private val service: WiseSayingService) {

    fun handle(rq: Rq) {
        when (rq.command) {
            "등록" -> {
                print("명언 : ")
                val content = readLine()?.trim() ?: return
                print("작가 : ")
                val author = readLine()?.trim() ?: return

                val id = service.register(content, author)
                println("${id}번 명언이 등록되었습니다.")
            }

            "목록" -> {
                println(
                    """
                        번호 / 작가 / 명언
                        ----------------------
                        """.trimIndent() // 들여쓰기
                )

                val wiseSayings = service.getAll()
                wiseSayings.forEach {
                    println("${it.id} / ${it.author} / ${it.content}")
                }
            }

            "삭제" -> {
                val id = rq.getParamInt("id") ?: 0
                if (id == 0) {
                    println("삭제할 명언의 ID를 입력해주세요. 예) 삭제?id=1")
                    return
                }

                val isDeleted = service.delete(id)
                if (isDeleted) {
                    println("${id}번 명언이 삭제되었습니다.")
                } else {
                    println("${id}번 명언은 존재하지 않습니다.")
                }
            }

            "수정" -> {
                val id = rq.getParamInt("id") ?: 0
                if (id == 0) {
                    println("수정할 명언의 ID를 입력해주세요. 예) 수정?id=1")
                    return
                }

                val wiseSaying = service.findById(id)
                if (wiseSaying == null) {
                    println("${id}번 명언은 존재하지 않습니다.")
                    return
                }

                println("명언(기존) : ${wiseSaying.content}")
                print("명언 : ")
                val content = readLine()?.trim() ?: return

                println("작가(기존) : ${wiseSaying.author}")
                print("작가 : ")
                val author = readLine()?.trim() ?: return

                val isUpdated = service.update(id, content, author)

                if (isUpdated) {
                    println("${wiseSaying.id}번 명언이 수정되었습니다.")
                } else{
                    println("수정에 실패했습니다.")
                }
            }

            "빌드" -> {
                service.saveAllDataJson()
                println("data.json 파일의 내용이 갱신되었습니다.")
            }

            "종료" -> {
                println("명언 앱을 종료합니다.")
                return
            }

            else -> {
                println("알 수 없는 명령어입니다. 다시 시도해주세요.")
            }
        }
    }

}
