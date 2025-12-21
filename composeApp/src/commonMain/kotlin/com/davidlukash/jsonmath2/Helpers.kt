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

fun createGeneric(condition: Condition): Generic = Generic(
    type = GenericType.CONDITION,
    condition = condition
)

fun createGeneric(conditionBlock: ConditionBlock): Generic = Generic(
    type = GenericType.CONDITIONBLOCK,
    conditionBlock = conditionBlock
)

fun createGeneric(expression: Expression): Generic = Generic(
    type = GenericType.EXPRESSION,
    expression = expression
)

fun createGeneric(operation: Operation): Generic = Generic(
    type = GenericType.OPERATION,
    operation = operation
)