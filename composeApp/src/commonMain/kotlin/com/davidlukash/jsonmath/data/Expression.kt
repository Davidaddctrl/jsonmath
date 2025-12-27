package com.davidlukash.jsonmath.data

import kotlinx.serialization.Serializable

@Serializable
data class Expression(
    val type: ExpressionType,
    val `object`: Object? = null,
    val functionCall: FunctionCall? = null,
) {
    override fun toString(): String = """Expression(${
        when (type) {
            ExpressionType.OBJECT -> `object`!!
            ExpressionType.FUNCTIONCALL -> functionCall!!
        }
    })"""
}
