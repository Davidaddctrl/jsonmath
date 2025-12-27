package com.davidlukash.jsonmath.engine.normal.standard

import com.davidlukash.jsonmath.createNullObject
import com.davidlukash.jsonmath.createObject
import com.davidlukash.jsonmath.data.ObjectType
import com.davidlukash.jsonmath.engine.normal.ArgumentDescriptor
import com.davidlukash.jsonmath.engine.normal.Engine
import com.davidlukash.jsonmath.engine.normal.FunctionDescriptor
import com.davidlukash.jsonmath.engine.normal.LanguageException
import com.davidlukash.jsonmath.engine.normal.Scope
import com.ionspin.kotlin.bignum.decimal.toBigDecimal

fun <T : Scope> Engine<T>.registerStandardList() {
    registerFunctions(
        listOf(
            FunctionDescriptor(
                name = "list.construct",
                description = "This function allows lists to be constructed with dynamic values",
                returnType = ObjectType.LIST,
                infiniteArgumentsName = "values",
                infiniteArguments = true,
                infiniteArgumentsType = null,
                infiniteArgumentsNullable = true
            ) { args, _, _ ->
                createObject(args)
            },
            FunctionDescriptor(
                name = "list.join",
                description = "Joins lists",
                returnType = ObjectType.LIST,
                infiniteArgumentsName = "lists",
                infiniteArguments = true,
                infiniteArgumentsType = ObjectType.LIST
            ) { args, _, _ ->
                createObject(args.flatMap { it.asList()!! })
            },
            FunctionDescriptor(
                name = "list.get",
                description = "Gets the value at the index of the list",
                returnType = null,
                returnTypeNullable = true,
                arguments = listOf(
                    ArgumentDescriptor(name = "list", type = ObjectType.LIST),
                    ArgumentDescriptor(name = "index", type = ObjectType.NUMBER)
                )
            ) { args, _, origins ->
                val index = args[1].asNumber()!!
                if (!index.isWholeNumber()) throw LanguageException(
                    "Index must be an integer",
                    "InvalidTypeException",
                    origins
                )
                args[0].asList()!![index.intValue(true)]
            },
            FunctionDescriptor(
                name = "list.replace",
                description = "Replaces the value at index with the new value provided",
                returnType = ObjectType.LIST,
                arguments = listOf(
                    ArgumentDescriptor(name = "list", type = ObjectType.LIST),
                    ArgumentDescriptor(name = "index", type = ObjectType.NUMBER),
                    ArgumentDescriptor(name = "value", type = null, nullable = true),
                )
            ) { args, _, origins ->
                val list = args[0].asList()!!
                val index = args[1].asNumber()!!
                if (!index.isWholeNumber()) throw LanguageException(
                    "Function $name takes an integer for argument index",
                    "InvalidTypeException",
                    origins
                )
                val integerIndex = index.intValue(true)
                val value = args[2]

                createObject(list.mapIndexed { i, obj ->
                    if (i == integerIndex) value else obj
                })
            },
            FunctionDescriptor(
                name = "list.append",
                description = "Appends the value to the list",
                returnType = ObjectType.LIST,
                arguments = listOf(
                    ArgumentDescriptor(name = "list", type = ObjectType.LIST),
                    ArgumentDescriptor(name = "value", type = null, nullable = true),
                )
            ) { args, _, _ ->
                val list = args[0].asList()!!
                val value = args[1]
                createObject(list + value)
            },
            FunctionDescriptor(
                name = "list.remove",
                description = "Removes the value at the index of the list",
                returnType = ObjectType.LIST,
                arguments = listOf(
                    ArgumentDescriptor(name = "list", type = ObjectType.LIST),
                    ArgumentDescriptor(name = "index", type = ObjectType.NUMBER),
                )
            ) { args, _, origins ->
                val list = args[0].asList()!!
                val index = args[1].asNumber()!!
                if (!index.isWholeNumber()) throw LanguageException(
                    "Function $name takes an integer for argument index",
                    "InvalidTypeException",
                    origins
                )
                createObject(
                    list.filterIndexed { idx, _ ->
                        idx != index.intValue(true)
                    }
                )
            },
            FunctionDescriptor(
                name = "list.size",
                description = "Gets the size of the list",
                returnType = ObjectType.NUMBER,
                arguments = listOf(
                    ArgumentDescriptor(name = "list", type = ObjectType.LIST),
                ),
            ) { args, _, _ ->
                createObject(args[0].asList()!!.size.toBigDecimal())
            },
            FunctionDescriptor(
                name = "list.fromRange",
                description = "Returns a generated list [a...b (exclusive)]",
                returnType = ObjectType.LIST,
                arguments = listOf(
                    ArgumentDescriptor(name = "a", type = ObjectType.NUMBER),
                    ArgumentDescriptor(name = "b", type = ObjectType.NUMBER),
                )
            ) { args, _, origins ->
                val aUnchecked = args[0].asNumber()!!
                val bUnchecked = args[1].asNumber()!!
                if (!aUnchecked.isWholeNumber()) throw LanguageException(
                    "Function $name takes an integer for argument a",
                    "InvalidTypeException",
                    origins
                )
                if (!bUnchecked.isWholeNumber()) throw LanguageException(
                    "Function $name takes an integer for argument b",
                    "InvalidTypeException",
                    origins
                )
                val a = aUnchecked.intValue(true)
                val b = bUnchecked.intValue(true)
                createObject((a..<b).toList().map { createObject(it.toBigDecimal()) })
            },
            FunctionDescriptor(
                name = "list.getOrDefault",
                description = "Returns the value at the index, if not found returns the default",
                returnType = null,
                returnTypeNullable = true,
                arguments = listOf(
                    ArgumentDescriptor(name = "list", type = ObjectType.LIST),
                    ArgumentDescriptor(name = "index", type = ObjectType.NUMBER),
                    ArgumentDescriptor(
                        name = "default",
                        type = null,
                        nullable = true,
                        optional = true,
                        optionalDefault = createNullObject()
                    ),
                )
            ) { args, _, origins ->
                val list = args[0].asList()!!
                val indexUnchecked = args[1].asNumber()!!
                val default = args[2]
                if (!indexUnchecked.isWholeNumber()) throw LanguageException(
                    "Function $name takes an integer for argument index",
                    "InvalidTypeException",
                    origins
                )

                val index = indexUnchecked.intValue(true)

                list.getOrElse(index) { default }
            },
            FunctionDescriptor(
                name = "list.contains",
                description = "Returns if the list contains the value",
                returnType = ObjectType.BOOLEAN,
                arguments = listOf(
                    ArgumentDescriptor(name = "list", type = ObjectType.LIST),
                    ArgumentDescriptor(name = "value", type = null, nullable = true),
                )
            ) { args, _, _ ->
                val list = args[0].asList()!!
                val value = args[1]

                createObject(list.contains(value))
            },
            FunctionDescriptor(
                name = "list.slice",
                description = "Takes all elements between indices a and b (exclusive)",
                returnType = ObjectType.LIST,
                arguments = listOf(
                    ArgumentDescriptor(name = "list", type = ObjectType.LIST),
                    ArgumentDescriptor(name = "a", type = ObjectType.NUMBER),
                    ArgumentDescriptor(name = "b", type = ObjectType.NUMBER),
                )
            ) { args, _, origins ->
                val list = args[0].asList()!!
                val aUnchecked = args[1].asNumber()!!
                val bUnchecked = args[2].asNumber()!!

                if (!aUnchecked.isWholeNumber()) throw LanguageException(
                    "Function $name takes an integer for argument a",
                    "InvalidTypeException",
                    origins
                )
                if (!bUnchecked.isWholeNumber()) throw LanguageException(
                    "Function $name takes an integer for argument b",
                    "InvalidTypeException",
                    origins
                )
                val a = aUnchecked.intValue(true)
                val b = bUnchecked.intValue(true)

                createObject(list.slice(a..<b))
            }
        )
    )
}