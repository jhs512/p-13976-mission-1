package homework2.back.controller

import homework2.back.service.WiseSayingService

class WiseSayingController(private val service: WiseSayingService) {
    
    // 명언 등록
    fun register() {
        print("명언 : ")
        val content = readlnOrNull()?.trim().orEmpty()
        print("작가 : ")
        val author = readlnOrNull()?.trim().orEmpty()
        
        val wiseSaying = service.register(content, author)
        println("${wiseSaying.id}번 명언이 등록되었습니다.")
    }
    
    // 목록 출력 (페이징 + 검색 기능)
    fun list(keywordType: String?, keyword: String?, page: Int) {
        // 검색 조건 출력
        if (!keyword.isNullOrBlank() && !keywordType.isNullOrBlank()) {
            println("----------------------")
            println("검색타입 : $keywordType")
            println("검색어 : $keyword")
        }
        
        println("번호 / 작가 / 명언")
        println("----------------------")
        
        // 페이징된 결과 조회
        val pageResult = if (keyword.isNullOrBlank()) {
            service.findAllWithPaging(page)
        } else {
            service.findByKeywordWithPaging(keywordType, keyword, page)
        }
        
        // 명언 목록 출력
        pageResult.content.forEach {
            println("${it.id} / ${it.author} / ${it.content}")
        }
        
        // 페이지 정보 출력
        println("----------------------")
        print("페이지 : ")
        for (i in 1..pageResult.totalPages) {
            if (i == pageResult.pageNo) {
                print("[$i]")
            } else {
                print("$i")
            }
            if (i < pageResult.totalPages) {
                print(" / ")
            }
        }
        println()
    }
    
    // 명언 삭제
    fun delete(id: Int) {
        if (id == 0) {
            println("id를 입력해주세요. 예) 삭제?id=1")
            return
        }
        
        val success = service.delete(id)
        if (success) {
            println("${id}번 명언을 삭제하였습니다.")
        } else {
            println("${id}번 명언은 존재하지 않습니다.")
        }
    }
    
    // 명언 수정
    fun modify(id: Int) {
        if (id == 0) {
            println("id를 입력해주세요. 예) 수정?id=1")
            return
        }
        
        val wiseSaying = service.findById(id)
        if (wiseSaying == null) {
            println("${id}번 명언은 존재하지 않습니다.")
            return
        }
        
        println("명언(기존) : ${wiseSaying.content}")
        print("명언 : ")
        val newContent = readlnOrNull()?.trim().orEmpty()
        
        println("작가(기존) : ${wiseSaying.author}")
        print("작가 : ")
        val newAuthor = readlnOrNull()?.trim().orEmpty()
        
        service.modify(id, newContent, newAuthor)
        println("${id}번 명언을 수정하였습니다.")
    }
    
    // 빌드
    fun build() {
        service.build()
        println("data.json 파일의 내용이 갱신되었습니다.")
    }
}
