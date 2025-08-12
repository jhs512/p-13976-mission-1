package com.back.homework1

import java.io.File

fun main() {
    println("== 명언 앱 ==")
    
    // DB 디렉토리 생성 (homework1 전용)
    val dbDir = File("db/homework1/wiseSaying2")
    if (!dbDir.exists()) {
        dbDir.mkdirs()
    }
    
    // 마지막 ID 로드
    var nextId = loadLastIdTenHw1() + 1
    
    // 메모리에서만 관리 (개별 JSON 파일 생성 안함)
    val wiseSayings = mutableListOf<WiseSaying>()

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
                
                // lastId만 저장 (개별 JSON 파일은 생성 안함)
                saveLastIdTenHw1(nextId)
                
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

                    wiseSayings[index] = WiseSaying(id, newContent, newAuthor)
                } else {
                    println("${id}번 명언은 존재하지 않습니다.")
                }
            }

            "빌드" -> {
                buildDataJsonHw1(wiseSayings)
                println("data.json 파일의 내용이 갱신되었습니다.")
            }

            else -> {
                println("알 수 없는 명령입니다. (등록/목록/삭제/수정/빌드/종료)")
            }
        }
    }
}

// 마지막 ID 로드 (homework1 ten 전용)
fun loadLastIdTenHw1(): Int {
    val lastIdFile = File("db/homework1/wiseSaying2/lastId.txt")
    return if (lastIdFile.exists()) {
        lastIdFile.readText().trim().toIntOrNull() ?: 0
    } else {
        0
    }
}

// 마지막 ID 저장 (homework1 ten 전용)
fun saveLastIdTenHw1(id: Int) {
    val dbDir = File("db/homework1/wiseSaying2")
    if (!dbDir.exists()) {
        dbDir.mkdirs()
    }
    val lastIdFile = File("db/homework1/wiseSaying2/lastId.txt")
    lastIdFile.writeText(id.toString())
}

// data.json 빌드 함수 (homework1 전용)
fun buildDataJsonHw1(wiseSayings: List<WiseSaying>) {
    val dbDir = File("db/homework1/wiseSaying2")
    if (!dbDir.exists()) {
        dbDir.mkdirs()
    }
    val dataFile = File("db/homework1/wiseSaying2/data.json")
    
    if (wiseSayings.isEmpty()) {
        dataFile.writeText("[]")
        return
    }
    
    val jsonBuilder = StringBuilder()
    jsonBuilder.append("[\n")
    
    wiseSayings.forEachIndexed { index, wiseSaying ->
        jsonBuilder.append("  {\n")
        jsonBuilder.append("    \"id\": ${wiseSaying.id},\n")
        jsonBuilder.append("    \"content\": \"${wiseSaying.content}\",\n")
        jsonBuilder.append("    \"author\": \"${wiseSaying.author}\"\n")
        jsonBuilder.append("  }")
        
        // 마지막 요소가 아니면 쉼표 추가
        if (index < wiseSayings.size - 1) {
            jsonBuilder.append(",")
        }
        jsonBuilder.append("\n")
    }
    
    jsonBuilder.append("]")
    
    dataFile.writeText(jsonBuilder.toString())
}
