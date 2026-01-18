package com.johler.restalc

import com.johler.restalc.Promille.Val
import java.text.NumberFormat
import org.junit.jupiter.api.Test

import org.junit.jupiter.api.Assertions.*
import org.hamcrest.MatcherAssert.*
import org.hamcrest.Matchers.*
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.function.Executable

class PromilleTest {
    private fun assertValEquals(lhs: Val, rhs: Val) {
        assertAll(
            { assertEquals(lhs.min, rhs.min) },
            { assertEquals(lhs.avg, rhs.avg) },
            { assertEquals(lhs.max, rhs.max) },
        )
    }

    @Test
    fun testValOperations() {
        val zero = Val()
        val v1 = zero.add(42.69f)
        assertValEquals(Val(42.69f, 42.69f, 42.69f), v1)
        val v2 = v1.add(42.69f)
        assertValEquals(v1.mult(2f), v2)
        val v3 = v2.sub(42.69f)
        assertValEquals(v1, v3)
        val v4 = v2.div(2f)
        assertValEquals(v1, v4)
    }

    @Test
    fun testParseFloatLoc() {
        // TO DO: Use Android locale somehow???
        val str = NumberFormat.getNumberInstance().format(42.69)
        assertEquals(42.69f, Promille.parseFloatLoc(str))
        assertEquals(0.0f, Promille.parseFloatLoc("foobar"))
    }

    data class TestResult(val calculator: Promille, val value: Val)

    fun testGenderVariants(method: Int): TestResult {
        val init = mutableMapOf<String, Any>(
            "method" to method,
        )
        val calculator1 = Promille(mockContext(init)) // using all default preferences

        assertEquals(method, calculator1.method)
        assertEquals(0f, calculator1.concentration) // properly initialize

        // Default values from UI
        calculator1.calc(0.07952565f, 3.0f, Promille.REGULAR, Promille.MALE, 42, 1.8f, 85f, 0.5f)

        var maxTime = calculator1.delayed
        var max = calculator1.rest(maxTime)
        var soberTime = calculator1.timeFor(max, 0.0f)
        var fromStart = soberTime.add(calculator1.delayed)
        val rest1 = calculator1.rest(fromStart.avg)
        assertEquals(0f, rest1.avg)
        assertNotEquals(0f, rest1.max)

        val calculator2 = Promille(mockContext(init)) // using all default preferences

        calculator2.calc(0.07952565f, 3.0f, Promille.REGULAR, Promille.FEMALE, 42, 1.8f, 85f, 0.5f)
        maxTime = calculator2.delayed
        max = calculator2.rest(maxTime)
        soberTime = calculator2.timeFor(max, 0.0f)
        fromStart = soberTime.add(calculator2.delayed)
        val rest2 = calculator2.rest(fromStart.avg)
        assertEquals(0f, rest2.avg)
        assertNotEquals(0f, rest2.max)
        assertThat(rest1.max, lessThan(rest2.max)) // sorry, ladies!

        return TestResult(calculator2, rest2)
    }

    @Test
    fun testWidmarkVsWatson() {
        val (widmark, resWidmark) = testGenderVariants(Promille.WIDMARK)
        val (watson, resWatson) = testGenderVariants(Promille.WIDMARK_WATSON)

        assertThrows<AssertionError>({ assertValEquals(resWidmark, resWatson) })
        assertNotEquals(resWidmark.toString(), resWatson.toString())

        // some sanity checks / coverage tests
        assertNotEquals(widmark.reduction, watson.reduction)
        assertNotEquals(widmark.tbw, watson.tbw)
        assertEquals(0f, widmark.tbw)
        assertEquals(widmark.mealDelay, watson.mealDelay)
        assertEquals(widmark.time, watson.time)
        assertEquals(widmark.legal, watson.legal)

    }

    @Test
    fun testConfig() {
        val org = mapOf<String, Any>(
            "method" to Promille.WIDMARK_WATSON, "var" to 0.040f, "rate" to 0.15f,
            "rvar" to 0.042f, "rf" to 0.66f, "rm" to 0.73f, "rfv" to 0.082f, "rmv" to 0.067f
        )
        val prefs = org.toMutableMap()
        assertEquals(org, prefs) // Just to show off later ;)

        val calculator = Promille(mockPreferences(prefs))
        calculator.setConfig(Promille.WIDMARK, 0.042f, 0.15f, 0.069f, 0.69f, 0.72f, 0.083f, 0.066f)

        assertNotEquals(org, prefs)

        val changed = listOf("method", "var", "rvar", "rf", "rm", "rfv", "rmv")

        fun assertStatus(k: String, v: Any) {
            if (k in changed) assertNotEquals(v, prefs[k], "prefs[\"$k\"] should differ")
            else assertEquals(v, prefs[k], "prefs[\"$k\"] should be equal")
        }
        assertAll(
            org.entries.map { (k: String, v: Any) ->
                Executable({ assertStatus(k, v) })
            }
        )
    }

}