package com.ll.wiseSaying

class WiseSayingService(private val repository: WiseSayingRepository) {

    private var lastId = repository.loadLastId()
    private val wiseSayings = repository.loadAll().toMutableList()

    fun register(content: String, author: String): Int {
        val id = ++lastId
        val wiseSaying = WiseSaying(id, content, author)
        wiseSayings.add(wiseSaying)
        repository.save(wiseSaying)
        repository.saveLastId(lastId)
        return id
    }

    fun getAll(): List<WiseSaying> {
        return wiseSayings.reversed()
    }

    fun delete(id: Int): Boolean {
        val removed = wiseSayings.removeIf { it.id == id }
        if (removed) {
            val fileToDelete = repository.getFileById(id)
            if (fileToDelete.exists()) {
                fileToDelete.delete()
            }
            repository.saveLastId(lastId)
        }
        return removed
    }

    fun update(id: Int, content: String, author: String): Boolean {
        val index = wiseSayings.indexOfFirst { it.id == id }
        if (index != -1) {
            val updatedWiseSaying = WiseSaying(id, content, author)
            wiseSayings[index] = updatedWiseSaying
            repository.save(updatedWiseSaying)
            return true
        }
        return false
    }

    fun findById(id: Int): WiseSaying? {
        return wiseSayings.find { it.id == id }
    }

    fun saveAllDataJson() {
        repository.saveAllData(wiseSayings)
    }
}