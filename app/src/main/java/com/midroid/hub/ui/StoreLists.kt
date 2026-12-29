package com.midroid.hub.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Category icons for the Categories destination — material-icons-core only
 * (the project's icon library), one icon per category page.
 */
fun storeCategoryIcon(category: StoreCategory): ImageVector =
  when (category) {
    StoreCategory.Own -> Icons.AutoMirrored.Filled.List
    StoreCategory.Entertainment -> Icons.Default.PlayArrow
    StoreCategory.Tools -> Icons.Default.Build
    StoreCategory.Tv -> Icons.Default.Home
    StoreCategory.Recent -> Icons.Default.DateRange
    StoreCategory.Computer -> Icons.Default.Settings
  }
