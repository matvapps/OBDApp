package com.matvappstudio.brrrum.obd

import org.mariuszgromada.math.mxparser.Argument
import org.mariuszgromada.math.mxparser.Expression
import org.mariuszgromada.math.mxparser.Function as MxFunction

actual object ExpressionEvaluator {
    actual fun evaluate(equation: String, a: Int, b: Int, c: Int, d: Int): Double {
        return try {
            val formula = equation.lowercase()
                .replace("int24(a:b:c)", "((a*65536)+(b*256)+c)")

            val func = MxFunction("At(a,b,c,d) = $formula")
            val expression = Expression(
                "At(a,b,c,d)",
                func,
                Argument("a = $a"),
                Argument("b = $b"),
                Argument("c = $c"),
                Argument("d = $d")
            )
            expression.calculate()
        } catch (e: Exception) {
            Double.NaN
        }
    }
}
