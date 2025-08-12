package com.ll.domain.wiseSaying

import com.ll.domain.wiseSaying.WiseSaying
import com.ll.standard.util.json.JsonUtil
import java.io.File

class WiseSayingRepository {
    private val wiseSayings = mutableListOf<WiseSaying>()
    private var maxId = 0

    private val dbDir = File("db/wiseSaying").apply {
        if (!exists()) mkdirs()
    }

    fun loadFromJson() {
        val dataFile = File(dbDir, "data.json")
        if (!dataFile.exists()) return

        try {
            val jsonString = dataFile.readText()
            if (jsonString.trim().startsWith("[") && jsonString.trim().endsWith("]")) {
                val content = jsonString.trim().removeSurrounding("[", "]")
                if (content.isNotBlank()) {
                    val objects = parseJsonArray(content)

                    for (objStr in objects) {
                        if (objStr.isNotBlank()) {
                            val map = JsonUtil.jsonStrToMap(objStr)
                            val id = map["id"] as? Int ?: continue
                            val content = map["content"] as? String ?: continue
                            val author = map["author"] as? String ?: continue

                            wiseSayings.add(WiseSaying(id, content, author))
                            if (id > maxId) maxId = id
                        }
                    }
                }
            }
        } catch (e: Exception) {
            // 로드 실패 시 조용히 무시 (빈 리스트로 시작)
        }
    }

    private fun parseJsonArray(content: String): List<String> {
        val objects = mutableListOf<String>()
        var braceCount = 0
        val currentObject = StringBuilder()

        for (char in content) {
            when (char) {
                '{' -> {
                    braceCount++
                    currentObject.append(char)
                }
                '}' -> {
                    braceCount--
                    currentObject.append(char)
                    if (braceCount == 0) {
                        objects.add(currentObject.toString().trim())
                        currentObject.clear()
                    }
                }
                ',' -> {
                    if (braceCount == 0) {
                        // 객체 간 구분자는 무시
                    } else {
                        currentObject.append(char)
                    }
                }
                else -> {
                    if (braceCount > 0) {
                        currentObject.append(char)
                    }
                }
            }
        }

        return objects
    }

    fun save(wiseSaying: WiseSaying) {
        wiseSayings.add(wiseSaying)
        if (wiseSaying.id > maxId) {
            maxId = wiseSaying.id
        }
    }

    fun findAll(): List<WiseSaying> {
        return wiseSayings.toList()
    }

    fun findById(id: Int): WiseSaying? {
        return wiseSayings.find { it.id == id }
    }

    fun update(wiseSaying: WiseSaying): Boolean {
        val index = wiseSayings.indexOfFirst { it.id == wiseSaying.id }
        return if (index != -1) {
            wiseSayings[index] = wiseSaying
            true
        } else {
            false
        }
    }

    fun delete(id: Int): Boolean {
        return wiseSayings.removeIf { it.id == id }
    }

    fun getNextId(): Int {
        return ++maxId
    }

    fun saveToJson(wiseSayings: List<WiseSaying>): Boolean {
        return try {
            val wiseSayingMaps = wiseSayings
                .sortedByDescending { it.id }
                .map { wiseSayingToMap(it) }

            val jsonString = JsonUtil.toString(wiseSayingMaps)
            val dataFile = File(dbDir, "data.json")
            dataFile.writeText(jsonString)
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun wiseSayingToMap(wiseSaying: WiseSaying): Map<String, Any> {
        return mapOf(
            "id" to wiseSaying.id,
            "content" to wiseSaying.content,
            "author" to wiseSaying.author
        )
    }
}