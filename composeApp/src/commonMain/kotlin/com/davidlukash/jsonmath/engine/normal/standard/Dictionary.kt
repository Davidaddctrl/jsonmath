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

fun <T : Scope> Engine<T>.registerStandardDictionary() {
    registerFunctions(
        listOf(
            FunctionDescriptor(
                name = "dictionary.construct",
                description = "Constructs a dictionary from two lists, keys and values",
                returnType = ObjectType.DICTIONARY,
                arguments = listOf(
                    ArgumentDescriptor(name = "keys", type = ObjectType.LIST),
                    ArgumentDescriptor(name = "values", type = ObjectType.LIST)
                )
            ) { args, _, origins ->
                val keys = args[0].asList()!!
                val values = args[1].asList()!!
                checkListArgument(
                    name, "keys", true,
                    null, keys, origins
                )
                checkListArgument(
                    name, "values", true,
                    null, values, origins
                )
                if (keys.size != values.size) throw LanguageException(
                    "Function data.constructDictionary" +
                            " takes equal size lists for arguments 1 and 2",
                    "InvalidArgumentException",
                    origins
                )
                val dictionary = (keys zip values).toMap()
                createObject(dictionary)
            },
            FunctionDescriptor(
                name = "dictionary.join",
                description = "Joins dictionaries (where last takes precedence)",
                returnType = ObjectType.DICTIONARY,
                infiniteArgumentsName = "dictionaries",
                infiniteArguments = true,
                infiniteArgumentsType = ObjectType.DICTIONARY
            ) { args, _, _ ->
                createObject(args.flatMap { it.asDictionary()!!.entries }.associate { it.key to it.value })
            },
            FunctionDescriptor(
                name = "dictionary.get",
                description = "Gets the value at the key of the dictionary",
                returnType = null,
                returnTypeNullable = true,
                arguments = listOf(
                    ArgumentDescriptor(name = "dictionary", type = ObjectType.DICTIONARY),
                    ArgumentDescriptor(name = "key", type = null, nullable = true)
                )
            ) { args, _, _ ->
                args[0].asDictionary()!!.getValue(args[1])
            },
            FunctionDescriptor(
                name = "dictionary.size",
                description = "Gets the size of the dictionary",
                returnType = ObjectType.NUMBER,
                arguments = listOf(
                    ArgumentDescriptor(name = "dictionary", type = ObjectType.DICTIONARY),
                )
            ) { args, _, _ ->
                createObject(args[0].asDictionary()!!.size.toBigDecimal())
            },
            FunctionDescriptor(
                name = "dictionary.keys",
                description = "Gets the keys of the dictionary",
                returnType = ObjectType.LIST,
                arguments = listOf(
                    ArgumentDescriptor(name = "dictionary", type = ObjectType.DICTIONARY),
                )
            ) { args, _, _ ->
                createObject(args[0].asDictionary()!!.keys.toList())
            },
            FunctionDescriptor(
                name = "dictionary.values",
                description = "Gets the values of the dictionary",
                returnType = ObjectType.LIST,
                arguments = listOf(
                    ArgumentDescriptor(name = "dictionary", type = ObjectType.DICTIONARY),
                )
            ) { args, _, _ ->
                createObject(args[0].asDictionary()!!.values.toList())
            },
            FunctionDescriptor(
                name = "dictionary.containsKey",
                description = "Checks if the dictionary contains the key",
                returnType = ObjectType.BOOLEAN,
                arguments = listOf(
                    ArgumentDescriptor(name = "dictionary", type = ObjectType.DICTIONARY),
                    ArgumentDescriptor(name = "key", type = ObjectType.STRING)
                )
            ) { args, _, _ ->
                createObject(args[0].asDictionary()!!.containsKey(args[1]))
            },
            FunctionDescriptor(
                name = "dictionary.containsValue",
                description = "Checks if the dictionary contains the value",
                returnType = ObjectType.BOOLEAN,
                arguments = listOf(
                    ArgumentDescriptor(name = "dictionary", type = ObjectType.DICTIONARY),
                    ArgumentDescriptor(name = "value", type = ObjectType.STRING)
                )
            ) { args, _, _ ->
                createObject(args[0].asDictionary()!!.containsValue(args[1]))
            },
            FunctionDescriptor(
                name = "dictionary.getOrDefault",
                description = "Returns the value at the key, if not found returns the default",
                returnType = null,
                returnTypeNullable = true,
                arguments = listOf(
                    ArgumentDescriptor(name = "dictionary", type = ObjectType.DICTIONARY),
                    ArgumentDescriptor(name = "key", type = null, nullable = true),
                    ArgumentDescriptor(
                        name = "default",
                        type = null,
                        nullable = true,
                        optional = true,
                        optionalDefault = createNullObject()
                    ),
                )
            ) { args, _, _ ->
                val dictionary = args[0].asDictionary()!!
                val key = args[1]
                val default = args[2]

                dictionary.getOrElse(key) { default }
            },
            FunctionDescriptor(
                name = "dictionary.remove",
                description = "Removes the value at the key of the dictionary",
                returnType = ObjectType.DICTIONARY,
                arguments = listOf(
                    ArgumentDescriptor(name = "dictionary", type = ObjectType.DICTIONARY),
                    ArgumentDescriptor(name = "key", type = null, nullable = true),
                )
            ) { args, _, _ ->
                val dictionary = args[0].asDictionary()!!
                val key = args[1]
                createObject(
                    dictionary.filterKeys { it != key }
                )
            },
        )
    )
}