package com.ll

fun main() {
    var wiseSayingList = mutableListOf<Pair<String, String>>()
    println("== 명언 앱 ==")

    while (true) {
        print("명령) ")
        val input = readlnOrNull()!!.trim()

        when (input) {
            "등록" -> {
                print("명언 : ")
                val content = readlnOrNull()!!.trim()

                print("작가 : ")
                val author = readlnOrNull()!!.trim()

                wiseSayingList.add(content to author)
                println("${wiseSayingList.size}번 명언이 등록되었습니다.")
            }

            "목록" -> {
                if (wiseSayingList.isEmpty()) {
                    println("등록된 명언이 없습니다.")
                } else {
                    println("번호 / 작가 / 명언")
                    println("----------------------")
                    for ((index, pair) in wiseSayingList.asReversed().withIndex()) {
                        val (wiseSaying, author) = pair
                        val displayIndex = wiseSayingList.size - index
                        println("$displayIndex / $author / $wiseSaying")
                    }
                }
            }

            "종료" -> break
            else -> println("알 수 없는 명령어입니다.")
        }
    }
}