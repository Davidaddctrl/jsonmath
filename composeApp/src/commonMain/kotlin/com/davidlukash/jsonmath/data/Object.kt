package com.davidlukash.jsonmath.data

import com.davidlukash.jsonmath.engine.normal.LanguageException
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import com.ionspin.kotlin.bignum.decimal.toBigDecimal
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


    fun asInteger(): BigDecimal? {
        if (objectType != ObjectType.NUMBER) {
            return null
        }
        val value = number!!.toBigDecimal()
        if (!value.isWholeNumber()) {
            return null
        }
        return value
    }

    fun asBoolean(): Boolean? =
        if (objectType == ObjectType.BOOLEAN) boolean!! else null

    fun asString(): String? =
        if (objectType == ObjectType.STRING) string!! else null

    fun asList(): List<Object>? =
        if (objectType == ObjectType.LIST) list!! else null

    fun asDictionary(): Map<Object, Object>? =
        if (objectType == ObjectType.DICTIONARY) dictionary!! else null

    fun asExpression(): Expression? =
        if (objectType == ObjectType.EXPRESSION) expression!! else null

    fun asNumber(preMessage: String): BigDecimal {
        if (objectType != ObjectType.NUMBER) {
            throw LanguageException("$preMessage must be a Number", "InvalidTypeException")
        }
        return number!!.toBigDecimal()
    }

    fun asInteger(preMessage: String): BigDecimal {
        if (objectType != ObjectType.NUMBER) {
            throw LanguageException("$preMessage must be an Integer", "InvalidTypeException")
        }
        val value = number!!.toBigDecimal()
        if (!value.isWholeNumber()) {
            throw LanguageException("$preMessage must be an Integer", "InvalidTypeException")
        }
        return value
    }

    fun asBoolean(preMessage: String): Boolean {
        if (objectType != ObjectType.BOOLEAN) {
            throw LanguageException("$preMessage must be a Boolean", "InvalidTypeException")
        }
        return boolean!!
    }

    fun asString(preMessage: String): String {
        if (objectType != ObjectType.STRING) {
            throw LanguageException("$preMessage must be a String", "InvalidTypeException")
        }
        return string!!
    }

    fun asList(preMessage: String): List<Object> {
        if (objectType != ObjectType.LIST) {
            throw LanguageException("$preMessage must be a List", "InvalidTypeException")
        }
        return list!!
    }

    fun asDictionary(preMessage: String): Map<Object, Object> {
        if (objectType != ObjectType.DICTIONARY) {
            throw LanguageException("$preMessage must be a Dictionary", "InvalidTypeException")
        }
        return dictionary!!
    }

    fun asExpression(preMessage: String): Expression {
        if (objectType != ObjectType.EXPRESSION) {
            throw LanguageException("$preMessage must be an Expression", "InvalidTypeException")
        }
        return expression!!
    }
    
    fun asNullableNumber(preMessage: String): BigDecimal? {
        if (objectType == ObjectType.NULL) return null
        if (objectType != ObjectType.NUMBER) {
            throw LanguageException("$preMessage must be a Number?", "InvalidTypeException")
        }
        return number!!.toBigDecimal()
    }
    
    fun asNullableInteger(preMessage: String): BigDecimal? {
        if (objectType == ObjectType.NULL) return null
        if (objectType != ObjectType.NUMBER) {
            throw LanguageException("$preMessage must be an Integer?", "InvalidTypeException")
        }
        val value = number!!.toBigDecimal()
        if (!value.isWholeNumber()) {
            throw LanguageException("$preMessage must be an Integer?", "InvalidTypeException")
        }
        return value
    }

    fun asNullableBoolean(preMessage: String): Boolean? {
        if (objectType == ObjectType.NULL) return null
        if (objectType != ObjectType.BOOLEAN) {
            throw LanguageException("$preMessage must be a Boolean?", "InvalidTypeException")
        }
        return boolean!!
    }

    fun asNullableString(preMessage: String): String? {
        if (objectType == ObjectType.NULL) return null
        if (objectType != ObjectType.STRING) {
            throw LanguageException("$preMessage must be a String?", "InvalidTypeException")
        }
        return string!!
    }

    fun asNullableList(preMessage: String): List<Object>? {
        if (objectType == ObjectType.NULL) return null
        if (objectType != ObjectType.LIST) {
            throw LanguageException("$preMessage must be a List?", "InvalidTypeException")
        }
        return list!!
    }

    fun asNullableDictionary(preMessage: String): Map<Object, Object>? {
        if (objectType == ObjectType.NULL) return null
        if (objectType != ObjectType.DICTIONARY) {
            throw LanguageException("$preMessage must be a Dictionary?", "InvalidTypeException")
        }
        return dictionary!!
    }

    fun asNullableExpression(preMessage: String): Expression? {
        if (objectType == ObjectType.NULL) return null
        if (objectType != ObjectType.EXPRESSION) {
            throw LanguageException("$preMessage must be an Expression?", "InvalidTypeException")
        }
        return expression!!
    }

    override fun toString(): String = """Object(${
        when (objectType) {
            ObjectType.NUMBER -> number
            ObjectType.BOOLEAN -> boolean
            ObjectType.STRING -> string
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