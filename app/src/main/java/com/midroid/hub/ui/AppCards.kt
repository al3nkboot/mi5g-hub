package com.midroid.hub.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.midroid.hub.R
import com.midroid.hub.data.AppEntry
import com.midroid.hub.data.AppPlatform
import com.midroid.hub.data.AppUi
import com.midroid.hub.data.UpdateAction
import com.midroid.hub.data.UpdateDecision

/**
 * عائلة البطاقة الواحدة المعتمدة بصيغتين مقنّنتين فقط: الصفّية الكاملة للقوائم
 * والمختصرة للرف الأفقي — متغيّر حجم من العائلة نفسها (نفس الألوان والخط
 * والزوايا ومواضع الإجراءات)، لا أسلوب ثانٍ ولا صيغة ثالثة.
 */

/** Localized card name per catalog id; unknown ids fall back to the entry's own name. */
@Composable
internal fun cardLabel(app: AppUi): String =
  when (app.entry.id) {
    "mi5g-manager" -> stringResource(R.string.app_manager_name)
    "mi5g-tv" -> stringResource(R.string.app_tv_name)
    "mi5g-dl" -> stringResource(R.string.app_dl_name)
    "masarifi" -> stringResource(R.string.app_masarifi_name)
    "mawaqiti" -> stringResource(R.string.app_mawaqiti_name)
    "books-world" -> stringResource(R.string.app_books_name)
    "mi5g-debloat" -> stringResource(R.string.app_debloat_name)
    "bitchord-mi5g" -> stringResource(R.string.app_bitchord_name)
    "smarttube" -> stringResource(R.string.app_smarttube_name)
    "nuvio-mobile" -> stringResource(R.string.app_nuvio_mobile_name)
    "nuvio-tv" -> stringResource(R.string.app_nuvio_tv_name)
    "stremio" -> stringResource(R.string.app_stremio_name)
    "cloudstream" -> stringResource(R.string.app_cloudstream_name)
    "stremio-origin" -> stringResource(R.string.app_stremio_origin_name)
    "stream-goat" -> stringResource(R.string.app_stream_goat_name)
    "localsend" -> stringResource(R.string.app_localsend_name)
    "aegis" -> stringResource(R.string.app_aegis_name)
    "keepassdx" -> stringResource(R.string.app_keepassdx_name)
    "breezy-weather" -> stringResource(R.string.app_breezy_name)
    "heliboard" -> stringResource(R.string.app_heliboard_name)
    "hail" -> stringResource(R.string.app_hail_name)
    "shizuku" -> stringResource(R.string.app_shizuku_name)
    else -> app.entry.name
  }

/** Small pill marking apps that only run on Android TV. */
@Composable
internal fun TvOnlyBadge(modifier: Modifier = Modifier) {
  Surface(
    shape = Oasis.pill,
    color = MaterialTheme.colorScheme.primaryContainer,
    modifier = modifier,
  ) {
    Text(
      stringResource(R.string.tv_only_badge),
      Modifier.padding(horizontal = Oasis.gapSm, vertical = 2.dp),
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.onPrimaryContainer,
    )
  }
}

/** Small pill shown when a newer release exists for an installed app. */
@Composable
private fun UpdateBadge(modifier: Modifier = Modifier) {
  Surface(
    shape = Oasis.pill,
    color = MaterialTheme.colorScheme.primaryContainer,
    modifier = modifier,
  ) {
    Text(
      stringResource(R.string.status_update_available),
      Modifier.padding(horizontal = Oasis.gapSm, vertical = 2.dp),
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.onPrimaryContainer,
    )
  }
}

/**
 * The one primary action for an app, decided by the untouched [UpdateDecision]
 * logic: official page when there are no releases, otherwise Install / Update /
 * Open, and Uninstall for a signature conflict. Colors come from the scheme
 * only — no improvised blue/green buttons anywhere in the family.
 */
