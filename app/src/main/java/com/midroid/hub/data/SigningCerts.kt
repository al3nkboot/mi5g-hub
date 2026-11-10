package com.midroid.hub.data

import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build

/** Reads SHA-256 digests of the signing certificates of an installed app or an APK archive. */
object SigningCerts {
  val flags: Int
    get() =
      if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES
      else @Suppress("DEPRECATION") PackageManager.GET_SIGNATURES

  fun of(info: PackageInfo?): Set<String> {
    if (info == null) return emptySet()
    if (Build.VERSION.SDK_INT >= 28) {
      val signing = info.signingInfo
      if (signing != null) {
        val signers =
          if (signing.hasMultipleSigners()) signing.apkContentsSigners
          else signing.signingCertificateHistory ?: signing.apkContentsSigners
        val set = signers?.map { Hex.sha256(it.toByteArray()) }?.toSet().orEmpty()
        if (set.isNotEmpty()) return set
      }
    }
    @Suppress("DEPRECATION")
    return info.signatures?.map { Hex.sha256(it.toByteArray()) }?.toSet().orEmpty()
  }
}
