package com.global.bean

import com.domain.system.SystemController
import com.domain.wiseSaying.controller.WiseSayingController
import com.domain.wiseSaying.repository.WiseSayingMemoryRepository
import com.domain.wiseSaying.repository.WiseSayingRepository
import com.domain.wiseSaying.service.WiseSayingService

object SingletonScope {
    val wiseSayingController by lazy { WiseSayingController() }
    val wiseSayingService by lazy { WiseSayingService() }
    val wiseSayingRepository: WiseSayingRepository by lazy { WiseSayingMemoryRepository() }
    val systemController by lazy { SystemController() }
}