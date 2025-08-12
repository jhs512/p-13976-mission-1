package global.init

import com.domain.wiseSaying.service.WiseSayingService


class InitData {

    fun initFactory() {
        for (i in 0..29) {
            val content = "명언 ${i+1}"
            val author = "작가 ${i+1}"

            WiseSayingService.register(content, author)
        }
    }
}