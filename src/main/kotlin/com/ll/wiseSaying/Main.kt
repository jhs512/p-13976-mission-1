package com.ll.wiseSaying

import java.util.Scanner

fun main() {
    val repo = WiseSayingRepository()
    val service = WiseSayingService(repo)
    val scanner = Scanner(System.`in`)
    val controller = WiseSayingController(service, scanner)
    val app = App(controller, scanner)
    app.run()
    scanner.close()
}