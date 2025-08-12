package homework2.back.repository

import homework2.back.WiseSaying

interface WiseSayingRepository {
    fun getLastId(): Int
    fun saveLastId(id: Int)
    fun save(wiseSaying: WiseSaying)
    fun findAll(): List<WiseSaying>
    fun findById(id: Int): WiseSaying?
    fun deleteById(id: Int): Boolean
    fun findByKeyword(keywordType: String?, keyword: String?): List<WiseSaying>
    fun buildDataJson(wiseSayings: List<WiseSaying>)
}
