package step1

import java.util.Scanner

fun main() {
    val scanner = Scanner(System.`in`)

    println("== 명언 앱 ==")

    while (true) {
        print("명령) ")
        val command = scanner.nextLine().trim()

        if (command == "종료") {
            break
        }
    }

    scanner.close()
}