package com.back.homework1

fun main() {
    println("==명언앱==")
    var nextId = 1
    val wiseSayings = mutableListOf<WiseSaying>()

    while (true) {
        print("명령) ")
        val input = readlnOrNull()?.trim().orEmpty()
        if (input.isBlank()) continue

        val rq = Rq(input)

        when (rq.action) {
            "종료" -> break

            "등록" -> {
                print("명언 : ")
                val content = readlnOrNull()?.trim().orEmpty()
                print("작가 : ")
                val author = readlnOrNull()?.trim().orEmpty()

                wiseSayings.add(WiseSaying(nextId, content, author))
                println("${nextId}번 명언이 등록되었습니다.")
                nextId++
            }

            "목록" -> {
                println("번호 / 작가 / 명언")
                println("-------------------")
                wiseSayings.forEach {
                    println("${it.id} / ${it.author} / ${it.content}")
                }
            }

            "삭제" -> {
                val id = rq.getParamValueAsInt("id", 0)
                if (id == 0) {
                    println("id를 입력해주세요. 예) 삭제?id=1")
                    continue
                }

                val index = wiseSayings.indexOfFirst { it.id == id }
                if (index >= 0) {
                    wiseSayings.removeAt(index)
                    println("${id}번 명언이 삭제되었습니다.")
                } else {
                    println("${id}번 명언은 존재하지 않습니다.")
                }
            }

            else -> {
                println("알 수 없는 명령입니다. (등록/목록/삭제/종료)")
            }
        }
    }
}
