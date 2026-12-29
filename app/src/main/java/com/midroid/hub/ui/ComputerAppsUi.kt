package com.midroid.hub.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.midroid.hub.R
import com.midroid.hub.data.ComputerApp
import com.midroid.hub.data.ComputerApps

/** Encodes [text] as a QR matrix; null if encoding fails. */
internal fun qrMatrix(text: String, size: Int = 512): Array<BooleanArray>? =
  runCatching {
    val hints =
      mapOf(
        EncodeHintType.MARGIN to 1,
        EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
      )
    val m = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size, hints)
    Array(m.height) { y -> BooleanArray(m.width) { x -> m[x, y] } }
  }.getOrNull()

@Composable
internal fun QrCodeImage(text: String, modifier: Modifier = Modifier) {
  val matrix = remember(text) { qrMatrix(text) }
  Canvas(modifier = modifier.semantics { contentDescription = text }) {
    drawRect(Color.White)
    if (matrix == null) return@Canvas
    val n = matrix.size
    val cell = size.minDimension / n
    val left = (size.width - cell * n) / 2f
    val top = (size.height - cell * n) / 2f
    for (y in 0 until n) {
      for (x in 0 until n) {
        if (matrix[y][x]) {
          drawRect(
            color = Color.Black,
            topLeft = Offset(left + x * cell, top + y * cell),
            size = Size(cell, cell),
          )
        }
      }
    }
  }
}

@Composable
fun ComputerAppsSection(apps: List<ComputerApp> = ComputerApps.apps) {
  val context = LocalContext.current
  var qrApp by remember { mutableStateOf<ComputerApp?>(null) }
  Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Text(
      stringResource(R.string.computer_section_title),
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.primary,
    )
    Text(
      stringResource(R.string.computer_section_subtitle),
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    apps.forEach { app ->
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = Oasis.shapeMd,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              app.name,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.weight(1f),
            )
            Surface(
              shape = Oasis.pill,
              color = MaterialTheme.colorScheme.primaryContainer,
            ) {
              Text(
                stringResource(R.string.computer_no_install_badge),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
              )
            }
          }
          Text(app.description, style = MaterialTheme.typography.bodySmall)
          Text(
            "${app.developer} · ${app.license}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            stringResource(R.string.computer_systems, app.systems),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (app.note.isNotBlank()) {
            Text(
              app.note,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.error,
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { openUrl(context, app.url) }) {
              Text(stringResource(R.string.computer_official_link))
            }
            OutlinedButton(onClick = { qrApp = app }) {
              Text(stringResource(R.string.computer_qr))
            }
          }
        }
      }
    }
  }
  qrApp?.let { app ->
    AlertDialog(
      onDismissRequest = { qrApp = null },
      title = { Text(app.name) },
      text = {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          QrCodeImage(app.url, Modifier.size(240.dp))
          Text(app.url, style = MaterialTheme.typography.bodySmall)
          Text(
            stringResource(R.string.computer_qr_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      },
      confirmButton = {
        TextButton(onClick = { qrApp = null }) {
          Text(stringResource(R.string.computer_close))
        }
      },
    )
  }
}
