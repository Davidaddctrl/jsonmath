package com.davidlukash.jsonmath2

data class Operation(
    val operation: String,
    val reference: String?,
    val arguments: List<Expression>,
)
