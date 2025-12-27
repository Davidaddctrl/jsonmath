package com.davidlukash.jsonmath.dsl

@BuilderDSLMarker
class FunctionBuilder : ExpressionListBuilder() {
    lateinit var name: String
}
