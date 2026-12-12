package com.yukiteka.shared.validation

enum class ValidationCode {
    REQUIRED,
    TOO_SHORT,
    TOO_LONG,
    OUT_OF_RANGE,
    INVALID_FORMAT,
    INVALID_CHECKSUM,
    INVALID_RELATION,
    DUPLICATE_VALUE,
    DUPLICATE_ID,
    UNSUPPORTED_VERSION,
}

data class ValidationIssue(
    val field: String,
    val code: ValidationCode,
    val message: String,
)
