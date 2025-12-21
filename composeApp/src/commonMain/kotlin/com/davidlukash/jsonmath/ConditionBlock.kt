package com.davidlukash.jsonmath

import kotlinx.serialization.Serializable

@Serializable
data class ConditionBlock(
    val operations: List<Pair<Condition, List<Operation>>>
)
