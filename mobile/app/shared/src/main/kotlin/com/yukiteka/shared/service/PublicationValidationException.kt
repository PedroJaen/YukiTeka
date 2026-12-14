package com.yukiteka.shared.service

import com.yukiteka.shared.validation.ValidationIssue

/**
 * Raised when a draft cannot be persisted because it violates domain rules.
 *
 * The issues are field-scoped and can be rendered next to the offending form
 * field without leaking storage or platform details.
 */
class PublicationValidationException(
    val issues: List<ValidationIssue>,
) : Exception("Publication draft has ${issues.size} validation issue(s).")
