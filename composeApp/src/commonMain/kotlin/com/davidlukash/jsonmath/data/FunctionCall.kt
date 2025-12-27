package com.davidlukash.jsonmath.data

import com.davidlukash.jsonmath.createObject
import kotlinx.serialization.Serializable

@Serializable
data class FunctionCall(
    val name: String,
    val arguments: List<Expression>,
)
