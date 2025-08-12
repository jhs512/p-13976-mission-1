package com.ll.global.rq

class Rq(cmd: String) {
    val action: String
    private val paramMap = mutableMapOf<String, String>()

    init{
        val params = cmd.split("?", limit = 2)
        action = params[0].trim()

        if(params.size == 2){
            val queryStr = params[1]
            val queryParams = queryStr.split("&")

            for (queryParam in queryParams){
                val queryParamBits = queryParam.split("=", limit = 2)

                if(queryParamBits.size != 2)
                    continue

                val queryName = queryParamBits[0].trim()
                val queryValue = queryParamBits[1].trim()

                paramMap[queryName] = queryValue
            }
        }

    }

    private fun getParamValue(name: String): String? {
        return paramMap[name]
    }

    fun getParamValueAsInt(name: String, default: Int): Int{
        val paramValue = getParamValue(name) ?: return default

        return try{
            paramValue.toInt()
        } catch (e: NumberFormatException) {
            default
        }
    }
}