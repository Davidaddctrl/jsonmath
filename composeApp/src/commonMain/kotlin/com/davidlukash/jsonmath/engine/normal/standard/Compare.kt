package com.davidlukash.jsonmath.engine.normal.standard

import com.davidlukash.jsonmath.createObject
import com.davidlukash.jsonmath.data.ObjectType
import com.davidlukash.jsonmath.engine.normal.ArgumentDescriptor
import com.davidlukash.jsonmath.engine.normal.Engine
import com.davidlukash.jsonmath.engine.normal.FunctionDescriptor
import com.davidlukash.jsonmath.engine.normal.Scope

fun <T : Scope> Engine<T>.registerStandardCompare() {
    registerFunctions(
        listOf(
            FunctionDescriptor(
                name = "compare.greaterThan",
                description = "Returns a > b",
                returnType = ObjectType.BOOLEAN,
                arguments = listOf(
                    ArgumentDescriptor(name = "a", type = ObjectType.NUMBER),
                    ArgumentDescriptor(name = "b", type = ObjectType.NUMBER),
                ),
            ) { args, _, _ ->
                createObject(args[0].asNumber()!! > args[1].asNumber()!!)
            },
            FunctionDescriptor(
                name = "compare.smallerThan",
                description = "Returns a < b",
                returnType = ObjectType.BOOLEAN,
                arguments = listOf(
                    ArgumentDescriptor(name = "a", type = ObjectType.NUMBER),
                    ArgumentDescriptor(name = "b", type = ObjectType.NUMBER),
                ),
            ) { args, _, _ ->
                createObject(args[0].asNumber()!! < args[1].asNumber()!!)
            },
            FunctionDescriptor(
                name = "compare.greaterThanEqualTo",
                description = "Returns a > b",
                returnType = ObjectType.BOOLEAN,
                arguments = listOf(
                    ArgumentDescriptor(name = "a", type = ObjectType.NUMBER),
                    ArgumentDescriptor(name = "b", type = ObjectType.NUMBER),
                ),
            ) { args, _, _ ->
                createObject(args[0].asNumber()!! >= args[1].asNumber()!!)
            },
            FunctionDescriptor(
                name = "compare.smallerThanEqualTo",
                description = "Returns a < b",
                returnType = ObjectType.BOOLEAN,
                arguments = listOf(
                    ArgumentDescriptor(name = "a", type = ObjectType.NUMBER),
                    ArgumentDescriptor(name = "b", type = ObjectType.NUMBER),
                ),
            ) { args, _, _ ->
                createObject(args[0].asNumber()!! <= args[1].asNumber()!!)
            },
            FunctionDescriptor(
                name = "compare.equalTo",
                description = "Returns a == b",
                returnType = ObjectType.BOOLEAN,
                arguments = listOf(
                    ArgumentDescriptor(name = "a", type = null, nullable = true),
                    ArgumentDescriptor(name = "b", type = null, nullable = true),
                ),
            ) { args, _, _ ->
                createObject(args[0] == args[1])
            },
            FunctionDescriptor(
                name = "compare.notEqualTo",
                description = "Returns a != b",
                returnType = ObjectType.BOOLEAN,
                arguments = listOf(
                    ArgumentDescriptor(name = "a", type = null, nullable = true),
                    ArgumentDescriptor(name = "b", type = null, nullable = true),
                ),
            ) { args, _, _ ->
                createObject(args[0] != args[1])
            },
            FunctionDescriptor(
                name = "compare.and",
                description = "Returns a and b",
                returnType = ObjectType.BOOLEAN,
                arguments = listOf(
                    ArgumentDescriptor(name = "a", type = ObjectType.BOOLEAN),
                    ArgumentDescriptor(name = "b", type = ObjectType.BOOLEAN),
                ),
            ) { args, _, _ ->
                createObject(args[0].asBoolean()!! and args[1].asBoolean()!!)
            },
            FunctionDescriptor(
                name = "compare.or",
                description = "Returns a or b",
                returnType = ObjectType.BOOLEAN,
                arguments = listOf(
                    ArgumentDescriptor(name = "a", type = ObjectType.BOOLEAN),
                    ArgumentDescriptor(name = "b", type = ObjectType.BOOLEAN),
                ),
            ) { args, _, _ ->
                createObject(args[0].asBoolean()!! or args[1].asBoolean()!!)
            },
            FunctionDescriptor(
                name = "compare.xor",
                description = "Returns a xor b",
                returnType = ObjectType.BOOLEAN,
                arguments = listOf(
                    ArgumentDescriptor(name = "a", type = ObjectType.BOOLEAN),
                    ArgumentDescriptor(name = "b", type = ObjectType.BOOLEAN),
                ),
            ) { args, _, _ ->
                createObject(args[0].asBoolean()!! xor args[1].asBoolean()!!)
            },
            FunctionDescriptor(
                name = "compare.not",
                description = "Returns the opposite of the value",
                returnType = ObjectType.BOOLEAN,
                arguments = listOf(
                    ArgumentDescriptor(name = "value", type = ObjectType.BOOLEAN),
                ),
            ) { args, _, _ ->
                createObject(!args[0].asBoolean()!!)
            }
        )
    )
}