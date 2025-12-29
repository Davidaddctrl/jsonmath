package com.davidlukash.jsonmath.engine.normal.standard

import com.davidlukash.jsonmath.createObject
import com.davidlukash.jsonmath.data.ObjectType
import com.davidlukash.jsonmath.engine.normal.ArgumentDescriptor
import com.davidlukash.jsonmath.engine.normal.Engine
import com.davidlukash.jsonmath.engine.normal.FunctionDescriptor
import com.davidlukash.jsonmath.engine.normal.LanguageException
import com.davidlukash.jsonmath.engine.normal.Scope
import com.ionspin.kotlin.bignum.decimal.toBigDecimal

fun <T : Scope> Engine<T>.registerStandardString() {
    registerFunctions(
        listOf(
            FunctionDescriptor(
                name = "string.join",
                description = "Joins strings",
                returnType = ObjectType.STRING,
                arguments = listOf(
                    ArgumentDescriptor(name = "seperator", type = ObjectType.STRING)
                ),
                infiniteArgumentsName = "strings",
                infiniteArguments = true,
                infiniteArgumentsType = ObjectType.STRING
            ) { args, _, _ ->
                val seperator = args[0].asString()!!
                createObject(args.takeLast(args.size - 1).map { it.asString()!! }
                    .joinToString(separator = seperator) { it })
            },
            FunctionDescriptor(
                name = "string.length",
                description = "Returns the length of the string",
                returnType = ObjectType.NUMBER,
                arguments = listOf(
                    ArgumentDescriptor(name = "string", type = ObjectType.STRING)
                )
            ) { args, _, _ ->
                val string = args[0].asString()!!

                createObject(string.length.toBigDecimal())
            },
            FunctionDescriptor(
                name = "string.slice",
                description = "Takes all the characters between indices a and b (exclusive)",
                returnType = ObjectType.STRING,
                arguments = listOf(
                    ArgumentDescriptor(name = "string", type = ObjectType.STRING),
                    ArgumentDescriptor(name = "a", type = ObjectType.NUMBER),
                    ArgumentDescriptor(name = "b", type = ObjectType.NUMBER),
                )
            ) { args, _, _ ->
                val string = args[0].asString()!!
                val a = args[1].asInteger("Function $name argument a").intValue(true)
                val b = args[2].asInteger("Function $name argument b").intValue(true)

                createObject(string.slice(a..<b))
            },
            FunctionDescriptor(
                name = "string.contains",
                description = "Returns if string contains other",
                returnType = ObjectType.BOOLEAN,
                arguments = listOf(
                    ArgumentDescriptor(name = "string", type = ObjectType.STRING),
                    ArgumentDescriptor(name = "other", type = ObjectType.STRING),
                )
            ) { args, _, _ ->
                val string = args[0].asString()!!
                val other = args[1].asString()!!
                createObject(string.contains(other))
            }
        )
    )
}