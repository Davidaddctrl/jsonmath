package com.davidlukash.jsonmath.data

import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.serialization.Serializable

@Serializable
data class Object(
    val objectType: ObjectType,
    val number: String? = null,
    val boolean: Boolean? = null,
    val string: String? = null,
    val list: List<Object>? = null,
    val dictionary: Map<Object, Object>? = null,
    val expression: Expression? = null,
) {
    fun asNumber(): BigDecimal? =
        if (objectType == ObjectType.NUMBER) number?.let { BigDecimal.parseString(it) } else null

    fun asBoolean(): Boolean? =
        if (objectType == ObjectType.BOOLEAN) boolean else null

    fun asString(): String? =
        if (objectType == ObjectType.STRING) string else null

    fun asList(): List<Object>? =
        if (objectType == ObjectType.LIST) list else null

    fun asDictionary(): Map<Object, Object>? =
        if (objectType == ObjectType.DICTIONARY) dictionary else null

    fun asExpression(): Expression? =
        if (objectType == ObjectType.EXPRESSION) expression else null

    override fun toString(): String = """Object(${
        when (objectType) {
            ObjectType.NUMBER -> number
            ObjectType.BOOLEAN -> boolean
            ObjectType.STRING -> "\"$string\""
            ObjectType.LIST -> list
            ObjectType.DICTIONARY -> dictionary
            ObjectType.EXPRESSION -> expression
            ObjectType.NULL -> null
        }.toString()
    })"""

    fun toLanguageString(): String =
        when (objectType) {
            ObjectType.NUMBER -> number!!
            ObjectType.BOOLEAN -> boolean!!
            ObjectType.STRING -> string!!
            ObjectType.LIST -> list!!.toLanguageString()
            ObjectType.DICTIONARY -> dictionary!!.toLanguageString()
            ObjectType.EXPRESSION -> expression!!
            ObjectType.NULL -> "null"
        }.toString()

}

fun List<Object>.toLanguageString(): String =
    this.joinToString(", ", prefix = "[", postfix = "]") { it.toLanguageString() }

fun Map<Object, Object>.toLanguageString(): String = this.entries.joinToString(
    ", ",
    prefix = "[",
    postfix = "]"
) { "${it.key.toLanguageString()}: ${it.value.toLanguageString()}" }