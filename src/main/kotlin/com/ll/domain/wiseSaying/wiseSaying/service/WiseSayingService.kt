package com.ll.domain.wiseSaying.wiseSaying.service

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.ll.domain.wiseSaying.wiseSaying.entity.WiseSaying
import java.io.File

class WiseSayingService {
    private val gson = GsonBuilder().setPrettyPrinting().create()
    private val dbDir = File("db/wiseSaying")
    private val lastIdFile = File("db/wiseSaying/lastId.txt")
    
    init {
        dbDir.mkdirs() // 폴더가 없으면 생성
    }
    
    fun write(content: String, author: String): WiseSaying {
        val id = getNextId()
        val wiseSaying = WiseSaying(content, author)
        wiseSaying.id = id
        
        // JSON 파일로 저장
        saveToFile(wiseSaying)
        
        // lastId 업데이트
        saveLastId(id)
        
        return wiseSaying
    }
    
    fun findAll(): List<WiseSaying> {
        val wiseSayings = mutableListOf<WiseSaying>()
        
        dbDir.listFiles()?.forEach { file ->
            if (file.name.endsWith(".json")) {
                val wiseSaying = loadFromFile(file)
                if (wiseSaying != null) {
                    wiseSayings.add(wiseSaying)
                }
            }
        }
        
        return wiseSayings.sortedBy { it.id }
    }
    
    fun findById(id: Int): WiseSaying? {
        val file = File("db/wiseSaying/$id.json")
        if (!file.exists()) return null
        
        return loadFromFile(file)
    }
    
    fun delete(wiseSaying: WiseSaying) {
        val file = File("db/wiseSaying/${wiseSaying.id}.json")
        if (file.exists()) {
            file.delete()
        }
    }
    
    fun modify(wiseSaying: WiseSaying, content: String, author: String) {
        wiseSaying.modify(content, author)
        
        // 수정된 내용을 파일에 저장
        saveToFile(wiseSaying)
    }
    
    fun isEmpty(): Boolean {
        return dbDir.listFiles()?.any { it.name.endsWith(".json") } != true
    }
    
    fun buildDataJson() {
        val allWiseSayings = findAll()
        val dataJsonFile = File("data.json")
        val json = gson.toJson(allWiseSayings)
        dataJsonFile.writeText(json)
    }
    
    private fun getNextId(): Int {
        if (!lastIdFile.exists()) {
            return 1
        }
        
        return try {
            lastIdFile.readText().trim().toInt() + 1
        } catch (e: Exception) {
            1
        }
    }
    
    private fun saveLastId(id: Int) {
        lastIdFile.writeText(id.toString())
    }
    
    private fun saveToFile(wiseSaying: WiseSaying) {
        val file = File("db/wiseSaying/${wiseSaying.id}.json")
        val json = gson.toJson(wiseSaying)
        file.writeText(json)
    }
    
    private fun loadFromFile(file: File): WiseSaying? {
        return try {
            val json = file.readText()
            gson.fromJson(json, WiseSaying::class.java)
        } catch (e: Exception) {
            null
        }
    }
}