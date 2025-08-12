package com.back.homework1

import java.io.File

fun main() {
    println("== 명언 앱 ==")
    
    // DB 디렉토리 생성 (homework1 전용)
    val dbDir = File("db/homework1/wiseSaying")
    if (!dbDir.exists()) {
        dbDir.mkdirs()
    }
    
    // 마지막 ID 로드
    var nextId = loadLastIdNine() + 1
    
    // 기존 명언들 로드
    val wiseSayings = mutableListOf<WiseSaying>()
    loadAllWiseSayingsNine(wiseSayings)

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

                val wiseSaying = WiseSaying(nextId, content, author)
                wiseSayings.add(wiseSaying)
                
                // 파일에 저장
                saveWiseSayingNine(wiseSaying)
                saveLastIdNine(nextId)
                
                println("${nextId}번 명언이 등록되었습니다.")
                nextId++
            }

            "목록" -> {
                println("번호 / 작가 / 명언")
                println("----------------------")
                wiseSayings.reversed().forEach {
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
                    
                    // 파일에서 삭제
                    deleteWiseSayingNine(id)
                    
                    println("${id}번 명언이 삭제되었습니다.")
                } else {
                    println("${id}번 명언은 존재하지 않습니다.")
                }
            }

            "수정" -> {
                val id = rq.getParamValueAsInt("id", 0)
                if (id == 0) {
                    println("id를 입력해주세요. 예) 수정?id=1")
                    continue
                }

                val index = wiseSayings.indexOfFirst { it.id == id }
                if (index >= 0) {
                    val wiseSaying = wiseSayings[index]
                    println("명언(기존) : ${wiseSaying.content}")
                    print("명언 : ")
                    val newContent = readlnOrNull()?.trim().orEmpty()

                    println("작가(기존) : ${wiseSaying.author}")
                    print("작가 : ")
                    val newAuthor = readlnOrNull()?.trim().orEmpty()

                    val updatedWiseSaying = WiseSaying(id, newContent, newAuthor)
                    wiseSayings[index] = updatedWiseSaying
                    
                    // 파일에 저장
                    saveWiseSayingNine(updatedWiseSaying)
                } else {
                    println("${id}번 명언은 존재하지 않습니다.")
                }
            }

            else -> {
                println("알 수 없는 명령입니다. (등록/목록/삭제/수정/종료)")
            }
        }
    }
}

// 마지막 ID 로드
fun loadLastIdNine(): Int {
    val lastIdFile = File("db/homework1/wiseSaying/lastId.txt")
    return if (lastIdFile.exists()) {
        lastIdFile.readText().trim().toIntOrNull() ?: 0
    } else {
        0
    }
}

// 마지막 ID 저장
fun saveLastIdNine(id: Int) {
    val lastIdFile = File("db/homework1/wiseSaying/lastId.txt")
    lastIdFile.writeText(id.toString())
}

// 명언을 JSON 파일로 저장
fun saveWiseSayingNine(wiseSaying: WiseSaying) {
    val file = File("db/homework1/wiseSaying/${wiseSaying.id}.json")
    val json = """
{
  "id": ${wiseSaying.id},
  "content": "${wiseSaying.content}",
  "author": "${wiseSaying.author}"
}
    """.trimIndent()
    file.writeText(json)
}

// 명언 파일 삭제
fun deleteWiseSayingNine(id: Int) {
    val file = File("db/homework1/wiseSaying/${id}.json")
    if (file.exists()) {
        file.delete()
    }
}

// 모든 명언 파일 로드
fun loadAllWiseSayingsNine(wiseSayings: MutableList<WiseSaying>) {
    val dbDir = File("db/homework1/wiseSaying")
    if (!dbDir.exists()) return
    
    dbDir.listFiles { file ->
        file.extension == "json" && file.nameWithoutExtension.toIntOrNull() != null
    }?.forEach { file ->
        try {
            val content = file.readText()
            val wiseSaying = parseWiseSayingNine(content)
            if (wiseSaying != null) {
                wiseSayings.add(wiseSaying)
            }
        } catch (e: Exception) {
            println("파일 로드 오류: ${file.name}")
        }
    }
    
    // ID 순으로 정렬
    wiseSayings.sortBy { it.id }
}

// JSON 파싱 (간단한 구현)
fun parseWiseSayingNine(json: String): WiseSaying? {
    return try {
        val lines = json.lines()
        var id: Int? = null
        var content: String? = null
        var author: String? = null
        
        for (line in lines) {
            val trimmed = line.trim()
            when {
                trimmed.startsWith("\"id\":") -> {
                    id = trimmed.substringAfter(":").replace(",", "").trim().toIntOrNull()
                }
                trimmed.startsWith("\"content\":") -> {
                    content = trimmed.substringAfter(":").replace(",", "").trim()
                        .removeSurrounding("\"")
                }
                trimmed.startsWith("\"author\":") -> {
                    author = trimmed.substringAfter(":").replace(",", "").trim()
                        .removeSurrounding("\"")
                }
            }
        }
        
        if (id != null && content != null && author != null) {
            WiseSaying(id, content, author)
        } else null
    } catch (e: Exception) {
        null
    }
}
