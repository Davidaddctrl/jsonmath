package com.davidlukash.jsonmath.dsl

import com.davidlukash.jsonmath.data.Expression
import com.davidlukash.jsonmath.data.FunctionCall
import com.davidlukash.jsonmath.createExpression

@BuilderDSLMarker
class ExpressionBuilder {
    lateinit var expression: Expression

    fun obj(builder: ObjectBuilder.() -> Unit) {
        val objectBuilder = ObjectBuilder()
        objectBuilder.builder()
        expression = createExpression(objectBuilder.obj!!)
    }

    fun function(builder: FunctionBuilder.() -> Unit) {
        val functionBuilder = FunctionBuilder()
        functionBuilder.builder()
        expression = createExpression(
            FunctionCall(
                name = functionBuilder.name,
                arguments = functionBuilder.expressions
            )
        )
    }
}