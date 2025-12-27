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

fun createObject(value: BigDecimal): Object {
    return Object(
        objectType = ObjectType.NUMBER,
        number = value.toPlainString()
    )
}

fun createObject(boolean: Boolean): Object {
    return Object(
        objectType = ObjectType.BOOLEAN,
        boolean = boolean
    )
}

fun createObject(string: String): Object {
    return Object(
        objectType = ObjectType.STRING,
        string = string
    )
}

fun createObject(list: List<Object>): Object {
    return Object(
        objectType = ObjectType.LIST,
        list = list
    )
}

fun createObject(dictionary: Map<Object, Object>): Object {
    return Object(
        objectType = ObjectType.DICTIONARY,
        dictionary = dictionary
    )
}

fun createObject(expression: Expression): Object {
    return Object(
        objectType = ObjectType.EXPRESSION,
        expression = expression
    )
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