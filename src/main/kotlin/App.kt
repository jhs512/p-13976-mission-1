package com.ll.wiseSaying


class App(private val context: AppContext) {
    private val controller = context.controller

    fun run() {
        println("== 명언 앱 ==")

        while (true) {
            print("명령) ")
            val cmd = readLine()?.trim() ?: continue
            if (cmd.isEmpty()) continue

            val rq = Rq(cmd)
            controller.handle(rq)

            if (rq.command == "종료") {
                break
            }

        }

    }
}
