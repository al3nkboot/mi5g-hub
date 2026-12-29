package com.midroid.hub.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DisplayTextTest {
  @Test
  fun buildSuffixIsStrippedAndIsolated() {
    val shown = displayVersion("26.12.5-5449966")
    assertEquals("\u206626.12.5\u2069", shown)
    assertTrue(shown!!.contains("26.12.5"))
    assertFalse(shown.contains("5449966"))
  }

  @Test
  fun versionTagsWithoutBuildSuffixAreOnlyIsolated() {
    assertEquals("\u2066v3.0.8\u2069", displayVersion("v3.0.8"))
    assertEquals("\u2066dev-2.1.0\u2069", displayVersion("dev-2.1.0"))
    assertEquals("\u2066v1.1.0-beta1\u2069", displayVersion("v1.1.0-beta1"))
  }

  @Test
  fun nullVersionStaysNull() {
    assertNull(displayVersion(null))
  }

  @Test
  fun latinNameStartingWithDigitIsIsolated() {
    val shown = displayAppName("1-play")
    assertEquals("\u20661-play\u2069", shown)
    assertTrue(shown.startsWith('\u2066'))
    assertTrue(shown.endsWith('\u2069'))
  }

  @Test
  fun arabicAndMixedNamesStayUntouched() {
    assertEquals("مصاريفي", displayAppName("مصاريفي"))
    assertEquals("عالم الكتب", displayAppName("عالم الكتب"))
    assertEquals("تطبيق 1-play", displayAppName("تطبيق 1-play"))
  }
}
