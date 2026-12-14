package com.example

import com.example.data.QuickMathEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `quick math evaluator computes valid expressions`() {
        assertEquals("100", QuickMathEvaluator.evaluate("25 * 4"))
        assertEquals("14", QuickMathEvaluator.evaluate("2 + 3 * 4"))
        assertEquals("20", QuickMathEvaluator.evaluate("(2 + 3) * 4"))
        assertEquals("2.5", QuickMathEvaluator.evaluate("5 / 2"))
    }

    @Test
    fun `quick math evaluator ignores plain text and division by zero`() {
        assertNull(QuickMathEvaluator.evaluate("Settings"))
        assertNull(QuickMathEvaluator.evaluate("10 / 0"))
        assertNull(QuickMathEvaluator.evaluate("42"))
    }
}
