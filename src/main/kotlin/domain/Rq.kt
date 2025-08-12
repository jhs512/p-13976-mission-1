package com.domain

class Rq(command: String) {
    val params: Map<String, Any>
    val action: String

    init {
        val parts = command.split("?", limit = 2)
        action = parts[0].trim()
        params = if (parts.size > 1) {
            parseParams(parts[1])
        } else {
            emptyMap()
        }
    }

    val id: Int?
        get() = params["id"] as? Int

    private fun parseParams(queryString: String): Map<String, Any> {
        return queryString
            .split("&")
            .mapNotNull { param ->
                val keyValue = param.split("=", limit = 2)
                if (keyValue.size == 2) {
                    val key = keyValue[0].trim()
                    val value = keyValue[1].trim()
                    val typedValue = value.toIntOrNull() ?: value
                    key to typedValue
                } else {
                    null
                }
            }
            .toMap()
    }
}