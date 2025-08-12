package step4

import java.util.Scanner

data class WiseSaying(
    var id: Int,
    var content: String,
    var author: String
)

fun main() {
    val scanner = Scanner(System.`in`)
    val wiseSayings = mutableListOf<WiseSaying>()
    var lastId = 0

    println("== 명언 앱 ==")

    while (true) {
        print("명령) ")
        val command = scanner.nextLine().trim()

        when (command) {
            "종료" -> {
                break
            }
            "등록" -> {
                print("명언 : ")
                val content = scanner.nextLine().trim()
                print("작가 : ")
                val author = scanner.nextLine().trim()
                lastId++
                wiseSayings.add(WiseSaying(lastId, content, author))
                println("${lastId}번 명언이 등록되었습니다.")
            }
        }
    }

    scanner.close()
}