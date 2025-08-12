package com.domain.wiseSaying.repository
import com.fasterxml.jackson.databind.ObjectMapper

import com.domain.wiseSaying.entity.WiseSaying
import java.io.File

class WiseSayingRepository {
    var list: MutableList<WiseSaying> = mutableListOf();

    fun save(wiseSaying: WiseSaying) {
        val index = list.indexOfFirst { it.id == wiseSaying.id }

        if (index != -1) {
            // 인덱스가 존재하면 해당 위치의 요소를 교체합니다.
            list[index] = wiseSaying
        } else {
            // 존재하지 않으면 새로 추가합니다.
            list.add(wiseSaying)
        }
    }

    fun findAll(): List<WiseSaying> {
        return list;
    }

    fun findById(id: Int): WiseSaying? {
        return list.find { it.id == id }
    }

    fun deleteById(id: Int) {
        list.removeIf { it.id == id }
    }

    fun findAllByKeyword(keywordType: String, keyword: String) : List<WiseSaying> {
        return when (keywordType) {
            "content" -> list.filter { it.content.contains(keyword, ignoreCase = true)}
            "author" -> list.filter {it.author.contains(keyword, ignoreCase = true)}
            else -> emptyList();
        }
    }

    fun saveFile(wiseSaying: WiseSaying) {
        val objectMapper = ObjectMapper()

        val jsonString = objectMapper.writeValueAsString(wiseSaying)

        val filePath = "db/wiseSaying/${wiseSaying.id}.json"
        val file = File(filePath)

        file.parentFile?.mkdirs()

        file.writeText(jsonString)
    }

    fun saveLastId(id: Int) {
        val objectMapper = ObjectMapper()

        val jsonString = objectMapper.writeValueAsString(id)

        val filepath = "db/wiseSaying/lastId.json"
        val file = File(filepath)

        file.parentFile?.mkdirs()

        file.writeText(jsonString)
    }

    fun build() {
        val objectMapper = ObjectMapper()

        val jsonString = objectMapper.writeValueAsString(list)

        val filepath = "db/wiseSaying/data.json"
        val file = File(filepath)

        file.parentFile?.mkdirs()

        file.writeText(jsonString)
    }

    fun clear() {
        list.clear()
    }
}