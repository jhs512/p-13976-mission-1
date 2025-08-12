package com.ll

import com.ll.domain.wiseSaying.WiseSaying
import com.ll.domain.wiseSaying.WiseSayingController
import com.ll.domain.wiseSaying.WiseSayingService
import com.ll.global.rq.Rq
import java.io.File

class App {





    fun run() {
        val wiseSayingController = WiseSayingController()
        val wiseSayingService = WiseSayingService()

        var wiseSaying = mutableListOf<WiseSaying>()
        var ct = wiseSayingService.checkLastId() + 1

            println("== 명언 앱 ==")
        while (true) {
            print("명령) ")
            val input = readlnOrNull()?.trim() ?: ""
            val rq = Rq(input)

            if ("종료" == rq.action)
                break

            if ("등록" == rq.action) {
                wiseSayingController.register(rq.action)
            }

            if ("목록" == rq.action) {
                println("번호 / 명언 / 작가")
                println("----------------------")
                val dir = File("db/wiseSaying")
                if (!dir.exists() || !dir.isDirectory) continue
                val files = dir.listFiles()?.filter { it.isFile && it.extension == "json" } ?: emptyList()

                try {
                    val lines = files.map { it.readText() }
                    wiseSaying = lines.mapIndexed { index, line ->
                        val id = Regex("\"id\"\\s*:\\s*(\\d+)").find(line)?.groupValues?.get(1)?.toInt() ?: 0
                        val content = Regex("\"content\"\\s*:\\s*\"(.*?)\"").find(line)?.groupValues?.get(1) ?: ""
                        val author = Regex("\"author\"\\s*:\\s*\"(.*?)\"").find(line)?.groupValues?.get(1) ?: ""
                        WiseSaying(id, content, author)
                    }.toMutableList()
                } catch (e: Exception) {
                    println("오류가 발생했습니다: ${e.message}")
                    continue
                }
                for (i in wiseSaying.indices.reversed())
                    println("${wiseSaying[i].id} / ${wiseSaying[i].content} / ${wiseSaying[i].author}")
            }

            if ("삭제" == rq.action) {
                var id = rq.getParamValueAsInt("id", 0)

                if (id == 0)
                    continue
                println("${id}번 명언이 삭제되었습니다.")
                wiseSaying.removeIf { it.id == id }

                var file = File("db/wiseSaying/${id}.json")
                if (file.exists()) {
                    file.delete()

                    if (id == ct - 1) {
                        while (!file.exists() && ct > 0) {
                            id--
                            file = File("db/wiseSaying/${id}.json")

                        }
                        file = File("db/wiseSaying/lastId.txt")
                        file.writeText(id.toString())
                    }
                }


            }

            if ("수정" == rq.action) {
                print("명령)")
                val id = rq.getParamValueAsInt("id", 0)
                if (id == 0)
                    continue
                val wiseSaying = wiseSaying.find { it.id == id }
                if (wiseSaying == null) {
                    println("${id} 번 명언은 존재하지 않습니다.")
                } else {
                    println("명언(기존) : ${wiseSaying.content}")
                    print("명언 : ")
                    val content = readlnOrNull()!!.trim()

                    println("작가(기존) : ${wiseSaying.author}")
                    print("작가 : ")
                    val author = readlnOrNull()!!.trim()

                    wiseSaying.content = content
                    wiseSaying.author = author
                    println("${id} 번 명언이 수정되었습니다.")

                    saveWiseSayingToFile(id, content, author)
                }
            }

            if ("빌드" == rq.action) {
                val dir = File("db/wiseSaying")
                val files = dir.listFiles()?.filter { it.isFile && it.extension == "json" } ?: emptyList()
                try {
                    val lines = files.map { it.readText() }
                    wiseSaying = lines.mapIndexed { index, line ->
                        val id = Regex("\"id\"\\s*:\\s*(\\d+)").find(line)?.groupValues?.get(1)?.toInt() ?: 0
                        val content = Regex("\"content\"\\s*:\\s*\"(.*?)\"").find(line)?.groupValues?.get(1) ?: ""
                        val author = Regex("\"author\"\\s*:\\s*\"(.*?)\"").find(line)?.groupValues?.get(1) ?: ""
                        WiseSaying(id, content, author)
                    }.toMutableList()
                } catch (e: Exception) {
                    println("오류가 발생했습니다: ${e.message}")
                    continue
                }

                val jsonContent = wiseSaying.joinToString(separator = ",\n", prefix = "[\n", postfix = "\n]") {
                    """
             {
                 "id" : ${it.id},
                 "content" : "${it.content}",
                 "author" : "${it.author}"
             }
            """.trimMargin()
                }
                val dataFile = File("db/wiseSaying/data.json")
                dataFile.parentFile.mkdirs()
                dataFile.writeText(jsonContent)
                println("data.json 파일의 내용이 갱신되었습니다.")

            }
        }
    }
}