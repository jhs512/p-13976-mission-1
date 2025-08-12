package com.ll.domain


import com.ll.domain.wiseSaying.App
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.PrintStream

object TestRunner {
    fun run(input: String): String {
        val originalOut = System.out
        val originalIn = System.`in`

        val outputStream = ByteArrayOutputStream()
        val inputStream = ByteArrayInputStream(processInput(input).toByteArray())

        System.setOut(PrintStream(outputStream))
        System.setIn(inputStream)

        return try {
            val app = App()
            app.run()
            outputStream.toString()
        } finally {
            System.setOut(originalOut)
            System.setIn(originalIn)
        }
    }

    private fun processInput(input: String): String {
        val lines = input.trimIndent().split("\n").filter { it.isNotBlank() }
        return lines.joinToString("\n") + "\n종료\n"
    }

    fun makeSampleData(count: Int) {
        val commands = mutableListOf<String>()
        for (i in 1..count) {
            commands.add("등록")
            commands.add("명언 $i")
            commands.add("작자미상")
        }
        run(commands.joinToString("\n"))
    }
}