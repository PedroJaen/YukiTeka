package com.yukiteka.shared.json

import com.networknt.schema.InputFormat
import com.networknt.schema.Schema
import com.networknt.schema.SchemaRegistry
import com.networknt.schema.dialect.Dialects
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class JsonSchemaValidationTest {
    private lateinit var schema: Schema
    private lateinit var exampleText: String

    @Before
    fun setUp() {
        val schemaText = readResource("/library.schema.json")
        exampleText = readResource("/examples/library.example.json")
        val registry = SchemaRegistry.withDialect(Dialects.getDraft202012())
        schema = registry.getSchema(schemaText, InputFormat.JSON)
    }

    @Test
    fun exampleMatchesTheSchema() {
        val errors = validate(exampleText)
        assertTrue(errors.toString(), errors.isEmpty())
    }

    @Test
    fun invalidRatingIsRejected() {
        val root = exampleJson()
        val publications = root["publications"]!!.jsonArray
        val first = publications[0].jsonObject
        val modifiedFirst = JsonObject(first.toMutableMap().apply {
            put("rating", JsonPrimitive(9))
        })
        val modified = JsonObject(root.toMutableMap().apply {
            put("publications", JsonArray(listOf(modifiedFirst) + publications.drop(1)))
        })
        assertTrue(validate(modified.toString()).isNotEmpty())
    }

    @Test
    fun collectionWithInvalidTotalIsRejected() {
        val root = exampleJson()
        val publications = root["publications"]!!.jsonArray
        val collectionIndex = publications.indexOfFirst {
            it.jsonObject["kind"]?.toString() == "\"COLLECTION\""
        }
        val collection = publications[collectionIndex].jsonObject
        val modifiedCollection = JsonObject(collection.toMutableMap().apply {
            put("totalPublished", JsonPrimitive(0))
        })
        val modifiedPublications = publications.toMutableList().apply {
            this[collectionIndex] = modifiedCollection
        }
        val modified = JsonObject(root.toMutableMap().apply {
            put("publications", JsonArray(modifiedPublications))
        })
        assertTrue(validate(modified.toString()).isNotEmpty())
    }

    @Test
    fun standalonePublicationWithUnitsIsRejected() {
        val root = exampleJson()
        val publications = root["publications"]!!.jsonArray
        val first = publications[0].jsonObject
        val modifiedFirst = JsonObject(first.toMutableMap().apply {
            put("units", JsonArray(listOf(JsonObject(mapOf("label" to JsonPrimitive("1"))))))
        })
        val modified = JsonObject(root.toMutableMap().apply {
            put("publications", JsonArray(listOf(modifiedFirst) + publications.drop(1)))
        })
        assertTrue(validate(modified.toString()).isNotEmpty())
    }

    @Test
    fun missingRequiredFieldIsRejected() {
        val root = exampleJson()
        val modified = JsonObject(root.toMutableMap().apply { remove("publications") })
        assertTrue(validate(modified.toString()).isNotEmpty())
    }

    @Test
    fun unknownRootPropertyIsRejected() {
        val root = exampleJson()
        val modified = JsonObject(root.toMutableMap().apply {
            put("unexpected", JsonPrimitive(true))
        })
        assertTrue(validate(modified.toString()).isNotEmpty())
    }

    @Test
    fun invalidTimestampFormatIsRejected() {
        val root = exampleJson()
        val modified = JsonObject(root.toMutableMap().apply {
            put("createdAt", JsonPrimitive("2026-12-01 09:00:00"))
        })
        assertTrue(validate(modified.toString()).isNotEmpty())
    }

    private fun validate(instance: String) = schema.validate(
        instance,
        InputFormat.JSON,
    ) { executionContext ->
        executionContext.executionConfig { config ->
            config.formatAssertionsEnabled(true)
        }
    }

    private fun exampleJson(): JsonObject = Json.parseToJsonElement(exampleText).jsonObject

    private fun readResource(path: String): String =
        checkNotNull(javaClass.getResourceAsStream(path)) { "Missing test resource: $path" }
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
}
