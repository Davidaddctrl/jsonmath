package com.davidlukash.jsonmath.engine.normal

import com.davidlukash.jsonmath.engine.basic.OriginNode
import com.davidlukash.jsonmath.data.Object
import com.davidlukash.jsonmath.data.ObjectType
import com.davidlukash.jsonmath.engine.basic.BasicEngine
import com.davidlukash.jsonmath.engine.normal.standard.registerStandardCompare
import com.davidlukash.jsonmath.engine.normal.standard.registerStandardControl
import com.davidlukash.jsonmath.engine.normal.standard.registerStandardDictionary
import com.davidlukash.jsonmath.engine.normal.standard.registerStandardException
import com.davidlukash.jsonmath.engine.normal.standard.registerStandardList
import com.davidlukash.jsonmath.engine.normal.standard.registerStandardMath
import com.davidlukash.jsonmath.engine.normal.standard.registerStandardReflection
import com.davidlukash.jsonmath.engine.normal.standard.registerStandardString
import com.davidlukash.jsonmath.engine.normal.standard.registerStandardType
import com.davidlukash.jsonmath.engine.normal.standard.registerStandardVariable
import com.ionspin.kotlin.bignum.decimal.DecimalMode
import kotlin.collections.plus

abstract class Engine<T : Scope>(
    val decimalMode: DecimalMode
) : BasicEngine<T>() {
    private val functions: MutableList<FunctionDescriptor<T>> = mutableListOf()

    fun getAllFunctions(): List<FunctionDescriptor<T>> = functions.toList()

    fun describeFunction(descriptor: FunctionDescriptor<T>): String {
        return buildString {
            appendLine(descriptor.description)
            append(descriptor.name)
            append('(')
            val finiteArguments = descriptor.arguments.map { argument ->
                "${argument.name}: ${argument.type?.toNaturalName() ?: "Any"}${if (argument.nullable) "?" else ""}" +
                        if (argument.optional) " = ${argument.optionalDefault.toLanguageString()}" else ""
            }
            val infiniteArgument = if (descriptor.infiniteArguments)
                "*${descriptor.infiniteArgumentsName}: ${descriptor.infiniteArgumentsType?.toNaturalName() ?: "Any"}" +
                        (if (descriptor.infiniteArgumentsNullable) "?" else "")
            else null
            val arguments = (finiteArguments + infiniteArgument).mapNotNull { it }
            append(arguments.joinToString(", "))
            append("): ")
            append(descriptor.returnType?.toNaturalName() ?: "Any")
            if (descriptor.returnTypeNullable) append("?")
        }
    }

    fun registerStandardFunctions() {
        registerStandardVariable()
        registerStandardControl()
        registerStandardMath()
        registerStandardString()
        registerStandardList()
        registerStandardDictionary()
        registerStandardCompare()
        registerStandardReflection()
        registerStandardException()
        registerStandardType()
    }

    fun registerFunction(function: FunctionDescriptor<T>) {
        functions.add(function)
    }

    fun registerFunctions(functions: List<FunctionDescriptor<T>>) {
        functions.forEach { registerFunction(it) }
    }

    fun unregisterFunction(name: String) {
        functions.removeAll { it.name == name }
    }

    override fun evaluateFunctionCall(
        name: String,
        arguments: List<Object>,
        scopes: List<T>,
        origins: List<OriginNode>
    ): Object {
        return withHandling(origins) {
            val function = functions.find { it.name == name }
            if (function == null) throw LanguageException(
                "Function $name does not exist",
                "FunctionDoesNotExistException",
                origins
            )
            val requiredArguments = function.arguments.filter { !it.optional }
            val optionalArguments = function.arguments.filter { it.optional }
            val infiniteArguments = function.infiniteArguments
            if (function.arguments.takeLast(optionalArguments.size) != optionalArguments)
                throw LanguageException(
                    "Function $name has a wrong definition. An optional argument cannot be between two required arguments",
                    "InvalidFunctionDefinitionError",
                    origins
                )

            if (optionalArguments.isNotEmpty() && infiniteArguments)
                throw LanguageException(
                    "Function $name has a wrong definition. Cannot use optional and infinite arguments",
                    "InvalidFunctionDefinitionError",
                    origins
                )
            if (!infiniteArguments) {
                if (arguments.size !in (requiredArguments.size)..(requiredArguments.size + optionalArguments.size)) {
                    if (optionalArguments.isEmpty()) {
                        throw LanguageException(
                            "Function $name takes ${requiredArguments.size} arguments",
                            "InvalidArgumentsException",
                            origins
                        )
                    } else {
                        throw LanguageException(
                            "Function $name takes anywhere between ${requiredArguments.size - optionalArguments.size} and ${requiredArguments.size} arguments",
                            "InvalidArgumentsException",
                            origins
                        )
                    }
                }
            } else {
                if (arguments.size < requiredArguments.size) throw LanguageException(
                    "Function $name takes at least ${requiredArguments.size}",
                    "InvalidArgumentsException",
                    origins
                )
            }
            requiredArguments.forEachIndexed { index, argument ->
                val obj = arguments[index]
                checkArgument(name, argument, obj, origins)
            }
            optionalArguments.forEachIndexed { index, argument ->
                val obj = arguments.getOrNull(index + requiredArguments.size)
                if (obj != null) {
                    checkArgument(name, argument, obj, origins)
                }
            }
            if (infiniteArguments) {
                val afterArguments = arguments.takeLast(arguments.size - requiredArguments.size)
                afterArguments.forEach { argument ->
                    checkInfiniteArgument(
                        name,
                        function.infiniteArgumentsName ?: "none",
                        function.infiniteArgumentsNullable,
                        function.infiniteArgumentsType,
                        argument,
                        origins
                    )
                }
            }
            val providedArguments = mutableListOf<Object>()
            if (optionalArguments.isNotEmpty()) {
                val amountProvided = arguments.size - requiredArguments.size
                val amountNotProvided = optionalArguments.size - amountProvided
                val notProvidedOptionals = optionalArguments.takeLast(amountNotProvided)
                providedArguments.addAll(
                    notProvidedOptionals.map { it.optionalDefault }
                )
            }
            val onCallFunc = function.onCall
            function.onCallFunc(arguments + providedArguments, scopes, origins)
        }
    }

    fun checkArgument(
        functionName: String,
        argument: ArgumentDescriptor,
        obj: Object,
        origins: List<OriginNode>
    ) {
        val nullable = argument.nullable
        val type = argument.type
        if (!nullable && obj.objectType == ObjectType.NULL) throw LanguageException(
            "Function $functionName takes non-null type for argument ${argument.name}",
            "InvalidTypeException",
            origins
        )
        if (type != null && obj.objectType != ObjectType.NULL) {
            if (obj.objectType != type) throw LanguageException(
                "Function $functionName takes ${type.toNaturalName()} for argument ${argument.name}",
                "InvalidTypeException",
                origins
            )
        }
    }

    fun checkInfiniteArgument(
        functionName: String,
        argumentName: String,
        nullable: Boolean,
        type: ObjectType?,
        obj: Object,
        origins: List<OriginNode>
    ) {
        if (!nullable && obj.objectType == ObjectType.NULL) throw LanguageException(
            "Function $functionName takes non-null type for infinite arguments $argumentName",
            "InvalidTypeException",
            origins
        )
        if (type != null && obj.objectType != ObjectType.NULL) {
            if (obj.objectType != type) throw LanguageException(
                "Function $functionName takes ${type.toNaturalName()} for infinite arguments $argumentName",
                "InvalidTypeException",
                origins
            )
        }
    }

    fun checkListArgument(
        functionName: String,
        argumentName: String,
        itemsNullable: Boolean,
        itemsType: ObjectType?,
        list: List<Object>,
        origins: List<OriginNode>
    ) {
        list.forEach { obj ->
            if (!itemsNullable && obj.objectType == ObjectType.NULL) throw LanguageException(
                "Function $functionName takes non-null list for argument $argumentName",
                "InvalidTypeException",
                origins
            )
            if (itemsType != null && obj.objectType != ObjectType.NULL) {
                if (obj.objectType != itemsType) throw LanguageException(
                    "Function $functionName takes ${itemsType.toNaturalName()} list for argument $argumentName",
                    "InvalidTypeException",
                    origins
                )
            }
        }
    }

    override fun withHandling(origins: List<OriginNode>, block: () -> Object): Object {
        return try {
            block()
        } catch (e: Exception) {
            if (e is LanguageException) {
                if (e.origins != null)
                    throw e
                else {
                    val languageException = LanguageException(
                        e.message ?: "No message provided",
                        e.exceptionType,
                        origins
                    )
                    throw languageException
                }
            }
            val languageException = LanguageException(
                e.message ?: "No message provided",
                exceptionType = e.toString().split(":").getOrNull(0)
                    ?.split(".")?.let { it.getOrNull(it.size - 1) }?: "UnknownException",
                origins = origins
            )
            throw languageException
        }
    }

    abstract fun createScope(scopeType: ScopeType): T
}