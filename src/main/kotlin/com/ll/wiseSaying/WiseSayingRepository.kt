package com.ll.wiseSaying

import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.util.stream.Collectors

class WiseSayingRepository {
    private val dbPath = "db/wiseSaying"
    private val lastIdPath = "$dbPath/lastId.txt"

    init { Files.createDirectories(Paths.get(dbPath)) }

    fun getLastId(): Long {
        return try {
            val path = Paths.get(lastIdPath)
            if (Files.exists(path)) Files.readString(path).trim().toLong() else 0L
        } catch (e: Exception) { 0L }
    }

    private fun saveLastId(id: Long) { Files.writeString(Paths.get(lastIdPath), id.toString()) }

    fun save(content: String, author: String): WiseSaying {
        val newId = getLastId() + 1
        val ws = WiseSaying(newId, content, author)
        write(ws)
        saveLastId(newId)
        return ws
    }

    fun write(ws: WiseSaying) {
        try {
            val json = """
                {
                  "id": ${ws.id},
                  "content": "${ws.content}",
                  "author": "${ws.author}"
                }
            """.trimIndent()
            Files.writeString(Paths.get(dbPath, "${ws.id}.json"), json)
        } catch (e: IOException) { throw RuntimeException(e) }
    }

    fun findById(id: Long): WiseSaying? {
        val path = Paths.get(dbPath, "$id.json")
        if (!Files.exists(path)) return null
        return try { parse(Files.readString(path)) } catch (e: IOException) { null }
    }

    private fun parse(json: String): WiseSaying? {
        return try {
            val lines = json.lines()
            var id = 0L
            var content = ""
            var author = ""
            for (line in lines) {
                val t = line.trim()
                when {
                    t.startsWith("\"id\"") -> id = t.split(":")[1].trim().removeSuffix(",").toLong()
                    t.startsWith("\"content\"") -> content = t.split(":")[1].trim().trim('"').removeSuffix(",")
                    t.startsWith("\"author\"") -> author = t.split(":")[1].trim().trim('"').removeSuffix(",")
                }
            }
            WiseSaying(id, content, author)
        } catch (e: Exception) { null }
    }

    fun findAll(): List<WiseSaying> {
        val dir = Paths.get(dbPath)
        if (!Files.exists(dir)) return emptyList()
        return Files.list(dir)
            .filter { it.toString().endsWith(".json") }
            .map { p: Path -> try { parse(Files.readString(p)) } catch (e: IOException) { null } }
            .filter { it != null }
            .map { it!! }
            .sortedByDescending { it.id }
            .collect(Collectors.toList())
    }

    fun findByKeyword(keywordType: String, keyword: String): List<WiseSaying> {
        return findAll().filter {
            when (keywordType) {
                "content" -> it.content.contains(keyword)
                "author" -> it.author.contains(keyword)
                else -> false
            }
        }
    }

    fun findWithPaging(page: Int, pageSize: Int, keywordType: String?, keyword: String?): List<WiseSaying> {
        val base = if (keywordType != null && keyword != null) findByKeyword(keywordType, keyword) else findAll()
        val start = ((page - 1).coerceAtLeast(0)) * pageSize
        val end = (start + pageSize).coerceAtMost(base.size)
        if (start >= base.size) return emptyList()
        return base.subList(start, end)
    }

    fun getTotalPages(pageSize: Int, keywordType: String?, keyword: String?): Int {
        val total = if (keywordType != null && keyword != null) findByKeyword(keywordType, keyword).size else findAll().size
        return Math.ceil(total / pageSize.toDouble()).toInt()
    }

    fun deleteById(id: Long): Boolean {
        val path = Paths.get(dbPath, "$id.json")
        return try { if (Files.exists(path)) { Files.delete(path); true } else false } catch (e: IOException) { false }
    }

    fun buildDataJson() {
        val list = findAll()
        val sb = StringBuilder("[\n")
        for (i in list.indices) {
            val ws = list[i]
            sb.append("  {\n")
            sb.append("    \"id\": ").append(ws.id).append(",\n")
            sb.append("    \"content\": \"").append(ws.content).append("\",\n")
            sb.append("    \"author\": \"").append(ws.author).append("\"\n")
            sb.append("  }")
            if (i < list.size - 1) sb.append(",")
            sb.append("\n")
        }
        sb.append("]")
        Files.writeString(Paths.get("data.json"), sb.toString())
    }

    fun createSampleData() { for (i in 1..10) save("명언 $i", "작자미상 $i") }
}