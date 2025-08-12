package com.ll.wiseSaying

class AppContext {
    val repository = WiseSayingRepository()
    val service = WiseSayingService(repository)
    val controller = WiseSayingController(service)
}
