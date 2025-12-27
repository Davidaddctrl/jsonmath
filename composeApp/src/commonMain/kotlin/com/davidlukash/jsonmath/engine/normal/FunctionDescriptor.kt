package com.davidlukash.jsonmath.engine.normal

import com.davidlukash.jsonmath.createNullObject
import com.davidlukash.jsonmath.createObject
import com.davidlukash.jsonmath.engine.basic.OriginNode
import com.davidlukash.jsonmath.data.Object
import com.davidlukash.jsonmath.data.ObjectType

class FunctionDescriptor<T : Scope>(
    val name: String,
    val description: String,
    val returnType: ObjectType?,
    val returnTypeNullable: Boolean = false,
    val arguments: List<ArgumentDescriptor> = listOf(),
    val infiniteArgumentsName: String? = null,
    val infiniteArguments: Boolean = false,
    val infiniteArgumentsNullable: Boolean = false,
    val infiniteArgumentsType: ObjectType? = null,
    val onCall: FunctionDescriptor<T>.(List<Object>, List<T>, List<OriginNode>) -> Object,
) {
    fun toObject(): Object = createObject(
        mapOf(
            createObject("name") to createObject(this.name),
            createObject("description") to createObject(this.description),
            createObject("returnType") to createObject(this.returnType?.toNaturalName() ?: "Any"),
            createObject("returnTypeNullable") to createObject(this.returnTypeNullable),
            createObject("arguments") to createObject(this.arguments.map { it.toObject() }),
            createObject("infiniteArgumentsName") to (
                    this.infiniteArgumentsName?.let { createObject(it) } ?: createNullObject()
                    ),
            createObject("infiniteArguments") to createObject(this.infiniteArguments),
            createObject("infiniteArgumentsNullable") to createObject(this.infiniteArgumentsNullable),
            createObject("infiniteArgumentsType") to createObject(this.infiniteArgumentsType?.toNaturalName() ?: "Any")
        )
    )
}