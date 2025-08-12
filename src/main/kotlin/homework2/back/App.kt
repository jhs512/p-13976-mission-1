package homework2.back

import homework2.back.controller.WiseSayingController
import homework2.back.repository.WiseSayingMemoryRepository
import homework2.back.service.WiseSayingService

class App {
    private val repository = WiseSayingMemoryRepository() // 메모리 레포지토리 사용
    private val service = WiseSayingService(repository)
    private val controller = WiseSayingController(service)
    
    fun run() {
        println("== 명언 앱 ==")
        
        while (true) {
            print("명령) ")
            val input = readlnOrNull()?.trim().orEmpty()
            if (input.isBlank()) continue

            val rq = Rq(input)

            when (rq.action) {
                "종료" -> break
                
                "등록" -> {
                    controller.register()
                }
                
                "목록" -> {
                    val keywordType = rq.getParamValue("keywordType")
                    val keyword = rq.getParamValue("keyword")
                    val page = rq.getParamValueAsInt("page", 1) // 기본값 1페이지
                    controller.list(keywordType, keyword, page)
                }
                
                "삭제" -> {
                    val id = rq.getParamValueAsInt("id", 0)
                    controller.delete(id)
                }
                
                "수정" -> {
                    val id = rq.getParamValueAsInt("id", 0)
                    controller.modify(id)
                }
                
                "빌드" -> {
                    controller.build()
                }
                
                else -> {
                    println("알 수 없는 명령입니다. (등록/목록/삭제/수정/빌드/종료)")
                }
            }
        }
    }
}
