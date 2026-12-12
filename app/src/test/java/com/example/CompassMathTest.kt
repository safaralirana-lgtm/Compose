package com.example

import com.example.sensor.CardinalDirection
import com.example.sensor.CompassMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CompassMathTest {

  @Test
  fun `normalizeDegrees wraps negative and over-360 angles`() {
    assertEquals(350f, CompassMath.normalizeDegrees(-10f), 0.001f)
    assertEquals(0f, CompassMath.normalizeDegrees(360f), 0.001f)
    assertEquals(45f, CompassMath.normalizeDegrees(405f), 0.001f)
  }

  @Test
  fun `shortestAngleDelta chooses shortest arc across zero boundary`() {
    assertEquals(20f, CompassMath.shortestAngleDelta(350f, 10f), 0.001f)
    assertEquals(-20f, CompassMath.shortestAngleDelta(10f, 350f), 0.001f)
    assertEquals(90f, CompassMath.shortestAngleDelta(0f, 90f), 0.001f)
  }

  @Test
  fun `smoothAngle interpolates across 359 to 1 boundary without flipping`() {
    val smoothed = CompassMath.smoothAngle(previousDeg = 358f, targetDeg = 2f, alpha = 0.5f)
    assertTrue("Expected smoothed angle near 0/360, got $smoothed", smoothed >= 358f || smoothed <= 2f)
  }

  @Test
  fun `cardinalDirection maps angles accurately`() {
    assertEquals(CardinalDirection.N, CompassMath.cardinalDirection(0f))
    assertEquals(CardinalDirection.N, CompassMath.cardinalDirection(355f))
    assertEquals(CardinalDirection.NE, CompassMath.cardinalDirection(45f))
    assertEquals(CardinalDirection.E, CompassMath.cardinalDirection(90f))
    assertEquals(CardinalDirection.S, CompassMath.cardinalDirection(180f))
    assertEquals(CardinalDirection.W, CompassMath.cardinalDirection(270f))
    assertEquals(CardinalDirection.NW, CompassMath.cardinalDirection(315f))
  }
}
