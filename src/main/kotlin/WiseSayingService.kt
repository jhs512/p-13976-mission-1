package com

class WiseSayingService(private val repository: WiseSayingRepository) {
    private var nextId = repository.getLastId() + 1

    fun register(content: String, author: String): Int {
        val wiseSaying = WiseSaying(nextId, content, author)
        repository.save(wiseSaying)
        repository.saveLastId(nextId)
        val registeredId = nextId
        nextId++
        return registeredId
    }

    fun findAll(): List<WiseSaying> {
        return repository.findAll()
    }

    fun findAllPaged(page: Int = 1, pageSize: Int = 5): PagedResult<WiseSaying> {
        val allWiseSayings = repository.findAll()
        return createPagedResult(allWiseSayings, page, pageSize)
    }

    fun search(keywordType: String, keyword: String): List<WiseSaying> {
        val allWiseSayings = repository.findAll()

        return when (keywordType) {
            "content" -> allWiseSayings.filter { it.content.contains(keyword) }
            "author" -> allWiseSayings.filter { it.author.contains(keyword) }
            else -> allWiseSayings
        }.sortedByDescending { it.id }
    }

    fun searchPaged(keywordType: String, keyword: String, page: Int = 1, pageSize: Int = 5): PagedResult<WiseSaying> {
        val filteredWiseSayings = search(keywordType, keyword)
        return createPagedResult(filteredWiseSayings, page, pageSize)
    }

    private fun createPagedResult(items: List<WiseSaying>, page: Int, pageSize: Int): PagedResult<WiseSaying> {
        val totalCount = items.size
        val totalPages = if (totalCount == 0) 1 else (totalCount + pageSize - 1) / pageSize
        val currentPage = maxOf(1, minOf(page, totalPages))

        val startIndex = (currentPage - 1) * pageSize
        val endIndex = minOf(startIndex + pageSize, totalCount)

        val pageItems = if (startIndex < totalCount) {
            items.subList(startIndex, endIndex)
        } else {
            emptyList()
        }

        return PagedResult(
            items = pageItems,
            currentPage = currentPage,
            totalPages = totalPages,
            totalCount = totalCount
        )
    }

    fun delete(id: Int): Boolean {
        return repository.deleteById(id)
    }

    fun modify(id: Int, newContent: String, newAuthor: String): Boolean {
        val existingWiseSaying = repository.findById(id)
        return if (existingWiseSaying != null) {
            val updatedWiseSaying = WiseSaying(id, newContent, newAuthor)
            repository.save(updatedWiseSaying)
            true
        } else {
            false
        }
    }

    fun findById(id: Int): WiseSaying? {
        return repository.findById(id)
    }

    fun build(): Boolean {
        return repository.buildDataJson()
    }

    fun generateSampleData() {
        // 기존 데이터가 아예 없을 때만 샘플 데이터 생성
        val existingData = repository.findAll()
        if (existingData.isNotEmpty()) return

        // 샘플 데이터 10개 생성
        for (i in 1..10) {
            register("명언 $i", "작자미상 $i")
        }
    }
}

data class PagedResult<T>(
    val items: List<T>,
    val currentPage: Int,
    val totalPages: Int,
    val totalCount: Int
)