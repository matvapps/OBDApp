package com.matvappstudio.brrrum.obd

expect object ExpressionEvaluator {
    fun evaluate(equation: String, a: Int, b: Int, c: Int, d: Int): Double
}
