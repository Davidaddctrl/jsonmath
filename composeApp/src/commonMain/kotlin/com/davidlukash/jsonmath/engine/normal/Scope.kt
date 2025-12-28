package com.davidlukash.jsonmath.engine.normal

import com.davidlukash.jsonmath.data.Object
import com.davidlukash.jsonmath.data.ObjectType
import com.davidlukash.jsonmath.engine.basic.BasicScope
import com.davidlukash.jsonmath.engine.basic.OriginNode

abstract class Scope(
    val scopeType: ScopeType
) : BasicScope() {
    abstract fun listVariables(): List<VariableDescriptor>

    fun getVariableDescriptor(name: String, origins: List<OriginNode>): VariableDescriptor {
        val variables = listVariables()
        val variable = variables.find { it.name == name }
        if (variable == null) throw LanguageException(
            "Variable $name does not exist",
            "VariableNotFoundException",
            origins
        )
        return variable
    }

    fun variableExists(name: String): Boolean {
        return listVariables().any { it.name == name }
    }

    fun getVariable(name: String, origins: List<OriginNode>): Object {
        val variable = getVariableDescriptor(name, origins)
        if (variable.get == null) throw LanguageException(
            "Variable $name is not readable",
            "VariableUnreadableException",
            origins
        )
        return variable.get()
    }

    fun setVariable(name: String, value: Object, origins: List<OriginNode>) {
        if (variableExists(name)) {
            val variable = getVariableDescriptor(name, origins)
            if (variable.set == null) throw LanguageException(
                "Variable $name is not mutable",
                "VariableImmutableException",
                origins
            )
            if (!variable.expectedTypeNullable && value.objectType == ObjectType.NULL) throw LanguageException(
                "Variable $name is not nullable",
                exceptionType = "InvalidTypeException",
                origins
            )
            if (variable.expectedType != null && value.objectType != ObjectType.NULL)
                if (value.objectType != variable.expectedType)
                    throw LanguageException(
                        "Variable $name is a ${variable.expectedType.toNaturalName()}",
                        exceptionType = "InvalidTypeException",
                        origins
                    )

            variable.set(value)
        } else {
            addVariable(name, value, origins)
        }
    }

    abstract fun addVariable(name: String, value: Object, origins: List<OriginNode>)
}