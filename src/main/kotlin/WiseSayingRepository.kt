package com.ll.wiseSaying

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class WiseSayingRepository {

    private val baseDir = File("db/wiseSaying")
    private val lastIdFile = File(baseDir, "lastId.txt")

    init {
        if (!baseDir.exists()) baseDir.mkdirs()
    }

    fun loadLastId(): Int {
        return if (lastIdFile.exists()) {
            val content = lastIdFile.readText().trim()
            val id = content.toIntOrNull() ?: 0

            if (id < 0) {
                // lastId가 음수인 경우 0으로 초기화
                println("lastId가 음수로 설정되어 있어 0으로 초기화합니다.")
                saveLastId(0)
                0
            } else {
                id
            }
        } else {
            0
        }
    }

    fun loadAll(): List<WiseSaying> {
        return baseDir.listFiles() { it.extension == "json" && it.name != "data.json" }?.mapNotNull { file ->
            val json = JSONObject(file.readText())
            WiseSaying(
                id = json.getInt("id"),
                content = json.getString("content"),
                author = json.getString("author")
            )
        } ?: emptyList()
    }

    fun save(wiseSaying: WiseSaying) {
        val json = JSONObject()
        json.put("id", wiseSaying.id)
        json.put("content", wiseSaying.content)
        json.put("author", wiseSaying.author)

        val file = File(baseDir, "${wiseSaying.id}.json")
        file.writeText(json.toString(4)) // 4줄 들여쓰기
    }

    fun saveLastId(lastId: Int) {
        lastIdFile.writeText(lastId.toString())
    }

    fun getFileById(id: Int): File {
        return File(baseDir, "$id.json")
    }

    fun saveAllData(wiseSayings: List<WiseSaying>) {
        val jsonArray = JSONArray()

        wiseSayings.forEach { wiseSaying ->
            val json = JSONObject()
            json.put("id", wiseSaying.id)
            json.put("content", wiseSaying.content)
            json.put("author", wiseSaying.author)
            jsonArray.put(json)
        }

        val file = File(baseDir, "data.json")
        file.writeText(jsonArray.toString(4)) // 4줄 들여쓰기
    }
}