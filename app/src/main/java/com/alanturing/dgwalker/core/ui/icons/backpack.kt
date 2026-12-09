package com.alanturing.dgwalker.core.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

@Suppress("CheckReturnValue")
public val backpack: ImageVector
  get() {
    if (_backpack != null) {
      return _backpack!!
    }
    _backpack =
      ImageVector.Builder(
          name = "backpack",
          defaultWidth = 24.dp,
          defaultHeight = 24.dp,
          viewportWidth = 24f,
          viewportHeight = 24f,
        )
        .apply {
          path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.Companion.NonZero,
          ) {
            moveTo(6f, 22f)
            quadTo(5.18f, 22f, 4.59f, 21.41f)
            reflectiveQuadTo(4f, 20f)
            verticalLineTo(8f)
            quadTo(4f, 6.6f, 4.85f, 5.55f)
            reflectiveQuadTo(7f, 4.15f)
            verticalLineTo(2f)
            horizontalLineToRelative(3f)
            verticalLineTo(4f)
            horizontalLineToRelative(4f)
            verticalLineTo(2f)
            horizontalLineToRelative(3f)
            verticalLineTo(4.15f)
            quadToRelative(1.3f, 0.35f, 2.15f, 1.4f)
            reflectiveQuadTo(20f, 8f)
            verticalLineTo(20f)
            quadToRelative(0f, 0.82f, -0.59f, 1.41f)
            reflectiveQuadTo(18f, 22f)
            horizontalLineTo(6f)
            close()
            moveTo(6f, 20f)
            horizontalLineTo(18f)
            verticalLineTo(8f)
            quadTo(18f, 7.18f, 17.41f, 6.59f)
            reflectiveQuadTo(16f, 6f)
            horizontalLineTo(8f)
            quadTo(7.18f, 6f, 6.59f, 6.59f)
            quadTo(6f, 7.18f, 6f, 8f)
            verticalLineTo(20f)
            close()
            moveToRelative(8.5f, -4f)
            horizontalLineToRelative(2f)
            verticalLineTo(12f)
            horizontalLineToRelative(-9f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(7f)
            verticalLineToRelative(2f)
            close()
            moveTo(12f, 13f)
            close()
          }
        }
        .build()
    return _backpack!!
  }

private var _backpack: ImageVector? = null
