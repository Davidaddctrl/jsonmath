package com.davidlukash.jsonmath.dsl

import com.davidlukash.jsonmath.data.Object
import com.davidlukash.jsonmath.createNullObject
import com.davidlukash.jsonmath.createObject
import com.ionspin.kotlin.bignum.decimal.BigDecimal

@BuilderDSLMarker
class ObjectBuilder {
    lateinit var obj: Object

    fun number(number: String) {
        obj = createObject(BigDecimal.parseString(number))
    }

    fun boolean(boolean: Boolean) {
        obj = createObject(boolean)
    }

    fun string(string: String) {
        obj = createObject(string)
    }

    fun list(builder: (ObjectListBuilder.() -> Unit)) {
        val objectListBuilder = ObjectListBuilder()
        builder.invoke(objectListBuilder)
        obj = createObject(objectListBuilder.list)
    }

    fun dictionary(builder: (ObjectDictionaryBuilder.() -> Unit)) {
        val objectDictionaryBuilder = ObjectDictionaryBuilder()
        builder.invoke(objectDictionaryBuilder)
        obj = createObject(objectDictionaryBuilder.dictionary)
    }

    fun expression(builder: (ExpressionBuilder.() -> Unit)) {
        val expressionBuilder = ExpressionBuilder()
        builder.invoke(expressionBuilder)
        obj = createObject(expressionBuilder.expression)
    }

    fun nullObject() {
        obj = createNullObject()
    }
}