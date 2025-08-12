package step7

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

        when {
            command == "종료" -> {
                break
            }
            command == "등록" -> {
                print("명언 : ")
                val content = scanner.nextLine().trim()
                print("작가 : ")
                val author = scanner.nextLine().trim()
                lastId++
                wiseSayings.add(WiseSaying(lastId, content, author))
                println("${lastId}번 명언이 등록되었습니다.")
            }
            command == "목록" -> {
                println("번호 / 작가 / 명언")
                println("----------------------")
                for (wiseSaying in wiseSayings.reversed()) {
                    println("${wiseSaying.id} / ${wiseSaying.author} / ${wiseSaying.content}")
                }
            }
            command.startsWith("삭제?id=") -> {
                val id = command.split("=")[1].toIntOrNull()
                if (id == null) {
                    println("잘못된 형식의 명령어입니다.")
                    continue
                }
                val wiseSayingToRemove = wiseSayings.find { it.id == id }
                if (wiseSayingToRemove == null) {
                    println("${id}번 명언은 존재하지 않습니다.")
                } else {
                    wiseSayings.remove(wiseSayingToRemove)
                    println("${id}번 명언이 삭제되었습니다.")
                }
            }
        }
    }

    scanner.close()
}