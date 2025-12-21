package com.davidlukash.jsonmath2

import kotlinx.serialization.Serializable

@Serializable
data class Expression(
    val type: ExpressionType,
    val expression: String? = null,
    val condition: Condition? = null,
    val conditionBlock: ConditionBlock? = null,
    val operation: Operation? = null,
)
