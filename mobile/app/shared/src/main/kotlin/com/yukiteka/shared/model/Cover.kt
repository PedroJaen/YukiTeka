package com.yukiteka.shared.model

data class Cover(
    val kind: CoverKind,
    val url: String? = null,
    val fileName: String? = null,
)
