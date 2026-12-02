package com.masroufati.core.model

sealed interface DataResult<out T> {
    data class Success<T>(val data: T) : DataResult<T>
    data class Error(val reason: DataErrorReason) : DataResult<Nothing>
}

enum class DataErrorReason {
    STORAGE_READ,
    STORAGE_WRITE,
    NOT_FOUND,
    INVALID_INPUT,
}
