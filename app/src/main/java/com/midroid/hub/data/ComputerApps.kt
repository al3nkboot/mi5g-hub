package com.midroid.hub.data

/** Desktop picks shown as link-only discovery cards; nothing installs from the phone. */
data class ComputerApp(
  val id: String,
  val name: String,
  val description: String,
  val developer: String,
  val license: String,
  val systems: String,
  val url: String,
  val note: String = "",
)

object ComputerApps {
  // Official links verified 2026-12-28.
  val apps =
    listOf(
      ComputerApp(
        id = "rbu",
        name = "RBU — Rust Bulk Uninstaller",
        description = "إزالة تطبيقات ويندوز دفعة واحدة وتنظيف ما تبقّى منها · Bulk-uninstall Windows apps and clean what they leave behind",
        developer = "5wi5wi",
        license = "Apache-2.0",
        systems = "Windows 10/11 (x64)",
        url = "https://github.com/5wi5wi/RBU-Rust-Bulk-Uninstaller/releases/latest",
        note = "البناءات غير موقّعة حاليًا فقد يظهر تحذير SmartScreen · Builds are unsigned for now, so SmartScreen may warn",
      ),
      ComputerApp(
        id = "bytescape",
        name = "Bytescape",
        description = "محلّل مساحة القرص يعرض ما يستهلك مساحتك · Disk-space analyzer that shows what is eating your drive",
        developer = "flarewaveLTD",
        license = "MIT",
        systems = "Windows · Linux · macOS",
        url = "https://github.com/flarewaveLTD/bytescape/releases/latest",
      ),
      ComputerApp(
        id = "tinycorder",
        name = "Tinycorder",
        description = "مسجّل شاشة خفيف للأجهزة الضعيفة (Obs Lite سابقًا) · Lightweight screen recorder for low-end PCs (formerly Obs Lite)",
        developer = "25Dark25",
        license = "MIT",
        systems = "Windows · Linux",
        url = "https://github.com/25Dark25/Tinycorder/releases/latest",
      ),
    )
}
