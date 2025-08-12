package com.domain.wiseSaying.repository

import com.domain.wiseSaying.entity.WiseSaying

class WiseSayingMemoryRepository: WiseSayingRepository {
    private var id = 0
    private val wiseList = mutableListOf<WiseSaying>()

    override fun save(wiseSaying: WiseSaying): WiseSaying {

        if (wiseSaying.isNew()){
            wiseSaying.id = ++id
            wiseList.add(wiseSaying)
        }

        return wiseSaying
    }

    override fun isEmpty(): Boolean {
        return wiseList.isEmpty()
    }

    override fun findAll(): List<WiseSaying> {
        return wiseList
    }

    override fun findById(id: Int): WiseSaying? {
        return wiseList.firstOrNull { it.id == id }
    }

    override fun delete(wiseSaying: WiseSaying) {
        wiseList.remove(wiseSaying)
    }

    override fun clear() {
        id = 0
        wiseList.clear()
    }
}