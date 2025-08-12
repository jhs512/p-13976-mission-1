package com.ll.wiseSaying

class Rq(cmd: String){
    val command: String
    val querySet = mutableMapOf<String, String>()

    init {
        val queryList = cmd.split("?", limit = 2)
        command = queryList[0]

        val queryString = if (queryList.size > 1) queryList[1] else ""

        if (queryString.isNotEmpty()) {
            queryString.split("&").forEach { query ->
                val parts = query.split("=")
                if (parts.size == 2) {
                    querySet[parts[0]] = parts[1]
                }
            }
        }

    }

    fun getParamString(key: String): String? = querySet[key]

    fun getParamInt(key: String): Int? = querySet[key]?.toIntOrNull()
}