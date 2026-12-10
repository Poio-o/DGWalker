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
public val directions_walk: ImageVector
  get() {
    if (_directions_walk != null) {
      return _directions_walk!!
    }
    _directions_walk =
      ImageVector.Builder(
          name = "directions_walk",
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
            pathFillType = PathFillType.NonZero,
          ) {
            moveTo(7f, 23f)
            lineTo(9.8f, 8.9f)
            lineTo(8f, 9.6f)
            verticalLineTo(13f)
            horizontalLineTo(6f)
            verticalLineTo(8.3f)
            lineTo(11.05f, 6.15f)
            quadTo(11.4f, 6f, 11.79f, 5.97f)
            reflectiveQuadToRelative(0.74f, 0.1f)
            reflectiveQuadToRelative(0.66f, 0.35f)
            reflectiveQuadTo(13.7f, 7f)
            lineToRelative(1f, 1.6f)
            quadToRelative(0.65f, 1.05f, 1.76f, 1.72f)
            reflectiveQuadTo(19f, 11f)
            verticalLineToRelative(2f)
            quadToRelative(-1.75f, 0f, -3.13f, -0.73f)
            reflectiveQuadTo(13.53f, 10.43f)
            lineTo(12.9f, 13.5f)
            lineToRelative(2.1f, 2f)
            verticalLineTo(23f)
            horizontalLineTo(13f)
            verticalLineTo(16.5f)
            lineTo(10.9f, 14.9f)
            lineTo(9.1f, 23f)
            horizontalLineTo(7f)
            close()
            moveTo(12.09f, 4.91f)
            quadTo(11.5f, 4.32f, 11.5f, 3.5f)
            quadToRelative(0f, -0.83f, 0.59f, -1.41f)
            reflectiveQuadTo(13.5f, 1.5f)
            reflectiveQuadToRelative(1.41f, 0.59f)
            reflectiveQuadTo(15.5f, 3.5f)
            quadToRelative(0f, 0.82f, -0.59f, 1.41f)
            reflectiveQuadTo(13.5f, 5.5f)
            reflectiveQuadTo(12.09f, 4.91f)
            close()
          }
        }
        .build()
    return _directions_walk!!
  }

private var _directions_walk: ImageVector? = null
