package com.davidlukash.jsonmath.engine.normal

import com.davidlukash.jsonmath.data.Object
import com.davidlukash.jsonmath.data.ObjectType
import com.davidlukash.jsonmath.engine.basic.BasicScope

abstract class Scope(
    val scopeType: ScopeType
) : BasicScope() {
    abstract fun listVariables(): List<VariableDescriptor>

    fun getVariableDescriptor(name: String): VariableDescriptor {
        val variables = listVariables()
        val variable = variables.find { it.name == name }
        if (variable == null) throw LanguageException(
            "Variable $name does not exist",
            "VariableNotFoundException",
        )
        return variable
    }

    fun variableExists(name: String): Boolean {
        return listVariables().any { it.name == name }
    }

    fun getVariable(name: String): Object {
        val variable = getVariableDescriptor(name)
        if (variable.get == null) throw LanguageException(
            "Variable $name is not readable",
            "VariableUnreadableException",
        )
        return variable.get()
    }

    fun setVariable(name: String, value: Object) {
        if (variableExists(name)) {
            val variable = getVariableDescriptor(name)
            if (variable.set == null) throw LanguageException(
                "Variable $name is not mutable",
                "VariableImmutableException",
            )
            if (!variable.expectedTypeNullable && value.objectType == ObjectType.NULL) throw LanguageException(
                "Variable $name is not nullable",
                "InvalidTypeException",
            )
            if (variable.expectedType != null && value.objectType != ObjectType.NULL)
                if (value.objectType != variable.expectedType)
                    throw LanguageException(
                        "Variable $name is a ${variable.expectedType.toNaturalName()}",
                        "InvalidTypeException",
                    )

            variable.set(value)
        } else {
            addVariable(name, value)
        }
    }

    abstract fun addVariable(name: String, value: Object)
}