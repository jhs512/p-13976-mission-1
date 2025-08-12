package homework2.back.repository

import homework2.back.WiseSaying
import java.io.File

class WiseSayingFileRepository : WiseSayingRepository {
    private val dbPath = "db/homework2/wiseSaying"
    
    init {
        // DB 디렉토리 생성
        val dbDir = File(dbPath)
        if (!dbDir.exists()) {
            dbDir.mkdirs()
        }
    }
    
    override fun getLastId(): Int {
        val lastIdFile = File("$dbPath/lastId.txt")
        return if (lastIdFile.exists()) {
            lastIdFile.readText().trim().toIntOrNull() ?: 0
        } else {
            0
        }
    }
    
    override fun saveLastId(id: Int) {
        val lastIdFile = File("$dbPath/lastId.txt")
        lastIdFile.writeText(id.toString())
    }
    
    override fun save(wiseSaying: WiseSaying) {
        val file = File("$dbPath/${wiseSaying.id}.json")
        val json = """
{
  "id": ${wiseSaying.id},
  "content": "${wiseSaying.content}",
  "author": "${wiseSaying.author}"
}
        """.trimIndent()
        file.writeText(json)
        
        // lastId 업데이트
        if (wiseSaying.id > getLastId()) {
            saveLastId(wiseSaying.id)
        }
    }
    
    override fun findAll(): List<WiseSaying> {
        val dbDir = File(dbPath)
        if (!dbDir.exists()) return emptyList()
        
        return dbDir.listFiles { file ->
            file.extension == "json" && file.nameWithoutExtension.toIntOrNull() != null
        }?.mapNotNull { file ->
            try {
                val content = file.readText()
                parseWiseSaying(content)
            } catch (e: Exception) {
                null
            }
        }?.sortedBy { it.id } ?: emptyList()
    }
    
    override fun findById(id: Int): WiseSaying? {
        val file = File("$dbPath/${id}.json")
        return if (file.exists()) {
            try {
                val content = file.readText()
                parseWiseSaying(content)
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
    }
    
    override fun deleteById(id: Int): Boolean {
        val file = File("$dbPath/${id}.json")
        return if (file.exists()) {
            file.delete()
        } else {
            false
        }
    }
    
    override fun findByKeyword(keywordType: String?, keyword: String?): List<WiseSaying> {
        val allWiseSayings = findAll()
        
        if (keyword.isNullOrBlank()) return allWiseSayings
        
        return when (keywordType) {
            "content" -> allWiseSayings.filter { it.content.contains(keyword, ignoreCase = true) }
            "author" -> allWiseSayings.filter { it.author.contains(keyword, ignoreCase = true) }
            else -> allWiseSayings
        }
    }
    
    override fun buildDataJson(wiseSayings: List<WiseSaying>) {
        val dataFile = File("$dbPath/data.json")
        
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
            
            if (index < wiseSayings.size - 1) {
                jsonBuilder.append(",")
            }
            jsonBuilder.append("\n")
        }
        
        jsonBuilder.append("]")
        dataFile.writeText(jsonBuilder.toString())
    }
    
    // JSON 파싱 함수
    private fun parseWiseSaying(json: String): WiseSaying? {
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
}
