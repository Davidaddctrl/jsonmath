package com.davidlukash.jsonmath.engine.basic

import com.davidlukash.jsonmath.createExpression
import com.davidlukash.jsonmath.createObject
import com.davidlukash.jsonmath.data.Object
import com.davidlukash.jsonmath.data.Expression
import com.davidlukash.jsonmath.data.ExpressionType
import com.davidlukash.jsonmath.data.FunctionCall
import kotlin.collections.plus

abstract class BasicEngine<T : BasicScope> {
    fun evaluateExpression(expression: Expression, scopes: List<T>, origins: List<OriginNode>): Object {
        return withHandling(origins) {
            when (expression.type) {
                ExpressionType.OBJECT -> expression.`object`!!
                ExpressionType.FUNCTIONCALL -> evaluateFunctionCall(expression.functionCall!!, scopes, origins)
            }
        }
    }

    fun evaluateExpressions(
        expressions: List<Expression>,
        scopes: List<T>,
        origins: List<OriginNode>,
        indexLabel: String = "index"
    ): List<Object> {
        return withHandling(origins) {
            createObject( expressions.mapIndexed { index, expression ->
                evaluateExpression(
                    expression,
                    scopes,
                    origins + OriginNode(
                        "${expression.type.toNaturalName()} $indexLabel ${index + 1}",
                        listOf(expression)
                    )
                )
            })
        }.asList()!!
    }

    fun evaluateFunctionCall(functionCall: FunctionCall, scopes: List<T>, origins: List<OriginNode>): Object {
        return withHandling(origins) {
            val functionName = functionCall.name
            val origin = OriginNode("Function Call $functionName", listOf(createExpression(functionCall)))
            val arguments = evaluateExpressions(
                functionCall.arguments,
                scopes,
                origins + origin,
                "argument"
            )
            val value = evaluateFunctionCall(
                functionName,
                arguments,
                scopes,
                origins + origin
            )
            value
        }
    }

    abstract fun evaluateFunctionCall(
        name: String,
        arguments: List<Object>,
        scopes: List<T>,
        origins: List<OriginNode>
    ): Object

    abstract fun withHandling(origins: List<OriginNode>, block: () -> Object): Object
}