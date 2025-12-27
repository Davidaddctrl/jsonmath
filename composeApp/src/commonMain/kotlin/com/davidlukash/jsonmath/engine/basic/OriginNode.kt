package com.davidlukash.jsonmath.engine.basic

import com.davidlukash.jsonmath.createNullObject
import com.davidlukash.jsonmath.createObject
import com.davidlukash.jsonmath.data.Expression
import com.davidlukash.jsonmath.data.Object
import kotlinx.serialization.Serializable

@Serializable
data class OriginNode(
    val name: String,
    val code: List<Expression> = listOf(),
) {
    fun toObject(): Object = createObject(
        mapOf(
            createObject("name") to createObject(name),
            createObject("code") to createObject(code.map { createObject(it) }),
        )
    )
}

fun List<OriginNode>.toTraceString() = this.reversed().joinToString("\n", prefix = "\n") { "    at ${it.name}" }