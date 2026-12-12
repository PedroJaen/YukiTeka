package com.yukiteka.shared.model

/**
 * A publication date that may omit the month and the day.
 * Validation is performed by the domain validators, not by the constructor,
 * so that invalid input can be reported as a typed validation issue.
 */
data class PartialDate(
    val year: Int,
    val month: Int? = null,
    val day: Int? = null,
)
