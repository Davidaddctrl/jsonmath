package com.davidlukash.jsonmath.data

enum class ExpressionType {
    OBJECT,
    FUNCTIONCALL;

    fun toNaturalName(): String = when (this) {
        OBJECT -> "Object"
        FUNCTIONCALL -> "Function Call"
    }
}