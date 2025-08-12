package com.ll

import com.ll.domain.wiseSaying.wiseSaying.controller.WiseSayingController
import com.ll.domain.system.system.controller.SystemController
import com.ll.global.rq.Rq

class App {
    fun run() {
        val wiseSayingController = WiseSayingController()
        val systemController = SystemController()

        println("== 명언 앱 ==")
        while (true) {
            print("명령) ")
            val input = readlnOrNull()!!.trim() //입력으로부터 한 줄을 읽어 들여 공백 제거후 그 결과 반환 , !! << 절대 널 아님을 단언함

            val rq = Rq(input)

            when (rq.action){
                "종료" -> {
                    systemController.actionExit(rq)
                }
                "등록" -> wiseSayingController.actionWrite(rq)
                "목록" -> wiseSayingController.actionList(rq)
                "삭제" -> wiseSayingController.actionDelete(rq)
                "수정" -> wiseSayingController.actionModify(rq)
            }

        }
    }
}


