package com.deathunter.sudoku.data

import kotlin.math.sqrt

data class Vector2i(val x: Int, val y: Int) {

    fun magnitude(): Double {
        val dx = x.toDouble()
        val dy = y.toDouble()
        return sqrt(dx * dx + dy * dy)
    }

    companion object {
        fun zero(): Vector2i = from(0, 0)
        fun unitX(value: Int): Vector2i = from(value, 0)
        fun unitY(value: Int): Vector2i = from(0, value)

        fun from(x: Int, y: Int) = Vector2i(x, y)
        fun from(value: Int) = from(value, value)
    }
}

operator fun Vector2i.plus(other: Vector2i) = Vector2i(x + other.x, y + other.y)
operator fun Vector2i.minus(other: Vector2i) = Vector2i(x - other.x, y - other.y)
operator fun Vector2i.times(scalar: Int) = Vector2i(x * scalar, y * scalar)
operator fun Vector2i.unaryMinus() = Vector2i(-x, -y)
operator fun Vector2i.rem(scalar: Int) = Vector2i(x % scalar, y % scalar)
operator fun Vector2i.div(scalar: Int) = Vector2i(x / scalar, y / scalar)
