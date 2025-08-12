package com.ll.wiseSaying

class WiseSayingService(private val repo: WiseSayingRepository) {
    fun register(content: String, author: String): WiseSaying {
        if (isInvalid(content) || isInvalid(author)) throw IllegalArgumentException("작가명과 명언내용에는 특수문자가 입력될 수 없습니다.")
        return repo.save(content, author)
    }

    fun listWithPaging(page: Int, pageSize: Int, keywordType: String?, keyword: String?) =
        repo.findWithPaging(if (page < 1) 1 else page, pageSize, keywordType, keyword)

    fun getTotalPages(pageSize: Int, keywordType: String?, keyword: String?) =
        repo.getTotalPages(pageSize, keywordType, keyword)

    fun delete(id: Long) = repo.deleteById(id)

    fun findById(id: Long) = repo.findById(id)

    fun update(id: Long, content: String, author: String) {
        if (isInvalid(content) || isInvalid(author)) throw IllegalArgumentException("작가명과 명언내용에는 특수문자가 입력될 수 없습니다.")
        val ws = repo.findById(id) ?: throw IllegalArgumentException("${id}번 명언은 존재하지 않습니다.")
        ws.content = content
        ws.author = author
        repo.write(ws)
    }

    fun buildDataJson() = repo.buildDataJson()
    fun createSampleData() = repo.createSampleData()

    private fun isInvalid(t: String?) = t.isNullOrBlank() || !t.matches(Regex("^[가-힣a-zA-Z0-9\\s]+$"))
}