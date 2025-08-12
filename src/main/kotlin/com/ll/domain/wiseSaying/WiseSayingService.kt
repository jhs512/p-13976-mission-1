package com.ll.domain.wiseSaying

import com.ll.standard.dto.PaginatedResult

class WiseSayingService {
    private val wiseSayingRepository = WiseSayingRepository()

    init {
        wiseSayingRepository.loadFromJson()
    }

    fun register(content: String, author: String): Int {
        val nextId = wiseSayingRepository.getNextId()
        val wiseSaying = WiseSaying(nextId, content, author)
        wiseSayingRepository.save(wiseSaying)
        return nextId
    }

    fun getAll(page: Int, pageSize: Int = 5): PaginatedResult<WiseSaying> {
        val allWiseSayings = wiseSayingRepository.findAll().sortedByDescending { it.id }
        return paginate(allWiseSayings, page, pageSize)
    }

    fun search(keywordType: String, keyword: String): List<WiseSaying> {
        val allWiseSayings = wiseSayingRepository.findAll()

        return when (keywordType.lowercase()) {
            "content" -> allWiseSayings.filter { it.content.contains(keyword, ignoreCase = true) }
            "author" -> allWiseSayings.filter { it.author.contains(keyword, ignoreCase = true) }
            else -> emptyList()
        }
    }

    fun search(keywordType: String, keyword: String, page: Int, pageSize: Int = 5): PaginatedResult<WiseSaying> {
        val searchResults = search(keywordType, keyword).sortedByDescending { it.id }
        return paginate(searchResults, page, pageSize)
    }

    private fun paginate(items: List<WiseSaying>, page: Int, pageSize: Int): PaginatedResult<WiseSaying> {
        val totalItems = items.size
        val totalPages = if (totalItems == 0) 1 else (totalItems + pageSize - 1) / pageSize
        val currentPage = page.coerceIn(1, totalPages)

        val startIndex = (currentPage - 1) * pageSize
        val endIndex = (startIndex + pageSize).coerceAtMost(totalItems)

        val pageItems = if (startIndex < totalItems) {
            items.subList(startIndex, endIndex)
        } else {
            emptyList()
        }

        return PaginatedResult(
            items = pageItems,
            currentPage = currentPage,
            totalPages = totalPages,
            totalItems = totalItems,
            pageSize = pageSize
        )
    }

    fun findById(id: Int): WiseSaying? {
        return wiseSayingRepository.findById(id)
    }

    fun update(id: Int, content: String, author: String): Boolean {
        val updatedWiseSaying = WiseSaying(id, content, author)
        return wiseSayingRepository.update(updatedWiseSaying)
    }

    fun delete(id: Int): Boolean {
        return wiseSayingRepository.delete(id)
    }

    fun buildDataFile(): Boolean {
        val wiseSayings = wiseSayingRepository.findAll()

        if (wiseSayings.isEmpty()) {
            return false
        }

        return wiseSayingRepository.saveToJson(wiseSayings)
    }
}