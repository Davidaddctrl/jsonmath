package com.davidlukash.jsonmath2

data class Expression(
    val type: ExpressionType,
    val expression: String?,
    val condition: Condition?,
    val operation: Operation?,
)
