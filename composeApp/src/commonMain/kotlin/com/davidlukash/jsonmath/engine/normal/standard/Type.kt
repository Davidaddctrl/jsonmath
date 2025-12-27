package com.davidlukash.jsonmath.engine.normal.standard

import com.davidlukash.jsonmath.createObject
import com.davidlukash.jsonmath.data.ObjectType
import com.davidlukash.jsonmath.engine.normal.ArgumentDescriptor
import com.davidlukash.jsonmath.engine.normal.Engine
import com.davidlukash.jsonmath.engine.normal.FunctionDescriptor
import com.davidlukash.jsonmath.engine.normal.Scope
import com.ionspin.kotlin.bignum.decimal.BigDecimal

fun <T : Scope> Engine<T>.registerStandardType() {
    registerFunctions(
        listOf(
            FunctionDescriptor(
                name = "type.Number.fromString",
                description = "Takes a string in base-10 and turns it into a number",
                returnType = ObjectType.NUMBER,
                arguments = listOf(
                    ArgumentDescriptor(name = "string", type = ObjectType.STRING),
                )
            ) { args, _, _ ->
                val string = args[0].asString()!!
                createObject(BigDecimal.parseString(string))
            },
            FunctionDescriptor(
                name = "type.Any.toString",
                description = "Takes any object and turns it into a string",
                returnType = ObjectType.STRING,
                arguments = listOf(
                    ArgumentDescriptor(name = "object", type = null, nullable = true)
                )
            ) { args, _, _ ->
                createObject(args[0].toLanguageString())
            }
        )
    )
}