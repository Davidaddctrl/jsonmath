package com.davidlukash.jsonmath

import kotlinx.serialization.Serializable

@Serializable
data class Operation(
    val operation: String,
    val reference: String? = null,
    val arguments: List<Expression>,
)
