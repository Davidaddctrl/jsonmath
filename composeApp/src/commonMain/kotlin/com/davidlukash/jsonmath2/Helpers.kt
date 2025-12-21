package com.davidlukash.jsonmath2

import com.ionspin.kotlin.bignum.decimal.BigDecimal

fun createExpression(reference: String): Expression = Expression(
    type = ExpressionType.REFERENCE,
    expression = reference
)

fun createExpression(value: BigDecimal): Expression = Expression(
    type = ExpressionType.NUMBER,
    expression = value.toPlainString()
)

fun createExpression(condition: Condition): Expression = Expression(
    type = ExpressionType.CONDITION,
    condition = condition
)

fun createExpression(conditionBlock: ConditionBlock): Expression = Expression(
    type = ExpressionType.CONDITIONBLOCK,
    conditionBlock = conditionBlock
)

fun createExpression(operation: Operation): Expression = Expression(
    type = ExpressionType.OPERATION,
    operation = operation
)