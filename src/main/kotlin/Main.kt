package com.back

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
fun main() {
    println("==명언 앱==")

    while(true) {
        val input = readLine()?.trim()

        when(input) {
            "종료" -> {
                println("종료")
                return
            }
        }
    }

}