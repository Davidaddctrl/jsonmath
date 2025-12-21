package com.davidlukash.jsonmath2

import com.ionspin.kotlin.bignum.decimal.BigDecimal

abstract class Engine {
    fun evaluateGeneric(generic: Generic): BigDecimal {
        return when (generic.type) {
            GenericType.CONDITION -> if (evaluateCondition(generic.condition!!)) BigDecimal.ONE else BigDecimal.ZERO
            GenericType.CONDITIONBLOCK -> evaluateConditionBlock(generic.conditionBlock!!)
            GenericType.EXPRESSION -> evaluateExpression(generic.expression!!)
            GenericType.OPERATION -> evaluateOperation(generic.operation!!)
        }
    }

    fun evaluateGenerics(generics: List<Generic>): List<BigDecimal> = generics.map { evaluateGeneric(it) }

    fun evaluateConditionBlock(conditionBlock: ConditionBlock): BigDecimal {
        return conditionBlock.operations.mapNotNull { (condition, operations) ->
            val value = evaluateCondition(condition)
            if (value) operations.map { operation ->
                evaluateOperation(operation)
            }.lastOrNull() else null
        }.lastOrNull() ?: BigDecimal.ZERO
    }

    fun evaluateCondition(condition: Condition): Boolean {
        return evaluateCondition(condition.condition, condition.arguments.map { evaluateExpression(it) })
    }

    fun evaluateExpression(expression: Expression): BigDecimal {
        return when (expression.type) {
            ExpressionType.NUMBER -> BigDecimal.parseString(expression.expression!!)
            ExpressionType.REFERENCE -> getReference(expression.expression!!)
            ExpressionType.CONDITION -> {
                val value = evaluateCondition(expression.condition!!)
                if (value) BigDecimal.ONE else BigDecimal.ZERO
            }
            ExpressionType.CONDITIONBLOCK -> evaluateConditionBlock(expression.conditionBlock!!)
            ExpressionType.OPERATION -> evaluateOperation(expression.operation!!)
        }
    }

    fun evaluateOperation(operation: Operation): BigDecimal {
        val operationName = operation.operation
        val arguments = operation.arguments.map { evaluateExpression(it) }
        val value = evaluateOperation(operationName, arguments)
        if (operation.reference != null) {
            setReference(operation.reference, value)
        }
        return value
    }

    abstract fun getReference(reference: String): BigDecimal

    abstract fun setReference(reference: String, value: BigDecimal)

    abstract fun evaluateCondition(name: String, arguments: List<BigDecimal>): Boolean

    abstract fun evaluateOperation(name: String, arguments: List<BigDecimal>): BigDecimal
}