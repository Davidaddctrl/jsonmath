package com.davidlukash.jsonmath

import com.davidlukash.jsonmath.data.Object
import com.davidlukash.jsonmath.data.ObjectType
import com.davidlukash.jsonmath.engine.basic.OriginNode
import com.davidlukash.jsonmath.engine.normal.ArgumentDescriptor
import com.davidlukash.jsonmath.engine.normal.Engine
import com.davidlukash.jsonmath.engine.normal.EnumScopeType
import com.davidlukash.jsonmath.engine.normal.FunctionDescriptor
import com.davidlukash.jsonmath.engine.normal.LanguageException
import com.davidlukash.jsonmath.engine.normal.Scope
import com.davidlukash.jsonmath.engine.normal.ScopeType
import com.davidlukash.jsonmath.engine.normal.VariableDescriptor
import com.ionspin.kotlin.bignum.decimal.DecimalMode
import com.ionspin.kotlin.bignum.decimal.RoundingMode
import kotlinx.serialization.json.Json
import java.io.File

class TestScope(
    scopeType: ScopeType
) : Scope(scopeType) {
    val localVariables = mutableMapOf<String, Object>()

    override fun listVariables(): List<VariableDescriptor> {
        return localVariables.keys.map { key ->
            VariableDescriptor(
                name = "locals.$key",
                set = { localVariables[key] = it },
            ) { localVariables[key]!! }
        }
    }

    override fun addVariable(
        name: String,
        value: Object
    ) {
        val parts = name.split(".")
        if (parts.isEmpty()) throw LanguageException(
            "Invalid variable name $name",
            "VariableNameInvalidException",
        )
        val first = parts[0]
        when (first) {
            "locals" -> {
                if (scopeType.type == EnumScopeType.GLOBAL) throw LanguageException(
                    "Cannot set a local variable in a global scope",
                    "WrongScopeException",
                )
                if (parts.size != 2) throw LanguageException(
                    "Invalid variable name $name. Locals require exactly 2 parts",
                    "VariableNameInvalidException",
                )
                val second = parts[1]
                localVariables[second] = value
            }

            else -> throw LanguageException(
                "Invalid variable name $name",
                "VariableNameInvalidException",
            )
        }
    }
}

class TestEngine() : Engine<TestScope>(
    decimalMode = DecimalMode(
        decimalPrecision = 33L,
        roundingMode = RoundingMode.FLOOR,
        scale = 2L
    )
) {
    override fun createScope(scopeType: ScopeType): TestScope = TestScope(scopeType)
}

