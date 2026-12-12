package com.yukiteka.shared.validation

object Identifiers {
    private val UUID_PATTERN =
        Regex("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$")
    private val BCP_47_PATTERN = Regex("^[A-Za-z]{2,8}(-[A-Za-z0-9]{1,8})*$")
    private val GENERATOR_VERSION_PATTERN =
        Regex("^[0-9]+\\.[0-9]+\\.[0-9]+(?:[-+][0-9A-Za-z.-]+)?$")
    private val UTC_DATE_TIME_PATTERN =
        Regex("^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(?:\\.\\d{1,9})?Z$")
    private val DRIVE_PREFIX_PATTERN = Regex("^[A-Za-z]:")
    private val CHECKSUM_PATTERN = Regex("^[a-f0-9]{64}$")

    fun isValidUuid(value: String): Boolean = UUID_PATTERN.matches(value)

    fun isValidBcp47(value: String): Boolean = BCP_47_PATTERN.matches(value)

    fun isValidGeneratorVersion(value: String): Boolean =
        GENERATOR_VERSION_PATTERN.matches(value)

    fun isValidUtcDateTime(value: String): Boolean = UTC_DATE_TIME_PATTERN.matches(value)

    fun isValidChecksum(value: String): Boolean = CHECKSUM_PATTERN.matches(value)

    fun isValidIsbn(value: String): Boolean {
        val digits = value.replace("-", "")
        return when (digits.length) {
            10 -> isValidIsbn10(digits)
            13 -> isValidIsbn13(digits)
            else -> false
        }
    }

    fun isValidIssn(value: String): Boolean {
        val digits = value.replace("-", "")
        if (digits.length != 8) return false
        if (!digits.take(7).all(Char::isDigit)) return false
        val check = when (val last = digits.last()) {
            'X', 'x' -> 10
            else -> last.digitToIntOrNull() ?: return false
        }
        val sum = digits.take(7)
            .mapIndexed { index, character -> (8 - index) * character.digitToInt() }
            .sum() + check
        return sum % 11 == 0
    }

    fun isSafeFileName(value: String): Boolean {
        if (value.isBlank() || value.length > 512) return false
        if (value.startsWith("/") || value.startsWith("\\")) return false
        if (DRIVE_PREFIX_PATTERN.containsMatchIn(value)) return false
        return value.split('/', '\\').none { it == ".." }
    }

    private fun isValidIsbn10(digits: String): Boolean {
        if (!digits.take(9).all(Char::isDigit)) return false
        val check = when (val last = digits.last()) {
            'X', 'x' -> 10
            else -> last.digitToIntOrNull() ?: return false
        }
        val sum = digits.take(9)
            .mapIndexed { index, character -> (10 - index) * character.digitToInt() }
            .sum() + check
        return sum % 11 == 0
    }

    private fun isValidIsbn13(digits: String): Boolean {
        if (!digits.all(Char::isDigit)) return false
        val sum = digits.mapIndexed { index, character ->
            val digit = character.digitToInt()
            if (index % 2 == 0) digit else digit * 3
        }.sum()
        return sum % 10 == 0
    }
}
