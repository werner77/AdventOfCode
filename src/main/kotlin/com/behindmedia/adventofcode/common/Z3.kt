package com.behindmedia.adventofcode.common

import com.microsoft.z3.*
import java.math.BigDecimal
import java.math.MathContext

// 1. Lightweight data holder for 2D vector expressions
data class Vec2(
    val x: ArithExpr<RealSort>,
    val y: ArithExpr<RealSort>
)

// 2. DSL Scope that hides 'ctx' and provides natural math operators
class Z3Scope(val ctx: Context) {
    private val solver: Solver = ctx.mkSolver()
    private val definedVectors = mutableMapOf<String, Vec2>()
    private val definedScalars = mutableMapOf<String, ArithExpr<RealSort>>()

    // --- Variable & Constant Constructors ---

    fun vec2(name: String): Vec2 =
        definedVectors.getOrPut(name) {
            Vec2(ctx.mkRealConst("$name.x"), ctx.mkRealConst("$name.y"))
        }

    fun vec2(x: Int, y: Int): Vec2 = Vec2(ctx.mkReal(x), ctx.mkReal(y))
    fun vec2(x: Double, y: Double): Vec2 = Vec2(ctx.mkReal(x.toString()), ctx.mkReal(y.toString()))
    fun vec2(point: Coordinate): Vec2 = vec2(point.x, point.y)

    fun real(name: String): ArithExpr<RealSort> =
        definedScalars.getOrPut(name) { ctx.mkRealConst(name) }

    fun real(value: Int): ArithExpr<RealSort> = ctx.mkReal(value)
    fun real(value: Double): ArithExpr<RealSort> = ctx.mkReal(value.toString())

    fun isDefined(name: String): Boolean = name in definedVectors || name in definedScalars

    // --- Vector Operators ---

    operator fun Vec2.plus(other: Vec2) = Vec2(ctx.mkAdd(x, other.x), ctx.mkAdd(y, other.y))
    operator fun Vec2.minus(other: Vec2) = Vec2(ctx.mkSub(x, other.x), ctx.mkSub(y, other.y))
    operator fun Vec2.unaryMinus() = Vec2(ctx.mkUnaryMinus(x), ctx.mkUnaryMinus(y))

    // Scalar * Vector and Vector * Scalar
    operator fun ArithExpr<RealSort>.times(v: Vec2) = Vec2(ctx.mkMul(this, v.x), ctx.mkMul(this, v.y))
    operator fun Vec2.times(s: ArithExpr<RealSort>) = s * this
    operator fun Int.times(v: Vec2) = real(this) * v
    operator fun Vec2.times(s: Int) = real(s) * this

    // Dot product & Squared Magnitude
    infix fun Vec2.dot(other: Vec2): ArithExpr<RealSort> =
        ctx.mkAdd(ctx.mkMul(x, other.x), ctx.mkMul(y, other.y))

    fun Vec2.magnitudeSquared(): ArithExpr<RealSort> = this dot this

    // Vector Equality
    infix fun Vec2.eq(other: Vec2): BoolExpr =
        ctx.mkAnd(ctx.mkEq(x, other.x), ctx.mkEq(y, other.y))

    // --- Scalar Operators ---

    operator fun ArithExpr<RealSort>.plus(other: ArithExpr<RealSort>): ArithExpr<RealSort> = ctx.mkAdd(this, other)
    operator fun ArithExpr<RealSort>.minus(other: ArithExpr<RealSort>): ArithExpr<RealSort> = ctx.mkSub(this, other)
    operator fun ArithExpr<RealSort>.times(other: ArithExpr<RealSort>): ArithExpr<RealSort> = ctx.mkMul(this, other)
    operator fun Int.times(other: ArithExpr<RealSort>): ArithExpr<RealSort> = ctx.mkMul(real(this), other)

    infix fun ArithExpr<RealSort>.eq(other: ArithExpr<RealSort>): BoolExpr = ctx.mkEq(this, other)
    infix fun ArithExpr<RealSort>.eq(other: Int): BoolExpr = ctx.mkEq(this, real(other))

    // --- Constraint & Solving Helpers ---

    fun assert(vararg constraints: BoolExpr) {
        solver.add(*constraints)
    }

    fun solve(): Z3Solution? {
        return when (solver.check()) {
            Status.SATISFIABLE -> Z3Solution(solver.model, definedVectors, definedScalars)
            else -> null
        }
    }
}

// 3. Clean wrapper for reading solved values
class Z3Solution(
    private val model: Model,
    private val vectors: Map<String, Vec2>,
    private val scalars: Map<String, ArithExpr<RealSort>>
) {
    fun getVec2(name: String): Pair<Double, Double> {
        val v = vectors[name] ?: error("Vector $name not found")
        return Pair(
            model.evaluate(v.x, true).toDouble(),
            model.evaluate(v.y, true).toDouble()
        )
    }

    fun getScalar(name: String): Double {
        val s = scalars[name] ?: error("Scalar $name not found")
        return model.evaluate(s, true).toDouble()
    }
}

private fun Expr<RealSort>.toDouble(): Double = when (this) {
    is RatNum -> {
        val num = BigDecimal(bigIntNumerator)
        val den = BigDecimal(bigIntDenominator)
        num.divide(den, MathContext.DECIMAL64).toDouble()
    }
    is AlgebraicNum -> {
        // Fallback if a non-linear equation produces an irrational root (e.g. sqrt(2))
        toLower(16).toDouble()
    }
    else -> error("Unexpected Z3 real expression type: ${this::class.simpleName} ($this)")
}

// 4. Entry point that automatically closes native Z3 memory
fun <T> z3(block: Z3Scope.() -> T): T =
    Context().use { ctx -> Z3Scope(ctx).block() }
