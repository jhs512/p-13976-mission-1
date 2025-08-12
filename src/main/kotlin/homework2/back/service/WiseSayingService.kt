package homework2.back.service

import homework2.back.WiseSaying
import homework2.back.repository.WiseSayingRepository
import homework2.back.standard.dto.Page

class WiseSayingService(private val repository: WiseSayingRepository) {
    private var nextId = 1
    
    init {
        // 마지막 ID 로드
        nextId = repository.getLastId() + 1
    }
    
    // 명언 등록
    fun register(content: String, author: String): WiseSaying {
        val wiseSaying = WiseSaying(nextId, content, author)
        repository.save(wiseSaying)
        nextId++
        return wiseSaying
    }
    
    // 목록 조회 (최신순)
    fun findAll(): List<WiseSaying> {
        return repository.findAll().reversed()
    }
    
    // 페이징된 목록 조회
    fun findAllWithPaging(page: Int, size: Int = 5): Page<WiseSaying> {
        val allWiseSayings = repository.findAll().reversed() // 최신순
        val totalItems = allWiseSayings.size
        
        val startIndex = (page - 1) * size
        val endIndex = minOf(startIndex + size, allWiseSayings.size)
        
        val content = if (startIndex < allWiseSayings.size) {
            allWiseSayings.subList(startIndex, endIndex)
        } else {
            emptyList()
        }
        
        return Page(
            totalItems = totalItems,
            itemsPerPage = size,
            pageNo = page,
            keywordType = "",
            keyword = "",
            content = content
        )
    }
    
    // 검색 기능이 포함된 페이징 목록 조회
    fun findByKeywordWithPaging(keywordType: String?, keyword: String?, page: Int, size: Int = 5): Page<WiseSaying> {
        val filteredWiseSayings = if (keyword.isNullOrBlank()) {
            repository.findAll()
        } else {
            repository.findByKeyword(keywordType, keyword)
        }.reversed() // 최신순
        
        val totalItems = filteredWiseSayings.size
        
        val startIndex = (page - 1) * size
        val endIndex = minOf(startIndex + size, filteredWiseSayings.size)
        
        val content = if (startIndex < filteredWiseSayings.size) {
            filteredWiseSayings.subList(startIndex, endIndex)
        } else {
            emptyList()
        }
        
        return Page(
            totalItems = totalItems,
            itemsPerPage = size,
            pageNo = page,
            keywordType = keywordType ?: "",
            keyword = keyword ?: "",
            content = content
        )
    }
    
    // 검색 기능이 포함된 목록 조회 (기존 호환성)
    fun findByKeyword(keywordType: String?, keyword: String?): List<WiseSaying> {
        return repository.findByKeyword(keywordType, keyword).reversed()
    }
    
    // ID로 명언 찾기
    fun findById(id: Int): WiseSaying? {
        return repository.findById(id)
    }
    
    // 명언 삭제
    fun delete(id: Int): Boolean {
        return repository.deleteById(id)
    }
    
    // 명언 수정
    fun modify(id: Int, newContent: String, newAuthor: String): Boolean {
        val wiseSaying = repository.findById(id)
        return if (wiseSaying != null) {
            val updatedWiseSaying = WiseSaying(id, newContent, newAuthor)
            repository.save(updatedWiseSaying)
            true
        } else {
            false
        }
    }
    
    // 빌드 (data.json 생성)
    fun build() {
        repository.buildDataJson(repository.findAll())
    }
}
