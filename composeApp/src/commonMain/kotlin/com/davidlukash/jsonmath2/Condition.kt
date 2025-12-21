package com.davidlukash.jsonmath2

import kotlinx.serialization.Serializable

@Serializable
data class Condition(
    val name: String,
    val arguments: List<Expression>
)