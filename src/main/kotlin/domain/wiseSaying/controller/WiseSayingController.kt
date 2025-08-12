package com.domain.wiseSaying.controller

import com.global.bean.SingletonScope
import com.global.rq.Rq

class WiseSayingController {
    private val wiseSayingService = SingletonScope.wiseSayingService

    // 등록 명령어처리
    fun actionWrite(rqInput: Rq){
        // 명언 입력 받기
        print("명언 : ")
        val content = readlnOrNull()?.trim() ?: ""
        // 작가 입력 받기
        print("작가 : ")
        val author = readlnOrNull()?.trim() ?: ""

        val wiseSaying = wiseSayingService.write(content, author)
        println("${wiseSaying.id}번 명언이 등록되었습니다.")
    }

    fun actionList(rqInput: Rq){
        println("번호 / 작가 / 명언")
        println("---------------")

        // 등록된 명언 목록 비었을 때
        if (wiseSayingService.isEmpty()) {
            println("등록된 명언이 없습니다.")
            return

        } else {
            // 1. for - in 연산자를 사용
//                for (it in wiseList) {
//                    println("${it.id} / ${it.author} / ${it.content}")
//                }
            // 2. forEach를 사용
            // it은 람다식에서 사용되는 기본 변수명으로, WiseSaying 객체를 나타냄
            wiseSayingService.findAll().forEach {
                println("${it.id} / ${it.author} / ${it.content}")
            }
        }
    }

    // 삭제 명령어 처리
    fun actionDelete(rqInput: Rq) {

        val id = rqInput.getParamValueAsInt("id", 0)

        // default
        if(id == 0){
            println("id를 정확히 입력해 주세요")
            return
        }

        // id에 해당하는 명언 찾기
        // firstOrNull()은 조건에 맞는 첫 번째 요소를 찾고, 없으면 null을 반환
        // it은 WiseSaying 객체를 의미
        val wiseSaying = wiseSayingService.findbyId(id)

        if (wiseSaying == null){
            // 여기는 wiseSaying 변수가 null인 경우 (nullable 타입)
            println("${id}번 명언은 존재하지 않습니다.")
            return
        } else {
            // 여기서부터는 wiseSaying 변수가 nullable이 아님, 스마트 캐스팅
            wiseSayingService.delete(wiseSaying)
            println("${id}번 명언이 삭제되었습니다.")
        }
    }

    // 수정 명령어 처리
    fun actionModify(rqInput: Rq) {
        val id = rqInput.getParamValueAsInt("id", 0)

        // default
        if(id == 0){
            println("id를 정확히 입력해 주세요")
            return
        }

        // id에 해당하는 명언 찾기
        // firstOrNull()은 조건에 맞는 첫 번째 요소를 찾고, 없으면 null을 반환
        // it은 WiseSaying 객체를 의미
        val wiseSaying = wiseSayingService.findbyId(id)

        if (wiseSaying == null){
            // 여기는 wiseSaying 변수가 null인 경우 (nullable 타입)
            println("${id}번 명언은 존재하지 않습니다.")
            return
        } else {
            // 여기서부터는 wiseSaying 변수가 nullable이 아님, 스마트 캐스팅
            println("작가(기존) : ${wiseSaying.author}")
            print("작가(수정) : ")
            val newAuthor = readlnOrNull()!!.trim()

            println("명언(기존) : ${wiseSaying.content}")
            print("명언(수정) : ")
            val newContent = readlnOrNull()!!.trim()

            wiseSayingService.update  (wiseSaying, newAuthor, newContent)
        }
    }
}