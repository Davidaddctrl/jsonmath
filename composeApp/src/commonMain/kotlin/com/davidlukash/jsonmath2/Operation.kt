package com.davidlukash.jsonmath2

data class Operation(
    val operation: String,
    val reference: String? = null,
    val arguments: List<Expression>,
)
