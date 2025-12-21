package com.davidlukash.jsonmath2

import kotlinx.serialization.Serializable

@Serializable
data class Condition(
    val condition: String,
    val arguments: List<Expression>
)