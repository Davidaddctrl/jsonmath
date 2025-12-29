package com.davidlukash.jsonmath.engine.normal.standard

import com.davidlukash.jsonmath.createNullObject
import com.davidlukash.jsonmath.createObject
import com.davidlukash.jsonmath.data.ObjectType
import com.davidlukash.jsonmath.engine.normal.ArgumentDescriptor
import com.davidlukash.jsonmath.engine.normal.Engine
import com.davidlukash.jsonmath.engine.normal.FunctionDescriptor
import com.davidlukash.jsonmath.engine.normal.LanguageException
import com.davidlukash.jsonmath.engine.normal.Scope

fun <T : Scope> Engine<T>.registerStandardException() {
    registerFunctions(
        listOf(
            FunctionDescriptor(
                name = "exception.tryCatch",
                description = "Runs the try block and if an exception occurs runs the catch block" +
                        " with the exception in the local scope under the name specified by the exceptionName" +
                        " argument as a dictionary with type, message, origins" +
                        "Then executes the finally block no matter if an exception was raised or not. " +
                        "Returns the output of the try block or the catch if an exception was caught",
                returnType = null,
                returnTypeNullable = true,
                arguments = listOf(
                    ArgumentDescriptor(name = "tryBlock", type = ObjectType.LIST),
                    ArgumentDescriptor(name = "catchBlock", type = ObjectType.LIST),
                    ArgumentDescriptor(name = "exceptionName", type = ObjectType.STRING),
                    ArgumentDescriptor(
                        name = "finallyBlock", type = ObjectType.LIST,
                        optional = true, optionalDefault = createObject(listOf())
                    ),
                )
            ) { args, scopes, origins ->
                val tryBlockUnchecked = args[0].asList()!!
                val catchBlockUnchecked = args[1].asList()!!
                val exceptionName = args[2].asString()!!
                val finallyBlockUnchecked = args[3].asList()!!

                checkListArgument(
                    name, "tryBlock", false,
                    ObjectType.EXPRESSION, tryBlockUnchecked
                )
                checkListArgument(
                    name, "catchBlock", false,
                    ObjectType.EXPRESSION, catchBlockUnchecked
                )
                checkListArgument(
                    name, "finallyBlock", false,
                    ObjectType.EXPRESSION, finallyBlockUnchecked
                )

                val tryBlock = tryBlockUnchecked.map { it.asExpression()!! }
                val catchBlock = catchBlockUnchecked.map { it.asExpression()!! }
                val finallyBlock = finallyBlockUnchecked.map { it.asExpression()!! }

                try {
                    evaluateExpressions(tryBlock, scopes, origins, indexLabel = "expression").lastOrNull()
                        ?: createNullObject()
                } catch (e: LanguageException) {
                    scopes.last().setVariable(exceptionName, e.toObject())
                    evaluateExpressions(catchBlock, scopes, origins, indexLabel = "expression").lastOrNull()
                        ?: createNullObject()
                } finally {
                    evaluateExpressions(finallyBlock, scopes, origins, indexLabel = "expression")
                }
            },
            FunctionDescriptor(
                name = "exception.throw",
                description = "Throws the exception",
                returnType = ObjectType.NULL,
                returnTypeNullable = true,
                arguments = listOf(
                    ArgumentDescriptor(name = "exception", type = ObjectType.DICTIONARY)
                )
            ) { args, _, _ ->
                val exception = args[0].asDictionary()!!

                if (!exception.containsKey(createObject("message")) || !exception.containsKey(
                        createObject("exceptionType")
                    )
                ) {
                    throw LanguageException(
                        "Function $name takes an exception in dictionary format {message: String, exceptionType: String}",
                        "InvalidTypeException",
                    )
                }

                val message = exception[createObject("message")]!!.asString("Function $name exception[message]")
                val exceptionType = exception[createObject("message")]!!.asString("Function $name exception[message]")

                throw LanguageException(
                    message,
                    exceptionType
                )
            }
        )
    )
}