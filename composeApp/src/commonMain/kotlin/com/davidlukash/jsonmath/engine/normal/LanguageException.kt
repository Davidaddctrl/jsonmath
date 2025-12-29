package com.davidlukash.jsonmath.engine.normal

import com.davidlukash.jsonmath.createNullObject
import com.davidlukash.jsonmath.createObject
import com.davidlukash.jsonmath.data.Object
import com.davidlukash.jsonmath.engine.basic.OriginNode

class LanguageException(message: String, val exceptionType: String, val origins: List<OriginNode>? = null) :
    Exception(message) {
    fun toObject(): Object = createObject(
        mapOf(
            createObject("message") to (message?.let { createObject(it) } ?: createNullObject()),
            createObject("exceptionType") to createObject(exceptionType),
            createObject("origins") to (origins?.let { createObject(origins.map { it.toObject() }) }
                ?: createNullObject())
        )
    )
}