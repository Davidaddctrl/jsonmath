package com.davidlukash.jsonmath.engine.normal

import com.davidlukash.jsonmath.createObject
import com.davidlukash.jsonmath.data.Object
import com.davidlukash.jsonmath.data.ObjectType

data class VariableDescriptor(
    val name: String,
    val expectedType: ObjectType? = null,
    val expectedTypeNullable: Boolean = true,
    val set: ((Object) -> Unit)? = null,
    val get: (() -> Object)? = null,
) {
    fun toObject(): Object = createObject(
        mapOf(
            createObject("name") to createObject(name),
            createObject("mutable") to createObject(set != null),
            createObject("readable") to createObject(get != null),
        )
    )
}