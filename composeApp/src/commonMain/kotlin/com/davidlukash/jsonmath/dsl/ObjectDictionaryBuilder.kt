package com.davidlukash.jsonmath.dsl

import com.davidlukash.jsonmath.data.Object

@BuilderDSLMarker
class ObjectDictionaryBuilder {
    val dictionary: MutableMap<Object, Object> = mutableMapOf()

    fun appendPair(keyBuilder: (ObjectBuilder.() -> Unit), valueBuilder: (ObjectBuilder.() -> Unit)) {
        val keyObjectBuilder = ObjectBuilder()
        keyBuilder.invoke(keyObjectBuilder)

        val valueObjectBuilder = ObjectBuilder()
        valueBuilder.invoke(valueObjectBuilder)
        dictionary[keyObjectBuilder.obj] = valueObjectBuilder.obj
    }
}