package com.midroid.hub.ui

/**
 * Pure display helpers for bidi-sensitive catalog text. Never use these for
 * search, sorting or version comparison; those must keep the raw values.
 */
private const val LRI = '\u2066'
private const val PDI = '\u2069'

private val VERSION_BUILD_SUFFIX = Regex("""^(\d+(?:\.\d+)+)-\d+$""")

fun displayAppName(raw: String): String =
  if (raw.any(::isRtlScript)) raw else "$LRI$raw$PDI"

fun displayVersion(raw: String?): String? {
  if (raw == null) return null
  val version = VERSION_BUILD_SUFFIX.matchEntire(raw)?.groupValues?.get(1) ?: raw
  return "$LRI$version$PDI"
}

private fun isRtlScript(ch: Char): Boolean =
  ch in '\u0590'..'\u05FF' || // Hebrew
    ch in '\u0600'..'\u06FF' || // Arabic
    ch in '\u0750'..'\u077F' || // Arabic Supplement
    ch in '\u08A0'..'\u08FF' || // Arabic Extended-A
    ch in '\uFB50'..'\uFDFF' || // Arabic Presentation Forms-A
    ch in '\uFE70'..'\uFEFF' // Arabic Presentation Forms-B
