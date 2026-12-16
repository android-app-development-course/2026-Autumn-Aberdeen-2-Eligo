package com.eligo.android.data

/**
 * 后端统一响应壳。所有 API 返回 { code, message, data }。
 * 需要通过 unwrap() 或 Retrofit 自动解包拿到 data 字段。
 */
data class ApiResponse<T>(
    val code: Int,
    val message: String,
    val data: T?
) {
    fun unwrap(): T {
        if (code != 0 && code != 200) throw ApiException(code, message)
        return data ?: throw ApiException(code, "data is null")
    }
}

class ApiException(val errorCode: Int, message: String) : Exception(message)
