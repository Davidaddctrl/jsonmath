package com.davidlukash.jsonmath.engine.normal

import com.davidlukash.jsonmath.createNullObject
import com.davidlukash.jsonmath.createObject
import com.davidlukash.jsonmath.data.Object
import com.davidlukash.jsonmath.data.ObjectType

class ArgumentDescriptor(
    val name: String,
    val type: ObjectType?,
    val nullable: Boolean = false,
    val optional: Boolean = false,
    val optionalDefault: Object = createNullObject(),
) {
    fun toObject(): Object = createObject(
        mapOf(
            createObject("name") to createObject(this.name),
            createObject("type") to createObject(this.type?.toNaturalName() ?: "Any"),
            createObject("nullable") to createObject(this.nullable),
            createObject("optional") to createObject(this.optional),
            createObject("optionalDefault") to this.optionalDefault
        )
    )
}