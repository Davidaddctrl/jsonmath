package com.davidlukash.jsonmath2

import kotlinx.serialization.Serializable

@Serializable
data class ConditionBlock(
    val operations: List<Pair<Condition, List<Operation>>>
)
