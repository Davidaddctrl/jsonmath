package com.davidlukash.jsonmath.data

enum class ObjectType {
    NUMBER,
    BOOLEAN,
    STRING,
    LIST,
    DICTIONARY,
    EXPRESSION,
    NULL;

    fun toNaturalName(): String = when (this) {
        NUMBER -> "Number"
        BOOLEAN -> "Boolean"
        STRING -> "String"
        LIST -> "List"
        DICTIONARY -> "Dictionary"
        EXPRESSION -> "Expression"
        NULL -> "NullType"
    }
}