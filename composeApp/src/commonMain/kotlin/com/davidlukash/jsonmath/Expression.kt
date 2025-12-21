package com.davidlukash.jsonmath

import kotlinx.serialization.Serializable

@Serializable
data class Expression(
    val type: ExpressionType,
    val reference: String? = null,
    val number: String? = null,
    val condition: Condition? = null,
    val conditionBlock: ConditionBlock? = null,
    val operation: Operation? = null,
)
