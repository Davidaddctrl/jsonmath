package com.davidlukash.jsonmath.dsl

import com.davidlukash.jsonmath.data.Expression
import com.davidlukash.jsonmath.data.FunctionCall
import com.davidlukash.jsonmath.createExpression
import com.davidlukash.jsonmath.createNullObject
import com.davidlukash.jsonmath.createObject
import com.ionspin.kotlin.bignum.decimal.BigDecimal

@BuilderDSLMarker
open class ExpressionListBuilder {
    val expressions: MutableList<Expression> = mutableListOf()

    fun appendNumber(number: String) {
        expressions.add(createExpression(createObject(number.let { BigDecimal.parseString(number) })))
    }

    fun appendBoolean(boolean: Boolean) {
        expressions.add(createExpression(createObject(boolean)))
    }

    fun appendString(string: String) {
        expressions.add(createExpression(createObject(string)))
    }

    fun appendList(builder: (ObjectListBuilder.() -> Unit)) {
        val objectListBuilder = ObjectListBuilder()
        builder.invoke(objectListBuilder)
        expressions.add(createExpression(createObject(objectListBuilder.list)))
    }

    fun appendDictionary(builder: (ObjectDictionaryBuilder.() -> Unit)) {
        val objectDictionaryBuilder = ObjectDictionaryBuilder()
        builder.invoke(objectDictionaryBuilder)
        expressions.add(createExpression(createObject(objectDictionaryBuilder.dictionary)))
    }

    fun appendExpression(builder: (ExpressionBuilder.() -> Unit)) {
        val expressionBuilder = ExpressionBuilder()
        builder.invoke(expressionBuilder)
        expressions.add(createExpression(createObject(expressionBuilder.expression)))
    }

    fun appendFunction(builder: FunctionBuilder.() -> Unit) {
        val functionBuilder = FunctionBuilder()
        functionBuilder.builder()
        expressions.add(
            createExpression(
                FunctionCall(
                    name = functionBuilder.name,
                    arguments = functionBuilder.expressions
                )
            )
        )
    }

    fun appendNullObject() {
        expressions.add(createExpression(createNullObject()))
    }
}
