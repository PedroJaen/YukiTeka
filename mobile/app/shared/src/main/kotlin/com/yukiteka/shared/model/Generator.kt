package com.yukiteka.shared.model

data class Generator(
    val app: GeneratorApp,
    val version: String,
)

data class Checksum(
    val algorithm: String = ALGORITHM,
    val value: String,
) {
    companion object {
        const val ALGORITHM = "sha256"
    }
}
