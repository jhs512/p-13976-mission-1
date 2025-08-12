package com.global.rq

class Rq(cmd: String) {
    val action: String
    private val paramMap = mutableMapOf<String, String>()

    // cmd 예시: "삭제?id=1&name=John"
    init {
        val cmdBits = cmd.split("?", limit = 2)
        // action = "삭제"
        action = cmdBits[0].trim()

        // cmdBits[1] = "id=1&name=John"
        if(cmdBits.size == 2) {

            // queryStr = "id=1&name=John"
            val queryStr = cmdBits[1]

            // 파라미터 부분을 &로 분리하여 paramMap에 저장
            // queryBits = ["id=1", "name=John"]
            val queryBits = queryStr.split("&")

            // queryParamBits = ["id", "1"] or ["name", "John"]
            for (queryBit in queryBits){

                // queryBit 예시: "id=1" 또는 "name=John"
                val queryParamBits = queryBit.split("=", limit = 2)

                // queryParamBits가 2개가 아니면 무시
                // 예: "id=1&name" 또는 "id=1&name="
                // 이런 경우는 파라미터가 잘못된 것이므로 무시
                if (queryParamBits.size != 2) {
                    continue
                }

                // 파라미터 이름과 값을 분리하여 paramMap에 저장
                val paramName = queryParamBits[0].trim()
                val paramValue = queryParamBits[1].trim()

                // paramName에 해당하는 값 저장
                // 예: paramMap["id"] = "1", paramMap["name"] = "John"
                paramMap[paramName] = paramValue
            }
        }
    }

    // 파라미터 이름에 해당하는 값을 반환
    private fun getParamValue(name: String): String? {
        return paramMap[name]
    }

    // 파라미터 이름에 해당하는 값을 반환, 없으면 default 값을 반환
    fun getParamValueAsInt(name: String, default: Int): Int {

        val paramValue = getParamValue(name) ?: return default

        // paramValue가 null이 아니면, Int로 변환 시도
        return try {
            paramValue.toInt()
        } catch (e: NumberFormatException){
            default
        }
    }
}