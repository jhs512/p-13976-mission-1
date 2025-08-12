package com.back

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
fun main() {
    println("==명언 앱==")
    var lastId = 0

    while(true) {
        print("명언) ")
        val input = readlnOrNull()!!.trim()

        when(input) {
            "종료" -> {
                println("종료")
                return
            }
            "등록" -> {
                println("명언: ")
                val quote = readlnOrNull()!!.trim()
                print("작가 : ")
                val author = readlnOrNull()!!.trim()

                val id = ++lastId
                println("${id}번 명언이 등록되었습니다.")
            }
            else -> {
                println("알 수 없는 명령어입니다.")
            }
        }
    }

}