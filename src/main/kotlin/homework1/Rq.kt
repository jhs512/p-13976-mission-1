package com.back.homework1

class Rq(cmd: String) {
    val action: String
    private val paramMap = mutableMapOf<String, String>()

    init {
        val cmdBits = cmd.split("?", limit = 2)
        action = cmdBits[0].trim()

        if (cmdBits.size == 2) {
            val queryBits = cmdBits[1].split("&")
            for (bit in queryBits) {
                val kv = bit.split("=", limit = 2)
                if (kv.size == 2) paramMap[kv[0].trim()] = kv[1].trim()
            }
        }
    }

    private fun getParamValue(name: String): String? = paramMap[name]

    fun getParamValueAsInt(name: String, default: Int): Int =
        getParamValue(name)?.toIntOrNull() ?: default
}
