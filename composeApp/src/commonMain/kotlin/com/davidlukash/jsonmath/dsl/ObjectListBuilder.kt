package com.davidlukash.jsonmath.dsl

import com.davidlukash.jsonmath.data.FunctionCall
import com.davidlukash.jsonmath.data.Object
import com.davidlukash.jsonmath.createExpression
import com.davidlukash.jsonmath.createNullObject
import com.davidlukash.jsonmath.createObject
import com.ionspin.kotlin.bignum.decimal.BigDecimal

@BuilderDSLMarker
class ObjectListBuilder {
    val list: MutableList<Object> = mutableListOf()

    fun appendNumber(number: String) {
        list.add(createObject(BigDecimal.parseString(number)))
    }

    fun appendBoolean(boolean: Boolean) {
        list.add(createObject(boolean))
    }

    fun appendString(string: String) {
        list.add(createObject(string))
    }

    fun appendList(builder: (ObjectListBuilder.() -> Unit)) {
        val objectListBuilder = ObjectListBuilder()
        builder.invoke(objectListBuilder)
        list.add(createObject(objectListBuilder.list))
    }

    fun appendDictionary(builder: (ObjectDictionaryBuilder.() -> Unit)) {
        val objectDictionaryBuilder = ObjectDictionaryBuilder()
        builder.invoke(objectDictionaryBuilder)
        list.add(createObject(objectDictionaryBuilder.dictionary))
    }

    fun appendExpression(builder: (ExpressionBuilder.() -> Unit)) {
        val expressionBuilder = ExpressionBuilder()
        builder.invoke(expressionBuilder)
        list.add(createObject(expressionBuilder.expression))
    }

    fun appendFunction(builder: (FunctionBuilder.() -> Unit)) {
        val functionBuilder = FunctionBuilder()
        builder.invoke(functionBuilder)
        list.add(createObject(createExpression(FunctionCall(functionBuilder.name, functionBuilder.expressions))))
    }

    fun appendNullObject() {
        list.add(createNullObject())
    }
}
