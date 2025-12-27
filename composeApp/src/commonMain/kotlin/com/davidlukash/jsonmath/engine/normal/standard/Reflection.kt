package com.davidlukash.jsonmath.engine.normal.standard

import com.davidlukash.jsonmath.createObject
import com.davidlukash.jsonmath.data.ObjectType
import com.davidlukash.jsonmath.engine.normal.ArgumentDescriptor
import com.davidlukash.jsonmath.engine.normal.Engine
import com.davidlukash.jsonmath.engine.normal.FunctionDescriptor
import com.davidlukash.jsonmath.engine.normal.LanguageException
import com.davidlukash.jsonmath.engine.normal.Scope

fun <T : Scope> Engine<T>.registerStandardReflection() {
    registerFunctions(
        listOf(
            FunctionDescriptor(
                name = "reflection.describeFunction",
                description = "Returns the function descriptor corresponding to the function",
                returnType = ObjectType.DICTIONARY,
                arguments = listOf(
                    ArgumentDescriptor(name = "functionName", type = ObjectType.STRING)
                )
            ) { args, _, origins ->
                val functionName = args[0].asString()!!
                val function = getAllFunctions().find { it.name == functionName }

                if (function == null) throw LanguageException(
                    "Function $functionName does not exist",
                    "FunctionDoesNotExistException",
                    origins
                )

                function.toObject()
            },
            FunctionDescriptor(
                name = "reflection.functionExists",
                description = "Checks if a function exists",
                returnType = ObjectType.BOOLEAN,
                arguments = listOf(
                    ArgumentDescriptor(name = "functionName", type = ObjectType.STRING)
                )
            ) { args, _, _ ->
                val functionName = args[0].asString()!!
                createObject(getAllFunctions().find { it.name == functionName } != null)
            },
            FunctionDescriptor(
                name = "reflection.getType",
                description = "Gets the type of the object",
                returnType = ObjectType.STRING,
                arguments = listOf(
                    ArgumentDescriptor(name = "object", type = null, nullable = true),
                )
            ) { args, _, _ ->
                createObject(args[0].objectType.toNaturalName())
            },
            FunctionDescriptor(
                name = "reflection.getAllVariables",
                description = "Returns all the variable descriptors in this or the global scope",
                returnType = ObjectType.DICTIONARY,
                arguments = listOf(
                    ArgumentDescriptor(
                        name = "isGlobal",
                        type = ObjectType.BOOLEAN,
                        optional = true,
                        optionalDefault = createObject(false)
                    ),
                )
            ) { args, scopes, _ ->
                val isGlobal = args[0].asBoolean()!!
                val scope = if (isGlobal) scopes.first() else scopes.last()

                createObject(scope.listVariables().map { it.toObject() })
            }
        )
    )
}