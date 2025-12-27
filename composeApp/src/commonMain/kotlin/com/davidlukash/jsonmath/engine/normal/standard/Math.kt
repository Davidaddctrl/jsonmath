package com.davidlukash.jsonmath.engine.normal.standard

import com.davidlukash.jsonmath.createObject
import com.davidlukash.jsonmath.data.ObjectType
import com.davidlukash.jsonmath.engine.normal.ArgumentDescriptor
import com.davidlukash.jsonmath.engine.normal.Engine
import com.davidlukash.jsonmath.engine.normal.FunctionDescriptor
import com.davidlukash.jsonmath.engine.normal.Scope
import com.ionspin.kotlin.bignum.decimal.BigDecimal

fun <T : Scope> Engine<T>.registerStandardMath() {
    registerFunctions(
        listOf(
            FunctionDescriptor(
                name = "math.sum",
                description = "Sums values",
                returnType = ObjectType.NUMBER,
                infiniteArgumentsName = "values",
                infiniteArguments = true,
                infiniteArgumentsType = ObjectType.NUMBER
            ) { args, _, _ ->
                var sum = BigDecimal.Companion.ZERO
                args.forEach { sum = sum.add(it.asNumber()!!, decimalMode) }
                createObject(sum)
            },
            FunctionDescriptor(
                name = "math.subtract",
                description = "Subtracts two values",
                returnType = ObjectType.NUMBER,
                arguments = listOf(
                    ArgumentDescriptor(name = "a", type = ObjectType.NUMBER),
                    ArgumentDescriptor(name = "b", type = ObjectType.NUMBER)
                )
            ) { args, _, _ ->
                val a = args[0].asNumber()!!
                val b = args[1].asNumber()!!
                createObject(a.subtract(b, decimalMode))
            },
            FunctionDescriptor(
                name = "math.product",
                description = "Multiplies values",
                returnType = ObjectType.NUMBER,
                infiniteArgumentsName = "values",
                infiniteArguments = true,
                infiniteArgumentsType = ObjectType.NUMBER
            ) { args, _, _ ->
                var product = BigDecimal.Companion.ONE
                args.forEach { product = product.multiply(it.asNumber()!!, decimalMode) }
                createObject(product)
            },
            FunctionDescriptor(
                name = "math.divide",
                description = "Divides two values",
                returnType = ObjectType.NUMBER,
                arguments = listOf(
                    ArgumentDescriptor(name = "a", type = ObjectType.NUMBER),
                    ArgumentDescriptor(name = "b", type = ObjectType.NUMBER)
                )
            ) { args, _, _ ->
                val a = args[0].asNumber()!!
                val b = args[1].asNumber()!!
                createObject(a.divide(b, decimalMode))
            },
            FunctionDescriptor(
                name = "math.floor",
                description = "Floors (rounds down) a number",
                returnType = ObjectType.NUMBER,
                arguments = listOf(
                    ArgumentDescriptor(name = "value", type = ObjectType.NUMBER)
                )
            ) { args, _, _ ->
                createObject(args[0].asNumber()!!.floor())
            },
            FunctionDescriptor(
                name = "math.ceil",
                description = "Ceils (rounds up) a number",
                returnType = ObjectType.NUMBER,
                arguments = listOf(
                    ArgumentDescriptor(name = "value", type = ObjectType.NUMBER)
                )
            ) { args, _, _ ->
                createObject(args[0].asNumber()!!.ceil())
            },
            FunctionDescriptor(
                name = "math.max",
                description = "Takes the maximum value of a list of values",
                returnType = ObjectType.NUMBER,
                infiniteArgumentsName = "values",
                infiniteArguments = true,
                infiniteArgumentsType = ObjectType.NUMBER
            ) { args, _, _ ->
                createObject(args.maxOf { it.asNumber()!! })
            },
            FunctionDescriptor(
                name = "math.min",
                description = "Takes the minimum value of a list of values",
                returnType = ObjectType.NUMBER,
                infiniteArgumentsName = "values",
                infiniteArguments = true,
                infiniteArgumentsType = ObjectType.NUMBER
            ) { args, _, _ ->
                createObject(args.minOf { it.asNumber()!! })
            },
            FunctionDescriptor(
                name = "math.mod",
                description = "Returns a mod b",
                returnType = ObjectType.NUMBER,
                arguments = listOf(
                    ArgumentDescriptor(name = "a", type = ObjectType.NUMBER),
                    ArgumentDescriptor(name = "b", type = ObjectType.NUMBER)
                )
            ) { args, _, _ ->
                createObject(args[0].asNumber()!!.divrem(args[1].asNumber()!!).second)
            }
        )
    )
}