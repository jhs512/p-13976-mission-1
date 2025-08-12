package com.global.app

import com.global.bean.SingletonScope.systemController
import com.global.bean.SingletonScope.wiseSayingController
import com.global.rq.Rq

class App {

    fun run(){

        println("== 명언 앱 ==")

        // 무한 루프 시작
        while(true) {
            print("명령) ")

            val input = readlnOrNull()?.trim() ?: ""

            // rq 객체 생성
            // Rq 클래스는 명령어를 파싱하는 역할
            val rqInput = Rq(input)

            // if 대신 when으로 처리
            when (rqInput.action){
                "종료" -> {
                    systemController.actionExit(rqInput)
                    break
                }
                "등록" -> wiseSayingController.actionWrite(rqInput)
                "목록" -> wiseSayingController.actionList(rqInput)
                "삭제" -> wiseSayingController.actionDelete(rqInput)
                "수정" -> wiseSayingController.actionModify(rqInput)
            }
        }
    }
}