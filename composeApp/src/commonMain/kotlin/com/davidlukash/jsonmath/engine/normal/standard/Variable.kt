package com.davidlukash.jsonmath.engine.normal.standard

import com.davidlukash.jsonmath.createObject
import com.davidlukash.jsonmath.data.ObjectType
import com.davidlukash.jsonmath.engine.normal.ArgumentDescriptor
import com.davidlukash.jsonmath.engine.normal.Engine
import com.davidlukash.jsonmath.engine.normal.FunctionDescriptor
import com.davidlukash.jsonmath.engine.normal.Scope

fun <T : Scope> Engine<T>.registerStandardVariable() {
    registerFunctions(
        listOf(
            FunctionDescriptor(
                name = "variable.get",
                description = "Retrieves a variable",
                returnType = null,
                returnTypeNullable = true,
                arguments = listOf(
                    ArgumentDescriptor(name = "variableName", type = ObjectType.STRING),
                    ArgumentDescriptor(
                        name = "isGlobal",
                        type = ObjectType.BOOLEAN,
                        optional = true,
                        optionalDefault = createObject(false)
                    ),
                )
            ) { args, scopes, origins ->
                val variableName = args[0].asString()!!
                val isGlobal = args[1].asBoolean()!!
                val scope = if (isGlobal) scopes.first() else scopes.last()
                scope.getVariable(variableName, origins)
            },
            FunctionDescriptor(
                "variable.set",
                description = "Sets a variable",
                returnType = null,
                returnTypeNullable = true,
                arguments = listOf(
                    ArgumentDescriptor(name = "variableName", type = ObjectType.STRING),
                    ArgumentDescriptor(name = "value", type = null, nullable = true),
                    ArgumentDescriptor(
                        name = "isGlobal",
                        type = ObjectType.BOOLEAN,
                        optional = true,
                        optionalDefault = createObject(false)
                    ),
                )
            ) { args, scopes, origins ->
                val variableName = args[0].asString()!!
                val value = args[1]
                val isGlobal = args[2].asBoolean()!!
                val scope = if (isGlobal) scopes.first() else scopes.last()
                scope.setVariable(variableName, value, origins)
                value
            },
            FunctionDescriptor(
                name = "variable.exists",
                description = "Checks if a variable exists",
                returnType = ObjectType.BOOLEAN,
                arguments = listOf(
                    ArgumentDescriptor(name = "variableName", type = ObjectType.STRING),
                    ArgumentDescriptor(
                        name = "isGlobal",
                        type = ObjectType.BOOLEAN,
                        optional = true,
                        optionalDefault = createObject(false)
                    ),
                )
            ) { args, scopes, _ ->
                val variableName = args[0].asString()!!
                val isGlobal = args[1].asBoolean()!!
                val scope = if (isGlobal) scopes.first() else scopes.last()
                createObject(scope.variableExists(variableName))
            },
            FunctionDescriptor(
                name = "variable.mutable",
                description = "Checks if a variable is mutable",
                returnType = ObjectType.BOOLEAN,
                arguments = listOf(
                    ArgumentDescriptor(name = "variableName", type = ObjectType.STRING),
                    ArgumentDescriptor(
                        name = "isGlobal",
                        type = ObjectType.BOOLEAN,
                        optional = true,
                        optionalDefault = createObject(false)
                    ),
                )
            ) { args, scopes, origins ->
                val variableName = args[0].asString()!!
                val isGlobal = args[1].asBoolean()!!
                val scope = if (isGlobal) scopes.first() else scopes.last()
                createObject(scope.getVariableDescriptor(variableName, origins).set != null)
            }
        )
    )
}