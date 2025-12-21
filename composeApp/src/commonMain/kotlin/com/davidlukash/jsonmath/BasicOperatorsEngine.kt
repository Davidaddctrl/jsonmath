package com.davidlukash.jsonmath

import com.ionspin.kotlin.bignum.decimal.BigDecimal
import com.ionspin.kotlin.bignum.decimal.DecimalMode

abstract class BasicOperatorsEngine(
    val decimalMode: DecimalMode
) : Engine() {
    override fun evaluateCondition(name: String, arguments: List<BigDecimal>): Boolean {
        val bools = argsToBools(arguments)
        return when (name) {
            "and" -> bools.all { it }
            "or" -> bools.any { it }
            ">" -> if (arguments.size != 2)
                throw IllegalArgumentException("$arguments must be of size 2.")
            else {
                val a = arguments[0]
                val b = arguments[1]
                a > b
            }

            "<" -> if (arguments.size != 2)
                throw IllegalArgumentException("$arguments must be of size 2.")
            else {
                val a = arguments[0]
                val b = arguments[1]
                a < b
            }

            ">=" -> if (arguments.size != 2)
                throw IllegalArgumentException("$arguments must be of size 2.")
            else {
                val a = arguments[0]
                val b = arguments[1]
                a >= b
            }

            "<=" -> if (arguments.size != 2)
                throw IllegalArgumentException("$arguments must be of size 2.")
            else {
                val a = arguments[0]
                val b = arguments[1]
                a <= b
            }

            "==" -> arguments.distinct().size == 1
            "!=" -> arguments.distinct().size != 1
            "in range" -> if (arguments.size != 3)
                throw IllegalArgumentException("$arguments must be of size 3.")
            else {
                val value = arguments[0]
                val start = arguments[1]
                val end = arguments[2]
                value in start..<end
            }

            "not" -> if (arguments.size != 1)
                throw IllegalArgumentException("$arguments must be of size 1.")
            else {
                !bools[0]
            }

            else -> throw IllegalArgumentException("$name is not a condition.")
        }
    }

    override fun evaluateOperation(name: String, arguments: List<BigDecimal>): BigDecimal {
        return when (name) {
            "none" -> arguments[0]
            "floor" -> arguments[0].floor()
            "ceil" -> arguments[0].ceil()
            "+" -> {
                var sum = BigDecimal.ZERO
                arguments.forEach {
                    sum = sum.add(it, decimalMode)
                }
                sum
            }

            "*" -> {
                var product = BigDecimal.ONE
                arguments.forEach {
                    product = product.multiply(it, decimalMode)
                }
                product
            }

            "-" -> if (arguments.size != 2)
                throw IllegalArgumentException("$arguments must be of size 2.")
            else {
                val a = arguments[0]
                val b = arguments[1]
                a.subtract(b, decimalMode)
            }

            "/" -> if (arguments.size != 2)
                throw IllegalArgumentException("$arguments must be of size 2.")
            else {
                val a = arguments[0]
                val b = arguments[1]
                a.divide(b, decimalMode)
            }
            "max" -> arguments.max()
            "min" -> arguments.min()
            else -> throw IllegalArgumentException("$name is not an operation.")
        }
    }

    protected fun argsToBools(arguments: List<BigDecimal>): List<Boolean> = arguments.map {
        it > BigDecimal.ZERO
    }
}