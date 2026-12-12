package com.yukiteka.shared.json

import com.yukiteka.shared.model.LibraryDocument
import java.time.DateTimeException
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

class LibraryJsonException(message: String, cause: Throwable? = null) : Exception(message, cause)

object LibraryJson {
    @OptIn(ExperimentalSerializationApi::class)
    val json: Json = Json {
        prettyPrint = true
        explicitNulls = false
        encodeDefaults = false
    }

    fun encode(document: LibraryDocument): String =
        json.encodeToString(LibraryDto.serializer(), document.toDto())

    fun decode(text: String): LibraryDocument {
        return try {
            json.decodeFromString(LibraryDto.serializer(), text).toDomain()
        } catch (error: SerializationException) {
            throw LibraryJsonException("The library JSON could not be parsed.", error)
        } catch (error: DateTimeException) {
            throw LibraryJsonException("The library JSON contains an invalid timestamp.", error)
        } catch (error: IllegalArgumentException) {
            throw LibraryJsonException("The library JSON contains an invalid value.", error)
        }
    }
}
