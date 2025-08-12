package com

import java.io.File

class WiseSayingRepository {
    private val dbDir = File("db/wiseSaying")
    private val lastIdFile = File(dbDir, "lastId.txt")

    init {
        if (!dbDir.exists()) {
            dbDir.mkdirs()
        }
    }

    fun getLastId(): Int {
        return if (lastIdFile.exists()) {
            lastIdFile.readText().trim().toIntOrNull() ?: 0
        } else {
            0
        }
    }

    fun saveLastId(id: Int) {
        lastIdFile.writeText(id.toString())
    }

    fun save(wiseSaying: WiseSaying) {
        // 디렉토리가 없으면 생성
        if (!dbDir.exists()) {
            dbDir.mkdirs()
        }

        val file = File(dbDir, "${wiseSaying.id}.json")
        val json = "{\n  \"id\": ${wiseSaying.id},\n  \"content\": \"${escapeJson(wiseSaying.content)}\",\n  \"author\": \"${escapeJson(wiseSaying.author)}\"\n}"
        file.writeText(json)
    }

    fun findById(id: Int): WiseSaying? {
        val file = File(dbDir, "${id}.json")
        return if (file.exists()) {
            try {
                parseJsonFile(file)
            } catch (e: Exception) {
                null
            }
        } else null
    }

    fun findAll(): List<WiseSaying> {
        val wiseSayings = mutableListOf<WiseSaying>()

        dbDir.listFiles()?.forEach { file ->
            if (file.name.endsWith(".json")) {
                try {
                    val wiseSaying = parseJsonFile(file)
                    if (wiseSaying != null) {
                        wiseSayings.add(wiseSaying)
                    }
                } catch (e: Exception) {
                    // JSON 파싱 실패시 무시
                }
            }
        }

        return wiseSayings.sortedByDescending { it.id }
    }

    fun deleteById(id: Int): Boolean {
        val file = File(dbDir, "${id}.json")
        return if (file.exists()) {
            file.delete()
        } else {
            false
        }
    }

    fun buildDataJson(): Boolean {
        return try {
            val wiseSayings = findAll().sortedBy { it.id } // ID 순서대로 정렬
            val dataFile = File(dbDir, "data.json")

            val json = buildString {
                appendLine("[")
                wiseSayings.forEachIndexed { index, wiseSaying ->
                    append("  {\n")
                    append("    \"id\": ${wiseSaying.id},\n")
                    append("    \"content\": \"${escapeJson(wiseSaying.content)}\",\n")
                    append("    \"author\": \"${escapeJson(wiseSaying.author)}\"\n")
                    append("  }")
                    if (index < wiseSayings.size - 1) {
                        appendLine(",")
                    } else {
                        appendLine()
                    }
                }
                append("]")
            }

            dataFile.writeText(json)
            true
        } catch (e: Exception) {
            false
        }
    }

    // JSON 문자열에서 특수문자 이스케이프
    private fun escapeJson(text: String): String {
        return text.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t")
    }

    // JSON 파일을 파싱해서 WiseSaying 객체로 변환
    private fun parseJsonFile(file: File): WiseSaying? {
        val content = file.readText()

        // 간단한 JSON 파싱 (정규식 사용)
        val idRegex = "\"id\":\\s*(\\d+)".toRegex()
        val contentRegex = "\"content\":\\s*\"([^\"\\\\]*(\\\\.[^\"\\\\]*)*)\"".toRegex()
        val authorRegex = "\"author\":\\s*\"([^\"\\\\]*(\\\\.[^\"\\\\]*)*)\"".toRegex()

        val idMatch = idRegex.find(content)
        val contentMatch = contentRegex.find(content)
        val authorMatch = authorRegex.find(content)

        return if (idMatch != null && contentMatch != null && authorMatch != null) {
            val id = idMatch.groupValues[1].toInt()
            val contentStr = unescapeJson(contentMatch.groupValues[1])
            val author = unescapeJson(authorMatch.groupValues[1])
            WiseSaying(id, contentStr, author)
        } else {
            null
        }
    }

    // 이스케이프된 JSON 문자열을 원래대로 복원
    private fun unescapeJson(text: String): String {
        return text.replace("\\\"", "\"")
            .replace("\\\\", "\\")
            .replace("\\n", "\n")
            .replace("\\r", "\r")
            .replace("\\t", "\t")
    }
}