fun main() {
    val engine = TestEngine()
    val globalScope = TestScope(ScopeType(EnumScopeType.GLOBAL))
    val localScope = TestScope(ScopeType(EnumScopeType.LOCAL))
    val origin = OriginNode("Kotlin Call")
    val json = Json {
        prettyPrint = true
    }
    engine.registerStandardFunctions()
    engine.registerFunction(
        FunctionDescriptor(
            name = "testFunction",
            returnType = null,
            returnTypeNullable = true,
            description = "",
            arguments = listOf(
                ArgumentDescriptor(name = "test", type = ObjectType.STRING, nullable = true),
            )
        ) { _, _, _ ->
            createNullObject()
        }
    )
    val functionsFile = File("/home/david/JetbrainsProjects/jsonmath2/functions.txt")
    functionsFile.writeText(
        engine.getAllFunctions().joinToString(separator = "\n") {
            engine.describeFunction(it)
        }
    )
    val expressions = buildExpressionList {
        appendFunction {
            name = "testFunction"
            appendNullObject()
        }
        appendFunction {
            name = "variable.set"
            appendString("locals.test")
            appendString("TestString")
        }
        appendFunction {
            name = "variable.set"
            appendString("locals.money")
            appendNumber("1000")
        }
        appendFunction {
            name = "variable.set"
            appendString("locals.money2")
            appendNumber("900")
        }
        appendFunction {
            name = "variable.set"
            appendString("locals.money3")
            appendNumber("800")
        }
        appendFunction {
            name = "variable.get"
            appendString("locals.test")
        }
        appendFunction {
            name = "variable.exists"
            appendString("locals.test")
        }
        appendFunction {
            name = "variable.exists"
            appendString("locals.nonExistent")
        }
        appendFunction {
            name = "variable.mutable"
            appendString("locals.test")
        }
        appendFunction {
            name = "control.dynamicCall"
            appendString("math.sum")
            appendList {
                appendNumber("100")
                appendNumber("10")
            }
        }
        appendFunction {
            name = "control.evaluate"
            appendList {
                appendFunction {
                    name = "math.subtract"
                    appendNumber("100")
                    appendNumber("10")
                }
            }
        }
        appendFunction {
            name = "control.if"
            appendFunction {
                name = "compare.greaterThan"
                appendFunction {
                    name = "variable.get"
                    appendString("locals.money")
                }
                appendNumber("900")
            }
            appendList {
                appendExpression {
                    obj {
                        string("locals.money > 900")
                    }
                }
            }
            appendList {
                appendExpression {
                    obj {
                        string("locals.money <= 900")
                    }
                }
            }
        }
        appendFunction {
            name = "control.if"
            appendFunction {
                name = "compare.greaterThan"
                appendFunction {
                    name = "variable.get"
                    appendString("locals.money2")
                }
                appendNumber("900")
            }
            appendList {
                appendExpression {
                    obj {
                        string("locals.money2 > 900")
                    }
                }
            }
            appendList {
                appendExpression {
                    obj {
                        string("locals.money2 <= 900")
                    }
                }
            }
        }
        appendFunction {
            name = "control.if"
            appendFunction {
                name = "compare.greaterThan"
                appendFunction {
                    name = "variable.get"
                    appendString("locals.money3")
                }
                appendNumber("900")
            }
            appendList {
                appendExpression {
                    obj {
                        string("locals.money3 > 900")
                    }
                }
            }
            appendList {
                appendExpression {
                    obj {
                        string("locals.money3 <= 900")
                    }
                }
            }
        }
        appendFunction {
            name = "control.forEach"
            appendString("locals.i")
            appendFunction {
                name = "list.fromRange"
                appendNumber("2")
                appendNumber("10")
            }
            appendList {
                appendExpression {
                    function {
                        name = "math.product"
                        appendFunction {
                            name = "variable.get"
                            appendString("locals.i")
                        }
                        appendNumber("2")
                    }
                }
            }
        }
        appendFunction {
            name = "variable.set"
            appendString("locals.x")
            appendNumber("10")
        }
        appendFunction {
            name = "variable.set"
            appendString("locals.output")
            appendNumber("0")
        }
        appendFunction {
            name = "control.while" //while
            appendExpression {
                function {
                    name = "compare.smallerThan"
                    appendFunction {
                        name = "variable.get"
                        appendString("locals.x")
                    }
                    appendNumber("20")
                }
            } // x < 20
            appendList {
                appendFunction {
                    name = "variable.set"
                    appendString("locals.output")
                    appendFunction {
                        name = "math.sum"
                        appendFunction {
                            name = "variable.get"
                            appendString("locals.x")
                        }
                        appendFunction {
                            name = "variable.get"
                            appendString("locals.output")
                        }
                    }
                } // locals.output = locals.x + locals.output
                appendFunction {
                    name = "variable.set"
                    appendString("locals.x")
                    appendFunction {
                        name = "math.sum"
                        appendNumber("1")
                        appendFunction {
                            name = "variable.get"
                            appendString("locals.x")
                        }
                    }
                } // locals.x = locals.x + 1
            }
        }
        appendFunction {
            name = "variable.get"
            appendString("locals.output")
        }
        appendFunction {
            name = "variable.get"
            appendString("locals.x")
        }
        appendFunction {
            name = "math.sum"
            appendNumber("50")
            appendNumber("4")
        }
        appendFunction {
            name = "math.subtract"
            appendNumber("50")
            appendNumber("4")
        }
        appendFunction {
            name = "math.product"
            appendNumber("50")
            appendNumber("4")
        }
        appendFunction {
            name = "math.divide"
            appendNumber("50")
            appendNumber("4")
        }
        appendFunction {
            name = "math.floor"
            appendNumber("10.9")
        }
        appendFunction {
            name = "math.ceil"
            appendNumber("10.1")
        }
        appendFunction {
            name = "math.max"
            appendNumber("10")
            appendNumber("20")
            appendNumber("30")
        }
        appendFunction {
            name = "math.min"
            appendNumber("10")
            appendNumber("20")
            appendNumber("30")
        }
        appendFunction {
            name = "math.mod"
            appendNumber("29")
            appendNumber("10")
        }
        appendFunction {
            name = "string.join"
            appendString(" sep ")
            appendString("A")
            appendString("B")
            appendString("C")
        }
        appendFunction {
            name = "string.length"
            appendString("123456789")
        }
        appendFunction {
            name = "string.slice"
            appendString("123456789")
            appendNumber("0")
            appendNumber("4")
        }
        appendFunction {
            name = "string.contains"
            appendString("123456789")
            appendString("78")
        }
        appendFunction {
            name = "string.contains"
            appendString("123456789")
            appendString("43")
        }
        appendFunction {
            name = "list.construct"
            appendString("123456789")
            appendString("78")
        }
        appendFunction {
            name = "variable.set"
            appendString("locals.testList")
            appendList {
                appendNumber("999")
                appendString("abc")
                appendBoolean(true)
            }
        }
        appendFunction {
            name = "list.join"
            appendList {
                appendString("123")
                appendString("321")
            }
            appendList {
                appendString("456")
                appendString("654")
            }
        }
        appendFunction {
            name = "list.get"
            appendFunction {
                name = "variable.get"
                appendString("locals.testList")
            }
            appendNumber("2")
        }
        appendFunction {
            name = "list.replace"
            appendFunction {
                name = "variable.get"
                appendString("locals.testList")
            }
            appendNumber("0")
            appendNumber("2")
        }
        appendFunction {
            name = "list.append"
            appendFunction {
                name = "variable.get"
                appendString("locals.testList")
            }
            appendNumber("0")
        }
        appendFunction {
            name = "list.remove"
            appendFunction {
                name = "variable.get"
                appendString("locals.testList")
            }
            appendNumber("0")
        }
        appendFunction {
            name = "list.size"
            appendFunction {
                name = "variable.get"
                appendString("locals.testList")
            }
        }
        appendFunction {
            name = "list.fromRange"
            appendNumber("0")
            appendNumber("10")
        }
        appendFunction {
            name = "list.getOrDefault"
            appendFunction {
                name = "variable.get"
                appendString("locals.testList")
            }
            appendNumber("5")
        }
        appendFunction {
            name = "list.getOrDefault"
            appendFunction {
                name = "variable.get"
                appendString("locals.testList")
            }
            appendNumber("5")
            appendNumber("5")
        }
    }
    try {
        val evaluated =
            engine.evaluateExpressions(
                expressions, listOf(globalScope, localScope),
                listOf(origin), "expression"
            ).joinToString("\n")
        println("outputs")
        println(evaluated)
    } catch (e: LanguageException) {
        println("Origins: ${json.encodeToString(e.origins)}")
        e.printStackTrace()
    }
}
