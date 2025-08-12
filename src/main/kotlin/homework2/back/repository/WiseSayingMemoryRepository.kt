package homework2.back.repository

import homework2.back.WiseSaying

class WiseSayingMemoryRepository : WiseSayingRepository {
    private val wiseSayings = mutableListOf<WiseSaying>()
    private var lastId = 0
    
    init {
        // 샘플 데이터 10개 생성
        createSampleData()
    }
    
    private fun createSampleData() {
        for (i in 1..10) {
            val wiseSaying = WiseSaying(i, "명언 $i", "작자미상 $i")
            wiseSayings.add(wiseSaying)
        }
        lastId = 10
    }
    
    override fun getLastId(): Int = lastId
    
    override fun saveLastId(id: Int) {
        lastId = id
    }
    
    override fun save(wiseSaying: WiseSaying) {
        val index = wiseSayings.indexOfFirst { it.id == wiseSaying.id }
        if (index >= 0) {
            wiseSayings[index] = wiseSaying
        } else {
            wiseSayings.add(wiseSaying)
            saveLastId(wiseSaying.id)
        }
    }
    
    override fun findAll(): List<WiseSaying> {
        return wiseSayings.toList()
    }
    
    override fun findById(id: Int): WiseSaying? {
        return wiseSayings.find { it.id == id }
    }
    
    override fun deleteById(id: Int): Boolean {
        return wiseSayings.removeIf { it.id == id }
    }
    
    override fun findByKeyword(keywordType: String?, keyword: String?): List<WiseSaying> {
        if (keyword.isNullOrBlank()) return findAll()
        
        return when (keywordType) {
            "content" -> wiseSayings.filter { it.content.contains(keyword, ignoreCase = true) }
            "author" -> wiseSayings.filter { it.author.contains(keyword, ignoreCase = true) }
            else -> findAll()
        }
    }
    
    override fun buildDataJson(wiseSayings: List<WiseSaying>) {
        // 메모리 구현에서는 JSON 빌드 기능 없음
    }
}
