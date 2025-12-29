package com.davidlukash.jsonmath

import com.davidlukash.jsonmath.data.Expression
import com.davidlukash.jsonmath.data.ExpressionType
import com.davidlukash.jsonmath.data.FunctionCall
import com.davidlukash.jsonmath.data.Object
import com.davidlukash.jsonmath.data.ObjectType
import com.davidlukash.jsonmath.dsl.ExpressionBuilder
import com.davidlukash.jsonmath.dsl.ExpressionListBuilder
import com.davidlukash.jsonmath.dsl.FunctionBuilder
import com.davidlukash.jsonmath.dsl.ObjectBuilder
import com.ionspin.kotlin.bignum.decimal.BigDecimal

fun createObject(value: BigDecimal?): Object {
    return value?.let {
        Object(
            objectType = ObjectType.NUMBER,
            number = value.toPlainString()
        )
    } ?: createNullObject()
}

fun createObject(boolean: Boolean?): Object {
    return boolean?.let {
        Object(
            objectType = ObjectType.BOOLEAN,
            boolean = boolean
        )
    } ?: createNullObject()
}

fun createObject(string: String?): Object {
    return string?.let {
        Object(
            objectType = ObjectType.STRING,
            string = string
        )
    } ?: createNullObject()
}

fun createObject(list: List<Object>?): Object {
    return list?.let {
        Object(
            objectType = ObjectType.LIST,
            list = list
        )
    } ?: createNullObject()
}

fun createObject(dictionary: Map<Object, Object>?): Object {
    return dictionary?.let {
        Object(
            objectType = ObjectType.DICTIONARY,
            dictionary = dictionary
        )
    } ?: createNullObject()
}

fun createObject(expression: Expression?): Object {
    return expression?.let {
        Object(
            objectType = ObjectType.EXPRESSION,
            expression = expression
        )
    } ?: createNullObject()
}

fun createNullObject(): Object {
    return Object(
        objectType = ObjectType.NULL,
    )
}

fun createExpression(obj: Object): Expression = Expression(
    type = ExpressionType.OBJECT,
    `object` = obj
)

fun createExpression(functionCall: FunctionCall): Expression = Expression(
    type = ExpressionType.FUNCTIONCALL,
    functionCall = functionCall
)

fun buildExpression(builder: ExpressionBuilder.() -> Unit): Expression {
    val expressionBuilder = ExpressionBuilder()
    expressionBuilder.builder()
    return expressionBuilder.expression
}

fun buildExpressionList(builder: ExpressionListBuilder.() -> Unit): List<Expression> {
    val expressionListBuilder = ExpressionListBuilder()
    expressionListBuilder.builder()
    return expressionListBuilder.expressions
}

fun buildFunction(builder: FunctionBuilder.() -> Unit): FunctionCall {
    val functionBuilder = FunctionBuilder()
    functionBuilder.builder()
    return FunctionCall(
        name = functionBuilder.name,
        arguments = functionBuilder.expressions
    )
}

fun buildObject(builder: ObjectBuilder.() -> Unit): Object {
    val objectBuilder = ObjectBuilder()
    objectBuilder.builder()
    return objectBuilder.obj
}