@Composable
internal fun AppActionButton(
  app: AppUi,
  onAction: (AppEntry, String) -> Unit,
  modifier: Modifier = Modifier,
  contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
) {
  val context = LocalContext.current
  val ownPackage = app.entry.packageName == context.packageName
  val action =
    UpdateDecision.decide(app.installedVersion, app.release?.tag.orEmpty(), !app.signatureMismatch)
  val primaryEnabled = !app.busy && !app.signatureMismatch
  if (app.entry.officialUrl != null && app.release == null) {
    Button(
      onClick = { openUrl(context, app.entry.officialUrl) },
      modifier = modifier,
      contentPadding = contentPadding,
    ) {
      Text(stringResource(R.string.official_source), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    return
  }
  when (action) {
    UpdateAction.UpToDate ->
      Button(
        onClick = { onAction(app.entry, "open") },
        enabled = app.installedVersion != null && !app.busy,
        modifier = modifier,
        contentPadding = contentPadding,
      ) {
        Text(
          stringResource(if (ownPackage) R.string.back_home else R.string.open),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    UpdateAction.Update ->
      Button(
        onClick = { onAction(app.entry, "update") },
        enabled = primaryEnabled && app.release != null,
        modifier = modifier,
        contentPadding = contentPadding,
      ) {
        Text(stringResource(R.string.update), maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
    UpdateAction.Install ->
      Button(
        onClick = { onAction(app.entry, "install") },
        enabled = primaryEnabled && app.release != null,
        modifier = modifier,
        contentPadding = contentPadding,
      ) {
        Text(stringResource(R.string.install), maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
    UpdateAction.SignatureMismatch ->
      Button(
        onClick = { onAction(app.entry, "uninstall") },
        modifier = modifier,
        contentPadding = contentPadding,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError,
          ),
      ) {
        Text(stringResource(R.string.uninstall), maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
  }
}

/** Download/verify progress shared by both card forms. */
@Composable
private fun AppBusyBlock(app: AppUi, onAction: (AppEntry, String) -> Unit) {
  if (app.progress == null) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
  else
    LinearProgressIndicator(
      progress = { app.progress / 100f },
      modifier = Modifier.fillMaxWidth(),
    )
  Text(
    if (app.progress == null || app.progress >= 100) stringResource(R.string.verifying)
    else stringResource(R.string.downloading_pct, app.progress),
    style = MaterialTheme.typography.bodySmall,
  )
  TextButton(onClick = { onAction(app.entry, "cancel") }) {
    Text(stringResource(R.string.download_cancel))
  }
}

/** Signature / fetch warnings shared by both card forms and the details page. */
@Composable
internal fun AppWarning(app: AppUi) {
  when {
    app.signatureMismatch ->
      Surface(shape = Oasis.shapeSm, color = MaterialTheme.colorScheme.errorContainer) {
        Text(
          stringResource(R.string.signature_warning),
          Modifier.padding(horizontal = Oasis.gapMd, vertical = Oasis.gapSm),
          color = MaterialTheme.colorScheme.onErrorContainer,
          style = MaterialTheme.typography.labelMedium,
        )
      }
    app.error != null ->
      Surface(shape = Oasis.shapeSm, color = MaterialTheme.colorScheme.errorContainer) {
        Text(
          appErrorText(app.error),
          Modifier.padding(horizontal = Oasis.gapMd, vertical = Oasis.gapSm),
          color = MaterialTheme.colorScheme.onErrorContainer,
          style = MaterialTheme.typography.labelMedium,
        )
      }
  }
}

@Composable
internal fun appErrorText(error: String?): String =
  when {
    error == null -> ""
    error == "network" -> stringResource(R.string.network_error)
    error == "no_release" -> stringResource(R.string.no_release)
    error == "no_apk" -> stringResource(R.string.no_apk)
    error == "no_compatible" -> stringResource(R.string.no_compatible)
    error.startsWith("rate_limit:") ->
      stringResource(
        R.string.rate_limit,
        error.substringAfter(':').toLongOrNull()?.takeIf { it > 0 }?.let {
          java.text.DateFormat.getDateTimeInstance().format(java.util.Date(it * 1000))
        } ?: "—",
      )
    error.startsWith("http:") ->
      stringResource(R.string.http_error, error.substringAfter(':').toIntOrNull() ?: 0)
    error.contains("signature_mismatch") -> stringResource(R.string.verify_signature_failed)
    error.contains("package_mismatch") -> stringResource(R.string.verify_package_failed)
    error.contains("digest_mismatch") -> stringResource(R.string.verify_digest_failed)
    error.contains("incomplete_download") -> stringResource(R.string.verify_incomplete)
    error.contains("size_mismatch") -> stringResource(R.string.verify_size_failed)
    else -> stringResource(R.string.download_error)
  }

/**
 * The full row form — used in every list: category pages, Updates, Favorites
 * and search results. Icon, name, one facts line, badges, favorite star and
 * the one primary action. The usage guide lives on the details page only.
 */
@Composable
fun AppRowCard(
  app: AppUi,
  onAction: (AppEntry, String) -> Unit,
  onDetails: () -> Unit,
  focusRequester: FocusRequester? = null,
) {
  val context = LocalContext.current
  var focused by remember { mutableStateOf(false) }
  val installedIcon =
    remember(app.entry.packageName, app.installedVersion) {
      runCatching { context.packageManager.getApplicationIcon(app.entry.packageName) }.getOrNull()
    }
  val action =
    UpdateDecision.decide(app.installedVersion, app.release?.tag.orEmpty(), !app.signatureMismatch)
  Card(
    modifier =
      Modifier.fillMaxWidth()
        .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
        .onFocusChanged { focused = it.isFocused }
        .graphicsLayer {
          val scale = if (focused) 1.02f else 1f
          scaleX = scale
          scaleY = scale
        }
        .focusable()
        .clickable(onClick = onDetails),
    shape = Oasis.shapeMd,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    border =
      BorderStroke(
        if (focused) 2.dp else 0.dp,
        if (focused) MaterialTheme.colorScheme.primary else Color.Transparent,
      ),
  ) {
    Column(
      Modifier.padding(Oasis.gapMd),
      verticalArrangement = Arrangement.spacedBy(Oasis.gapSm),
    ) {
      Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(Oasis.gapMd),
      ) {
        AppIcon(installedIcon, appPlaceholderIcon(app.entry.id))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Oasis.gapXs)) {
          Text(
            displayAppName(cardLabel(app)),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            stringResource(
              R.string.version_line,
              app.installedVersion ?: stringResource(R.string.not_installed_short),
              app.release?.tag?.let(::displayVersion) ?: "—",
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Row(
            horizontalArrangement = Arrangement.spacedBy(Oasis.gapSm),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (app.entry.platform == AppPlatform.Tv) TvOnlyBadge()
            if (action == UpdateAction.Update && !app.signatureMismatch) UpdateBadge()
            app.release?.publishedAt?.takeIf { it.isNotBlank() }?.let { published ->
              Text(
                stringResource(R.string.updated_on, published.take(10)),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          IconButton(onClick = { onAction(app.entry, "favorite") }) {
            Icon(
              Icons.Filled.Star,
              stringResource(R.string.favorite),
              tint =
                if (app.favorite) OasisStar
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          if (app.installedVersion != null && app.entry.packageName != context.packageName)
            IconButton(onClick = { onAction(app.entry, "uninstall") }) {
              Icon(
                Icons.Default.Delete,
                stringResource(R.string.uninstall),
                tint = MaterialTheme.colorScheme.error,
              )
            }
        }
      }
      AppWarning(app)
      if (app.busy) AppBusyBlock(app, onAction)
      AppActionButton(app, onAction, Modifier.fillMaxWidth())
    }
  }
}

/**
 * The compact shelf form — a size variant of the same family for horizontal
 * shelves only: icon, name, version and the same primary action, nothing else.
 */
@Composable
fun AppShelfCard(
  app: AppUi,
  onAction: (AppEntry, String) -> Unit,
  onDetails: () -> Unit,
  focusRequester: FocusRequester? = null,
) {
  val context = LocalContext.current
  var focused by remember { mutableStateOf(false) }
  val installedIcon =
    remember(app.entry.packageName, app.installedVersion) {
      runCatching { context.packageManager.getApplicationIcon(app.entry.packageName) }.getOrNull()
    }
  Card(
    modifier =
      Modifier.width(124.dp)
        .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
        .onFocusChanged { focused = it.isFocused }
        .focusable()
        .clickable(onClick = onDetails),
    shape = Oasis.shapeMd,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    border =
      BorderStroke(
        if (focused) 2.dp else 0.dp,
        if (focused) MaterialTheme.colorScheme.primary else Color.Transparent,
      ),
  ) {
    Column(
      Modifier.padding(Oasis.gapSm),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(Oasis.gapXs),
    ) {
      AppIcon(installedIcon, appPlaceholderIcon(app.entry.id), size = 56.dp)
      Text(
        displayAppName(cardLabel(app)),
        style = MaterialTheme.typography.labelMedium,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.fillMaxWidth(),
      )
      Text(
        app.release?.tag?.let(::displayVersion)
          ?: app.installedVersion?.let(::displayVersion)
          ?: "—",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (app.busy) {
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
      } else {
        AppActionButton(
          app,
          onAction,
          Modifier.fillMaxWidth(),
          PaddingValues(horizontal = 12.dp),
        )
      }
    }
  }
}
