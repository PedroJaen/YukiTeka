package com.yukiteka.shared.model

/**
 * Role of a unit inside a collection.
 *
 * [MAIN] units are the numbered volumes that count towards the published
 * total. [EXTRA] units are specials, guides or double issues that do not count
 * towards that total and may use a free-form label.
 */
enum class UnitType {
    MAIN,
    EXTRA,
}

/**
 * Physical formats owned for a unit. A unit may be owned in more than one
 * format at the same time.
 */
enum class UnitFormat {
    PHYSICAL,
    DIGITAL,
}

/**
 * One collectable unit inside a collection.
 *
 * Ownership, formats and reading status are tracked per unit because a
 * collection can mix physical and digital volumes and each volume is read at
 * its own pace.
 */
data class PublicationUnit(
    val label: String,
    val type: UnitType = UnitType.MAIN,
    val owned: Boolean = true,
    val formats: Set<UnitFormat> = setOf(UnitFormat.PHYSICAL),
    val status: ReadingStatus = ReadingStatus.UNREAD,
)
