package com.back

class App {
    fun run() {
        println("==명언 앱==")
        var lastId = 0
        val wiseSayings = mutableListOf<WiseSaying>();

        while(true) {
            print("명령) ")
            val input = readlnOrNull()!!.trim()
            val rq = Rq(input)

            when(rq.action) {
                "종료" -> {
                    println("종료")
                    break;
                }
                "등록" -> {
                    println("명언: ")
                    val quote = readlnOrNull()!!.trim()
                    print("작가 : ")
                    val author = readlnOrNull()!!.trim()

                    val id = ++lastId

                    wiseSayings.add(WiseSaying(id, quote, author))

                    println("${id}번 명언이 등록되었습니다.")
                }
                "목록" -> {
                    if (wiseSayings.isEmpty()) {
                        println("등록된 명언이 없습니다.")
                        continue
                    } else {
                        println("번호 / 명언 / 작가")
                        println("----------------------")
                        for (wiseSaying in wiseSayings) {
                            println("${wiseSaying.id} / ${wiseSaying.quote} / ${wiseSaying.author}")
                        }
                    }
                }
                "삭제" -> {
                    val id = rq.getParamValueAsInt("id", 0)

                    if (id == 0) {
                        println("id를 정확히 입력해주세요.")
                        continue
                    }

                    wiseSayings.removeIf { it.id == id }

                    println("${id}번 명언을 삭제하였습니다.")
                }
                else -> {
                    println("알 수 없는 명령어입니다.")
                }
            }
        }
    }
}