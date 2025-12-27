package com.davidlukash.jsonmath.engine.normal.standard

import com.davidlukash.jsonmath.createExpression
import com.davidlukash.jsonmath.createNullObject
import com.davidlukash.jsonmath.createObject
import com.davidlukash.jsonmath.data.FunctionCall
import com.davidlukash.jsonmath.data.ObjectType
import com.davidlukash.jsonmath.engine.basic.OriginNode
import com.davidlukash.jsonmath.engine.normal.ArgumentDescriptor
import com.davidlukash.jsonmath.engine.normal.Engine
import com.davidlukash.jsonmath.engine.normal.FunctionDescriptor
import com.davidlukash.jsonmath.engine.normal.Scope

fun <T : Scope> Engine<T>.registerStandardControl() {
    registerFunctions(
        listOf(
            FunctionDescriptor(
                name = "control.dynamicCall",
                description = "Calls a function with a dynamic name and arguments",
                returnType = null,
                returnTypeNullable = true,
                arguments = listOf(
                    ArgumentDescriptor(name = "functionName", type = ObjectType.STRING),
                    ArgumentDescriptor(name = "arguments", type = ObjectType.LIST),
                )
            ) { args, scopes, origins ->
                val functionName = args[0].asString()!!
                val arguments = args[1].asList()!!
                evaluateFunctionCall(
                    functionName,
                    arguments,
                    scopes,
                    origins + OriginNode(
                        "Function Call $functionName", listOf(
                            createExpression(
                                FunctionCall(
                                    name = functionName,
                                    arguments = arguments.map { createExpression(it) },
                                )
                            )
                        )
                    )
                )
            },
            FunctionDescriptor(
                name = "control.evaluate",
                description = "Evaluates a list of expressions",
                returnType = ObjectType.LIST,
                arguments = listOf(
                    ArgumentDescriptor(name = "expressions", type = ObjectType.LIST)
                ),
            ) { args, scopes, origins ->
                val expressions = args[0].asList()!!
                checkListArgument(
                    name, "expressions", false,
                    ObjectType.EXPRESSION, expressions, origins
                )
                createObject(
                    evaluateExpressions(
                        expressions.map { it.asExpression()!! },
                        scopes,
                        origins,
                        "expression"
                    )
                )
            },
            FunctionDescriptor(
                name = "control.if",
                description = "If the condition is true performs a else b",
                returnType = null,
                returnTypeNullable = true,
                arguments = listOf(
                    ArgumentDescriptor(name = "condition", type = ObjectType.BOOLEAN),
                    ArgumentDescriptor(name = "a", type = ObjectType.LIST),
                    ArgumentDescriptor(name = "b", type = ObjectType.LIST),
                )
            ) { args, scopes, origins ->
                val condition = args[0].asBoolean()!!
                val a = args[1].asList()!!
                val b = args[2].asList()!!
                checkListArgument(name, "a", false, ObjectType.EXPRESSION, a, origins)
                checkListArgument(name, "b", false, ObjectType.EXPRESSION, b, origins)
                (if (condition)
                    evaluateExpressions(
                        a.map { it.asExpression()!! },
                        scopes,
                        origins,
                        "argument"
                    )
                else evaluateExpressions(
                    b.map { it.asExpression()!! },
                    scopes,
                    origins,
                    "argument"
                )).last()
            },
            FunctionDescriptor(
                name = "control.forEach",
                description = "Iterates through each element of the list setting a variable with name variableName" +
                        " and executing the code block. This also acts as a map function",
                returnType = ObjectType.LIST,
                arguments = listOf(
                    ArgumentDescriptor(name = "variableName", type = ObjectType.STRING),
                    ArgumentDescriptor(name = "list", type = ObjectType.LIST),
                    ArgumentDescriptor(name = "block", type = ObjectType.LIST),
                )
            ) { args, scopes, origins ->
                val variableName = args[0].asString()!!
                val list = args[1].asList()!!
                val block = args[2].asList()!!
                checkListArgument(
                    name, "block", false,
                    ObjectType.EXPRESSION, block, origins
                )
                val localScope = scopes.last()
                val expressions = block.map { it.asExpression()!! }
                createObject(
                    list.map { i ->
                        localScope.setVariable(variableName, i, origins)
                        evaluateExpressions(
                            expressions,
                            scopes,
                            origins + OriginNode("For Each block", expressions),
                        ).last()
                    }
                )
            },
            FunctionDescriptor(
                name = "control.while",
                description = "Performs the code block while the condition block evaluates to true",
                returnType = ObjectType.NULL,
                returnTypeNullable = true,
                arguments = listOf(
                    ArgumentDescriptor(name = "condition", type = ObjectType.EXPRESSION),
                    ArgumentDescriptor(name = "block", type = ObjectType.LIST),
                )
            ) { args, scopes, origins ->
                val condition = args[0].asExpression()!!
                val block = args[1].asList()!!
                checkListArgument(
                    name, "block", false,
                    ObjectType.EXPRESSION, block, origins
                )
                val expressions = block.map { it.asExpression()!! }
                val whileConditionOrigin = OriginNode("While condition", listOf(condition))
                var latestValue = evaluateExpression(
                    condition, scopes,
                    origins + whileConditionOrigin
                ).asBoolean()!!
                while (latestValue) {
                    evaluateExpressions(
                        expressions,
                        scopes,
                        origins + OriginNode("While block", expressions),
                        indexLabel = "Expression"
                    )
                    latestValue = evaluateExpression(
                        condition, scopes,
                        origins + whileConditionOrigin
                    ).asBoolean()!!
                }
                createNullObject()
            }
        )
    )
}