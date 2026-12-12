package com.yukiteka.shared.json

import com.yukiteka.shared.model.LibraryDocument
import com.yukiteka.shared.model.Publication
import java.security.MessageDigest
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

object LibraryChecksum {
    fun compute(publications: List<Publication>): String {
        val element = CanonicalJson.encodeToElement(
            publications.map(Publication::toDto),
            ListSerializer(PublicationDto.serializer()),
        )
        return CanonicalJson.sha256(CanonicalJson.encode(element))
    }

    fun matches(document: LibraryDocument): Boolean {
        val expected = document.checksum?.value ?: return true
        return expected == compute(document.publications)
    }
}

internal object CanonicalJson {
    @OptIn(ExperimentalSerializationApi::class)
    private val json: Json = Json {
        explicitNulls = false
    }

    fun <T> encodeToElement(value: T, serializer: kotlinx.serialization.KSerializer<T>): JsonElement =
        json.encodeToJsonElement(serializer, value)

    fun encode(element: JsonElement): String =
        json.encodeToString(JsonElement.serializer(), sortKeys(element))

    fun sha256(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray(Charsets.UTF_8))
        return buildString(digest.size * 2) {
            digest.forEach { byte ->
                append(HEX_DIGITS[(byte.toInt() shr 4) and 0x0F])
                append(HEX_DIGITS[byte.toInt() and 0x0F])
            }
        }
    }

    private fun sortKeys(element: JsonElement): JsonElement = when (element) {
        is JsonObject -> {
            val sorted = element.entries.sortedWith { first, second ->
                compareCodePoints(first.key, second.key)
            }
            JsonObject(sorted.associate { (key, value) -> key to sortKeys(value) })
        }
        is JsonArray -> JsonArray(element.map(::sortKeys))
        else -> element
    }

    private fun compareCodePoints(first: String, second: String): Int {
        var firstIndex = 0
        var secondIndex = 0
        while (firstIndex < first.length && secondIndex < second.length) {
            val firstCodePoint = first.codePointAt(firstIndex)
            val secondCodePoint = second.codePointAt(secondIndex)
            if (firstCodePoint != secondCodePoint) {
                return firstCodePoint.compareTo(secondCodePoint)
            }
            firstIndex += Character.charCount(firstCodePoint)
            secondIndex += Character.charCount(secondCodePoint)
        }
        return (first.length - firstIndex).compareTo(second.length - secondIndex)
    }

    private const val HEX_DIGITS = "0123456789abcdef"
}
