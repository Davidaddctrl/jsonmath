package com.davidlukash.jsonmath2

import kotlinx.serialization.Serializable

@Serializable
data class Generic(
    val type: GenericType,
    val condition: Condition? = null,
    val conditionBlock: ConditionBlock? = null,
    val expression: Expression? = null,
    val operation: Operation? = null,
)
