package com.back.homework1

fun main() {
    println("==명언앱==")
    var id=1;
    val wiseSayings = mutableListOf<WiseSaying>();
    while (true) {
        print("명령) ")

        val input = readlnOrNull()!!.trim()

        if (input == "종료")
            break
        else if (input == "등록") {
            print("명언 : ")
            val content = readlnOrNull()!!.trim()
            print("작가 : ")
            val author = readlnOrNull()!!.trim()
            println("${id}번 명언이 등록되었습니다.")

            wiseSayings.add(WiseSaying(id, content, author))
            id++

        }else if (input == "목록") {
            println("번호 / 작가 / 명언")

            println("-------------------")

            wiseSayings.forEach {
                println("${it.id} / ${it.author} / ${it.content}")
            }



        }
        }

    }
